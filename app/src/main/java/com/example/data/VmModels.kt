package com.example.data

enum class WindowsEdition(
    val key: String,
    val displayName: String,
    val shortName: String,
    val buildTag: String,
    val category: OsCategory,
    val minRamMb: Int,
    val defaultRamMb: Int,
    val defaultStorageGb: Int,
    val usesModernDesktop: Boolean,
    val winflowVersion: Int = 0
) {
    WIN_11_PRO(
        key = "win11_pro",
        displayName = "Windows 11 Pro",
        shortName = "Win 11 Pro",
        buildTag = "24H2 • x64",
        category = OsCategory.MODERN,
        minRamMb = 4096,
        defaultRamMb = 8192,
        defaultStorageGb = 64,
        usesModernDesktop = true
    ),
    WIN_11_HOME(
        key = "win11_home",
        displayName = "Windows 11 Home",
        shortName = "Win 11 Home",
        buildTag = "24H2 • x64",
        category = OsCategory.MODERN,
        minRamMb = 4096,
        defaultRamMb = 6144,
        defaultStorageGb = 64,
        usesModernDesktop = true
    ),
    WIN_10_PRO(
        key = "win10_pro",
        displayName = "Windows 10 Pro",
        shortName = "Win 10 Pro",
        buildTag = "22H2 • x64",
        category = OsCategory.MODERN,
        minRamMb = 2048,
        defaultRamMb = 4096,
        defaultStorageGb = 48,
        usesModernDesktop = true
    ),
    WIN_SERVER_2022(
        key = "win_server_2022",
        displayName = "Windows Server 2022",
        shortName = "Server 2022",
        buildTag = "21H2 LTSC • x64",
        category = OsCategory.MODERN,
        minRamMb = 4096,
        defaultRamMb = 8192,
        defaultStorageGb = 80,
        usesModernDesktop = true
    ),
    WIN_8_1(
        key = "win8_1",
        displayName = "Windows 8.1 Pro",
        shortName = "Win 8.1",
        buildTag = "NT 6.3 • x64",
        category = OsCategory.CLASSIC,
        minRamMb = 2048,
        defaultRamMb = 4096,
        defaultStorageGb = 32,
        usesModernDesktop = false
    ),
    WIN_7_ULTIMATE(
        key = "win7_ultimate",
        displayName = "Windows 7 Ultimate",
        shortName = "Win 7",
        buildTag = "SP1 NT 6.1 • x64",
        category = OsCategory.CLASSIC,
        minRamMb = 1024,
        defaultRamMb = 4096,
        defaultStorageGb = 32,
        usesModernDesktop = false
    ),
    WIN_VISTA(
        key = "win_vista",
        displayName = "Windows Vista Ultimate",
        shortName = "Win Vista",
        buildTag = "SP2 NT 6.0 • x64",
        category = OsCategory.CLASSIC,
        minRamMb = 1024,
        defaultRamMb = 2048,
        defaultStorageGb = 24,
        usesModernDesktop = false
    ),
    WIN_XP_SP3(
        key = "win_xp",
        displayName = "Windows XP Professional",
        shortName = "Win XP SP3",
        buildTag = "SP3 NT 5.1 • x86",
        category = OsCategory.CLASSIC,
        minRamMb = 512,
        defaultRamMb = 1024,
        defaultStorageGb = 16,
        usesModernDesktop = false
    ),
    WINFLOW_1_BEGINNER(
        key = "winflow_1_beginner",
        displayName = "Winflow 1 Beginner",
        shortName = "Winflow 1 Beg",
        buildTag = "Windflow 1.0 • Custom",
        category = OsCategory.WINFLOW,
        minRamMb = 512,
        defaultRamMb = 2048,
        defaultStorageGb = 24,
        usesModernDesktop = false,
        winflowVersion = 1
    ),
    WINFLOW_1_HOME_PRO(
        key = "winflow_1_home_pro",
        displayName = "Winflow 1 Home Pro",
        shortName = "Winflow 1 Home",
        buildTag = "Windflow 1.2 • Custom",
        category = OsCategory.WINFLOW,
        minRamMb = 1024,
        defaultRamMb = 4096,
        defaultStorageGb = 32,
        usesModernDesktop = false,
        winflowVersion = 1
    ),
    WINFLOW_1_EXPERT(
        key = "winflow_1_expert",
        displayName = "Winflow 1 Expert",
        shortName = "Winflow 1 Exp",
        buildTag = "Windflow 1.9 • Custom",
        category = OsCategory.WINFLOW,
        minRamMb = 2048,
        defaultRamMb = 6144,
        defaultStorageGb = 48,
        usesModernDesktop = true,
        winflowVersion = 1
    ),
    WINFLOW_16_NOOB(
        key = "winflow_16_noob",
        displayName = "Winflow 16 Noob",
        shortName = "Winflow 16 Noob",
        buildTag = "Windflow 16.0 • Dock",
        category = OsCategory.WINFLOW,
        minRamMb = 2048,
        defaultRamMb = 4096,
        defaultStorageGb = 48,
        usesModernDesktop = true,
        winflowVersion = 16
    ),
    WINFLOW_16_PRO(
        key = "winflow_16_pro",
        displayName = "Winflow 16 Pro",
        shortName = "Winflow 16 Pro",
        buildTag = "Windflow 16.4 • Dock",
        category = OsCategory.WINFLOW,
        minRamMb = 2048,
        defaultRamMb = 6144,
        defaultStorageGb = 64,
        usesModernDesktop = true,
        winflowVersion = 16
    ),
    WINFLOW_17_ORIGINAL(
        key = "winflow_17_original",
        displayName = "Winflow 17 Original",
        shortName = "Winflow 17",
        buildTag = "Windflow 17.0 • Dock",
        category = OsCategory.WINFLOW,
        minRamMb = 4096,
        defaultRamMb = 6144,
        defaultStorageGb = 64,
        usesModernDesktop = true,
        winflowVersion = 17
    ),
    WINFLOW_18_PRO(
        key = "winflow_18_pro",
        displayName = "Winflow 18 Pro",
        shortName = "Winflow 18 Pro",
        buildTag = "Windflow 18.2 • Dock",
        category = OsCategory.WINFLOW,
        minRamMb = 4096,
        defaultRamMb = 8192,
        defaultStorageGb = 64,
        usesModernDesktop = true,
        winflowVersion = 18
    ),
    WINFLOW_19_NOOB(
        key = "winflow_19_noob",
        displayName = "Winflow 19 Noob",
        shortName = "Winflow 19 Noob",
        buildTag = "Windflow 19.0 • Dock",
        category = OsCategory.WINFLOW,
        minRamMb = 2048,
        defaultRamMb = 4096,
        defaultStorageGb = 48,
        usesModernDesktop = true,
        winflowVersion = 19
    ),
    WINFLOW_19_ORIGINAL(
        key = "winflow_19_original",
        displayName = "Winflow 19 Original",
        shortName = "Winflow 19",
        buildTag = "Windflow 19.1 • Dock",
        category = OsCategory.WINFLOW,
        minRamMb = 4096,
        defaultRamMb = 8192,
        defaultStorageGb = 64,
        usesModernDesktop = true,
        winflowVersion = 19
    ),
    WINFLOW_19_PRO(
        key = "winflow_19_pro",
        displayName = "Winflow 19 Pro",
        shortName = "Winflow 19 Pro",
        buildTag = "Windflow 19.5 • Dock",
        category = OsCategory.WINFLOW,
        minRamMb = 4096,
        defaultRamMb = 8192,
        defaultStorageGb = 80,
        usesModernDesktop = true,
        winflowVersion = 19
    ),
    CUSTOM_ISO(
        key = "custom_iso",
        displayName = "Custom Windows ISO",
        shortName = "Custom Win",
        buildTag = "User Image",
        category = OsCategory.MODERN,
        minRamMb = 2048,
        defaultRamMb = 4096,
        defaultStorageGb = 48,
        usesModernDesktop = true
    );

    val isWindows11: Boolean
        get() = this == WIN_11_PRO || this == WIN_11_HOME

    val isWinflow: Boolean
        get() = winflowVersion > 0

    val usesFloatingTaskbar: Boolean
        get() = winflowVersion >= 16

    companion object {
        fun fromKey(key: String): WindowsEdition =
            entries.firstOrNull { it.key == key } ?: WIN_11_PRO
    }
}

enum class OsCategory(val label: String) {
    ALL("All OS"),
    MODERN("Modern (10/11)"),
    CLASSIC("Classic (XP–8.1)"),
    WINFLOW("Winflow (Custom)")
}

enum class GpuDriverProfile(
    val key: String,
    val displayName: String,
    val shortBadge: String,
    val driverDetail: String,
    val score: Int,
    val vramGb: Int,
    val apiBridge: String
) {
    INDIVIA_RTX_2080(
        key = "indivia_rtx_2080",
        displayName = "RTX 2080 by Indivia",
        shortBadge = "Indivia RTX 2080",
        driverDetail = "Virtualized Indivia RTX 2080 • DX12 / Vulkan Zero-Lag Bridge v537.58",
        score = 100,
        vramGb = 8,
        apiBridge = "DX12 + Vulkan 1.3 Async"
    ),
    INDIVIA_QUADRO_PRO(
        key = "indivia_quadro_pro",
        displayName = "Indivia Quadro VirGL Pro",
        shortBadge = "Indivia Quadro",
        driverDetail = "Virtualized Workstation VirGL • OpenGL 4.6 / DX11 Acceleration",
        score = 88,
        vramGb = 6,
        apiBridge = "VirGL + DXVK"
    ),
    VULKAN_ZINK_ASYNC(
        key = "vulkan_zink",
        displayName = "Vulkan Zink DXVK-Async",
        shortBadge = "Zink DXVK",
        driverDetail = "Hardware Vulkan Command Buffer Pass-Through",
        score = 78,
        vramGb = 4,
        apiBridge = "Vulkan + DXVK"
    ),
    SVGA_COMPAT(
        key = "svga_compat",
        displayName = "Standard SVGA Compatibility",
        shortBadge = "Basic SVGA",
        driverDetail = "Legacy Software Framebuffer (Higher Latency)",
        score = 52,
        vramGb = 1,
        apiBridge = "Software GDI"
    );

    companion object {
        fun fromKey(key: String): GpuDriverProfile =
            entries.firstOrNull { it.key == key } ?: INDIVIA_RTX_2080

        fun strongestFor(edition: WindowsEdition): GpuDriverProfile = when {
            edition.isWindows11 -> INDIVIA_RTX_2080
            else -> INDIVIA_RTX_2080
        }
    }
}

enum class CpuGovernorMode(
    val key: String,
    val displayName: String,
    val shortLabel: String,
    val detail: String,
    val score: Int
) {
    TURBO_PINNED(
        key = "turbo_pinned",
        displayName = "Strongest CPU • Multi-Thread Pinning",
        shortLabel = "Max Turbo JIT",
        detail = "Pins host performance cores with multi-threaded TCG JIT & zero-wait dispatch",
        score = 100
    ),
    PERFORMANCE(
        key = "performance",
        displayName = "Performance Scheduler",
        shortLabel = "Performance",
        detail = "High-priority thread affinity with dynamic clock scaling",
        score = 84
    ),
    BALANCED(
        key = "balanced",
        displayName = "Balanced Power Saver",
        shortLabel = "Balanced",
        detail = "Conservative thread scheduling to preserve battery",
        score = 64
    );

    companion object {
        fun fromKey(key: String): CpuGovernorMode =
            entries.firstOrNull { it.key == key } ?: TURBO_PINNED
    }
}

enum class FramePacingMode(
    val key: String,
    val displayName: String,
    val targetFps: Int,
    val frameTimeMs: Float,
    val score: Int
) {
    ZERO_LAG_120(
        key = "zero_lag_120",
        displayName = "120 Hz Zero-Copy Lock",
        targetFps = 120,
        frameTimeMs = 0.8f,
        score = 100
    ),
    SMOOTH_90(
        key = "smooth_90",
        displayName = "90 Hz Adaptive VSync",
        targetFps = 90,
        frameTimeMs = 2.1f,
        score = 86
    ),
    STANDARD_60(
        key = "standard_60",
        displayName = "60 Hz Standard",
        targetFps = 60,
        frameTimeMs = 4.6f,
        score = 68
    );

    companion object {
        fun fromKey(key: String): FramePacingMode =
            entries.firstOrNull { it.key == key } ?: ZERO_LAG_120
    }
}

data class VmRatingBreakdown(
    val cpuScore: Int,
    val gpuScore: Int,
    val memoryScore: Int,
    val latencyScore: Int,
    val overallScore: Int,
    val tierLabel: String,
    val isMaxedOut: Boolean
)

data class VmProfile(
    val id: Long = 0L,
    val name: String,
    val edition: WindowsEdition,
    val cpuCores: Int,
    val ramMb: Int,
    val storageGb: Int,
    val gpuDriver: GpuDriverProfile,
    val cpuGovernor: CpuGovernorMode,
    val framePacing: FramePacingMode,
    val displayResolution: String,
    val isoUri: String? = null,
    val isoFileName: String? = null,
    val isoSizeLabel: String? = null,
    val lastBootedAt: Long? = null,
    val totalUptimeMinutes: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val installedPackages: List<String> = emptyList(),
    val vmNotesText: String = ""
) {
    fun computeRating(telemetry: HostHardwareTelemetry): VmRatingBreakdown {
        val coreRatio = (cpuCores.toFloat() / telemetry.recommendedMaxVmCores.coerceAtLeast(1)).coerceIn(0.25f, 1f)
        val cpuScore = ((cpuGovernor.score * 0.65f) + (coreRatio * 100f * 0.35f)).toInt().coerceIn(40, 100)

        val gpuScore = gpuDriver.score

        val idealRam = edition.defaultRamMb.coerceAtMost(telemetry.recommendedMaxVmRamMb.coerceAtLeast(2048))
        val ramRatio = (ramMb.toFloat() / idealRam.coerceAtLeast(512)).coerceIn(0.35f, 1.0f)
        val memoryScore = (ramRatio * 100f).toInt().coerceIn(45, 100)

        val latencyScore = framePacing.score

        val overall = ((cpuScore * 0.30f) + (gpuScore * 0.35f) + (memoryScore * 0.15f) + (latencyScore * 0.20f))
            .toInt()
            .coerceIn(40, 100)

        val tier = when {
            overall >= 96 -> "S+ ZERO-LAG"
            overall >= 88 -> "S ULTRA"
            overall >= 76 -> "A FAST"
            else -> "B STANDARD"
        }

        val isMaxed = cpuGovernor == CpuGovernorMode.TURBO_PINNED &&
            gpuDriver == GpuDriverProfile.INDIVIA_RTX_2080 &&
            framePacing == FramePacingMode.ZERO_LAG_120 &&
            cpuCores >= telemetry.recommendedMaxVmCores

        return VmRatingBreakdown(
            cpuScore = cpuScore,
            gpuScore = gpuScore,
            memoryScore = memoryScore,
            latencyScore = latencyScore,
            overallScore = overall,
            tierLabel = tier,
            isMaxedOut = isMaxed
        )
    }
}
