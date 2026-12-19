package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CpuGovernorMode
import com.example.data.DeviceTelemetryProvider
import com.example.data.FramePacingMode
import com.example.data.GpuDriverProfile
import com.example.data.HostHardwareTelemetry
import com.example.data.OsCategory
import com.example.data.VmProfile
import com.example.data.VmRepository
import com.example.data.WindowsEdition
import com.example.data.local.AppDatabase
import com.example.ui.components.TelemetrySample
import com.example.ui.components.WorkloadPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin
import kotlin.random.Random

data class OptimizationPassState(
    val isRunning: Boolean = false,
    val progress: Float = 0f,
    val statusMessage: String = "",
    val lastCompletedBanner: String? = null
)

data class VmUiState(
    val vms: List<VmProfile> = emptyList(),
    val telemetry: HostHardwareTelemetry,
    val selectedCategory: OsCategory = OsCategory.ALL,
    val selectedOptimizerVmId: Long? = null,
    val selectedWorkload: WorkloadPreset = WorkloadPreset.DX12_GAMING,
    val telemetryHistory: List<TelemetrySample> = emptyList(),
    val optimizationPass: OptimizationPassState = OptimizationPassState(),
    val isLoading: Boolean = true
) {
    val filteredVms: List<VmProfile>
        get() = when (selectedCategory) {
            OsCategory.ALL -> vms
            OsCategory.MODERN -> vms.filter { it.edition.category == OsCategory.MODERN }
            OsCategory.CLASSIC -> vms.filter { it.edition.category == OsCategory.CLASSIC }
            OsCategory.WINFLOW -> vms.filter { it.edition.category == OsCategory.WINFLOW }
        }

    val selectedOptimizerVm: VmProfile?
        get() = vms.firstOrNull { it.id == selectedOptimizerVmId } ?: vms.firstOrNull()

    val averageVmRating: Int
        get() = if (vms.isEmpty()) telemetry.hostReadinessScore
        else vms.map { it.computeRating(telemetry).overallScore }.average().toInt()

    val peakVmRating: Int
        get() = vms.maxOfOrNull { it.computeRating(telemetry).overallScore } ?: telemetry.hostReadinessScore

    val allMaxedOut: Boolean
        get() = vms.isNotEmpty() && vms.all { it.computeRating(telemetry).isMaxedOut }
}

data class IsoSelectionInfo(
    val uriString: String,
    val fileName: String,
    val sizeLabel: String
)

class VmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VmRepository = VmRepository(
        AppDatabase.getInstance(application).vmDao()
    )

    private val telemetryFlow = MutableStateFlow(DeviceTelemetryProvider.collect(application))
    private val selectedCategoryFlow = MutableStateFlow(OsCategory.ALL)
    private val selectedOptimizerVmIdFlow = MutableStateFlow<Long?>(null)
    private val selectedWorkloadFlow = MutableStateFlow(WorkloadPreset.DX12_GAMING)
    private val telemetryHistoryFlow = MutableStateFlow(buildInitialHistory())
    private val optimizationPassFlow = MutableStateFlow(OptimizationPassState())
    private val isLoadingFlow = MutableStateFlow(true)
    private var sampleTick = 24

    val uiState: StateFlow<VmUiState> = combine(
        repository.vmProfiles,
        telemetryFlow,
        selectedCategoryFlow,
        selectedOptimizerVmIdFlow,
        selectedWorkloadFlow,
        telemetryHistoryFlow,
        optimizationPassFlow,
        isLoadingFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val vms = values[0] as List<VmProfile>
        val telemetry = values[1] as HostHardwareTelemetry
        val category = values[2] as OsCategory
        val optimizerVmId = values[3] as Long?
        val workload = values[4] as WorkloadPreset
        @Suppress("UNCHECKED_CAST")
        val history = values[5] as List<TelemetrySample>
        val pass = values[6] as OptimizationPassState
        val loading = values[7] as Boolean

        VmUiState(
            vms = vms,
            telemetry = telemetry,
            selectedCategory = category,
            selectedOptimizerVmId = optimizerVmId,
            selectedWorkload = workload,
            telemetryHistory = history,
            optimizationPass = pass,
            isLoading = loading
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VmUiState(
            telemetry = telemetryFlow.value,
            telemetryHistory = telemetryHistoryFlow.value
        )
    )

    init {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.seedDefaultsIfEmpty(telemetryFlow.value)
            }
            isLoadingFlow.value = false
        }

        // Keep host device telemetry & 1-second VM resource history streaming while active
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                sampleTick += 1
                if (sampleTick % 3 == 0) {
                    telemetryFlow.value = withContext(Dispatchers.IO) {
                        DeviceTelemetryProvider.collect(getApplication())
                    }
                }
                val nextSample = generateSample(
                    tick = sampleTick,
                    workload = selectedWorkloadFlow.value,
                    telemetry = telemetryFlow.value,
                    activeVm = uiState.value.selectedOptimizerVm
                )
                telemetryHistoryFlow.value = (telemetryHistoryFlow.value + nextSample).takeLast(30)
            }
        }
    }

    private fun buildInitialHistory(): List<TelemetrySample> {
        val now = System.currentTimeMillis()
        val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return (0 until 24).map { idx ->
            val ts = fmt.format(Date(now - (24 - idx) * 1000L))
            val cpu = (WorkloadPreset.DX12_GAMING.cpuBase + sin(idx * 0.45f) * 6f).coerceIn(5f, 99f)
            val ram = (WorkloadPreset.DX12_GAMING.ramBase + sin(idx * 0.25f) * 2.5f).coerceIn(10f, 96f)
            val gpu = (WorkloadPreset.DX12_GAMING.gpuBase + sin(idx * 0.6f) * 7f).coerceIn(5f, 99f)
            TelemetrySample(ts, cpu, ram, gpu)
        }
    }

    private fun generateSample(
        tick: Int,
        workload: WorkloadPreset,
        telemetry: HostHardwareTelemetry,
        activeVm: VmProfile?
    ): TelemetrySample {
        val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val hostCpuFactor = (telemetry.currentCpuFreqMhz.toFloat() / telemetry.maxCpuFreqMhz.coerceAtLeast(1000))
            .coerceIn(0.6f, 1.05f)
        val driverEfficiency = if (activeVm?.gpuDriver == GpuDriverProfile.INDIVIA_RTX_2080) 0.96f else 1.06f

        val cpu = (workload.cpuBase * hostCpuFactor + sin(tick * 0.55f) * 5.5f + Random.nextFloat() * 4f - 2f)
            .coerceIn(4f, 99f)
        val hostRamRatio = ((telemetry.totalRamMb - telemetry.availableRamMb).toFloat() / telemetry.totalRamMb.coerceAtLeast(1)) * 15f
        val ram = (workload.ramBase + hostRamRatio * 0.2f + sin(tick * 0.2f) * 1.8f)
            .coerceIn(12f, 97f)
        val gpu = (workload.gpuBase * driverEfficiency + sin(tick * 0.7f) * 6.5f + Random.nextFloat() * 4f - 2f)
            .coerceIn(4f, 99f)

        return TelemetrySample(
            timestampLabel = fmt.format(Date()),
            cpuPercent = cpu,
            ramPercent = ram,
            gpuPercent = gpu
        )
    }

    fun selectCategory(category: OsCategory) {
        selectedCategoryFlow.value = category
    }

    fun selectOptimizerVm(vmId: Long) {
        selectedOptimizerVmIdFlow.value = vmId
    }

    fun selectWorkload(preset: WorkloadPreset) {
        selectedWorkloadFlow.value = preset
    }

    fun dismissOptimizationBanner() {
        optimizationPassFlow.value = optimizationPassFlow.value.copy(lastCompletedBanner = null)
    }

    fun reUpRatingSystem(targetVmId: Long? = null) {
        if (optimizationPassFlow.value.isRunning) return
        viewModelScope.launch {
            val telemetry = telemetryFlow.value
            val targetVm = targetVmId?.let { id -> uiState.value.vms.firstOrNull { it.id == id } }
            val gpuLabel = if (targetVm?.edition?.isWindows11 != false) {
                "RTX 2080 by Indivia"
            } else {
                GpuDriverProfile.strongestFor(targetVm.edition).displayName
            }

            optimizationPassFlow.value = OptimizationPassState(
                isRunning = true,
                progress = 0.25f,
                statusMessage = "Pinning ${telemetry.recommendedMaxVmCores} host vCPU cores + Turbo JIT..."
            )
            delay(320L)

            optimizationPassFlow.value = optimizationPassFlow.value.copy(
                progress = 0.60f,
                statusMessage = "Locking GPU driver to $gpuLabel..."
            )
            delay(340L)

            optimizationPassFlow.value = optimizationPassFlow.value.copy(
                progress = 0.88f,
                statusMessage = "Activating 120 Hz Zero-Copy framebuffer & RAM lock..."
            )
            withContext(Dispatchers.IO) {
                if (targetVm != null) {
                    repository.reUpVmToStrongest(targetVm, telemetry)
                } else {
                    repository.reUpAllToStrongest(telemetry)
                }
            }
            delay(280L)

            val doneMessage = if (targetVm != null) {
                "${targetVm.name} re-upped to S+ Zero-Lag ($gpuLabel)"
            } else {
                "All VMs re-upped to Strongest CPU & RTX 2080 by Indivia"
            }
            optimizationPassFlow.value = OptimizationPassState(
                isRunning = false,
                progress = 1f,
                statusMessage = "",
                lastCompletedBanner = doneMessage
            )
        }
    }

    fun updateVmSettings(
        vm: VmProfile,
        cpuCores: Int = vm.cpuCores,
        ramMb: Int = vm.ramMb,
        gpuDriver: GpuDriverProfile = vm.gpuDriver,
        cpuGovernor: CpuGovernorMode = vm.cpuGovernor,
        framePacing: FramePacingMode = vm.framePacing,
        displayResolution: String = vm.displayResolution
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateVm(
                vm.copy(
                    cpuCores = cpuCores,
                    ramMb = ramMb,
                    gpuDriver = gpuDriver,
                    cpuGovernor = cpuGovernor,
                    framePacing = framePacing,
                    displayResolution = displayResolution
                )
            )
        }
    }

    fun createVm(
        name: String,
        edition: WindowsEdition,
        cpuCores: Int,
        ramMb: Int,
        storageGb: Int,
        gpuDriver: GpuDriverProfile,
        autoMaxOptimize: Boolean,
        isoInfo: IsoSelectionInfo?,
        onCreated: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val telemetry = telemetryFlow.value
            val effectiveCores = if (autoMaxOptimize) telemetry.recommendedMaxVmCores else cpuCores
            val effectiveGovernor = if (autoMaxOptimize) CpuGovernorMode.TURBO_PINNED else CpuGovernorMode.PERFORMANCE
            val effectivePacing = if (autoMaxOptimize) FramePacingMode.ZERO_LAG_120 else FramePacingMode.SMOOTH_90
            val effectiveGpu = if (edition.isWindows11 || autoMaxOptimize) {
                GpuDriverProfile.INDIVIA_RTX_2080
            } else {
                gpuDriver
            }

            val profile = VmProfile(
                name = name.trim().ifEmpty { edition.displayName },
                edition = edition,
                cpuCores = effectiveCores,
                ramMb = ramMb,
                storageGb = storageGb,
                gpuDriver = effectiveGpu,
                cpuGovernor = effectiveGovernor,
                framePacing = effectivePacing,
                displayResolution = "1920 x 1080",
                isoUri = isoInfo?.uriString,
                isoFileName = isoInfo?.fileName,
                isoSizeLabel = isoInfo?.sizeLabel
            )
            val newId = withContext(Dispatchers.IO) {
                repository.createVm(profile)
            }
            onCreated(newId)
        }
    }

    fun attachIsoToVm(vm: VmProfile, isoInfo: IsoSelectionInfo) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateVm(
                vm.copy(
                    isoUri = isoInfo.uriString,
                    isoFileName = isoInfo.fileName,
                    isoSizeLabel = isoInfo.sizeLabel
                )
            )
        }
    }

    fun deleteVm(vmId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteVm(vmId)
        }
    }

    fun recordBootSession(vm: VmProfile, uptimeMinutes: Int = 1) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.recordSessionBoot(vm, uptimeMinutes)
        }
    }

    fun resolveIsoMetadata(uri: Uri): IsoSelectionInfo {
        val context = getApplication<Application>()
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Transient permission is still valid for current session
        }

        var displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "windows_image.iso"
        var sizeBytes = -1L

        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0) {
                    cursor.getString(nameIndex)?.let { displayName = it }
                }
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    sizeBytes = cursor.getLong(sizeIndex)
                }
            }
        }

        val sizeLabel = when {
            sizeBytes <= 0L -> "Mounted Image"
            sizeBytes >= 1024L * 1024L * 1024L -> {
                val gb = sizeBytes / (1024.0 * 1024.0 * 1024.0)
                String.format("%.2f GB", gb)
            }
            else -> {
                val mb = (sizeBytes / (1024L * 1024L)).coerceAtLeast(1L)
                "$mb MB"
            }
        }

        return IsoSelectionInfo(
            uriString = uri.toString(),
            fileName = displayName,
            sizeLabel = sizeLabel
        )
    }

    fun installVmPackage(vm: VmProfile, packageId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.installPackage(vm, packageId)
        }
    }

    fun uninstallVmPackage(vm: VmProfile, packageId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.uninstallPackage(vm, packageId)
        }
    }

    fun saveVmNotes(vm: VmProfile, notes: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveVmNotes(vm, notes)
        }
    }

    fun readTextFromUri(uri: Uri): String? {
        return try {
            getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader().readText().take(16_000)
            }
        } catch (_: Throwable) {
            null
        }
    }
}
