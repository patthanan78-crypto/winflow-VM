package com.example

import com.example.data.CpuGovernorMode
import com.example.data.FramePacingMode
import com.example.data.GpuDriverProfile
import com.example.data.HostHardwareTelemetry
import com.example.data.VmProfile
import com.example.data.WindowsEdition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VmRatingEngineTest {

    private val sampleTelemetry = HostHardwareTelemetry(
        deviceModel = "Pixel Test",
        manufacturer = "Google",
        hardwareBoard = "test",
        socInfo = "Tensor",
        primaryAbi = "arm64-v8a",
        supportedAbis = listOf("arm64-v8a"),
        cpuCoreCount = 8,
        maxCpuFreqMhz = 3000,
        currentCpuFreqMhz = 2400,
        perCoreCurrentMhz = List(8) { 2400 },
        totalRamMb = 12288,
        availableRamMb = 8192,
        totalStorageGb = 256,
        availableStorageGb = 120,
        vulkanSupported = true,
        vulkanLevel = 1,
        glEsVersion = "3.2",
        batteryTempCelsius = 31.5f,
        batteryLevelPercent = 85,
        androidVersion = "Android 15",
        hostReadinessScore = 96
    )

    @Test
    fun windows11StrongestGpu_isRtx2080ByIndivia() {
        val strongest = GpuDriverProfile.strongestFor(WindowsEdition.WIN_11_PRO)
        assertEquals(GpuDriverProfile.INDIVIA_RTX_2080, strongest)
        assertEquals("RTX 2080 by Indivia", strongest.displayName)
    }

    @Test
    fun reUppedWindows11Vm_achievesPeakZeroLagRating() {
        val standardVm = VmProfile(
            name = "Win 11 Test",
            edition = WindowsEdition.WIN_11_PRO,
            cpuCores = 4,
            ramMb = 4096,
            storageGb = 64,
            gpuDriver = GpuDriverProfile.SVGA_COMPAT,
            cpuGovernor = CpuGovernorMode.BALANCED,
            framePacing = FramePacingMode.STANDARD_60,
            displayResolution = "1920 x 1080"
        )
        val lowBreakdown = standardVm.computeRating(sampleTelemetry)
        assertFalse(lowBreakdown.isMaxedOut)
        assertTrue(lowBreakdown.overallScore < 75)

        val boostedVm = standardVm.copy(
            cpuCores = sampleTelemetry.recommendedMaxVmCores,
            ramMb = sampleTelemetry.recommendedMaxVmRamMb,
            gpuDriver = GpuDriverProfile.strongestFor(standardVm.edition),
            cpuGovernor = CpuGovernorMode.TURBO_PINNED,
            framePacing = FramePacingMode.ZERO_LAG_120
        )
        val highBreakdown = boostedVm.computeRating(sampleTelemetry)
        assertTrue(highBreakdown.isMaxedOut)
        assertEquals(100, highBreakdown.overallScore)
        assertEquals("S+ ZERO-LAG", highBreakdown.tierLabel)
    }
}
