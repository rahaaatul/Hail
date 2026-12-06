package com.aistra.hail.app

internal enum class FreezeMode(
    val id: String,
) {
    FORCE_STOP(HailData.STOP),
    DISABLE(HailData.DISABLE),
    HIDE(HailData.HIDE),
    SUSPEND(HailData.SUSPEND),

    ;

    companion object {
        fun fromId(id: String): FreezeMode? = entries.firstOrNull { it.id == id }
    }
}

internal enum class ProviderCapability {
    LOCK_SCREEN,
    FORCE_STOP,
    UNINSTALL,
    REINSTALL,
    SHELL_COMMANDS,
    TERMINAL,
}

internal enum class FreezeProvider(
    val id: String,
    val supportedModes: Set<FreezeMode>,
    val capabilities: Set<ProviderCapability>,
) {
    ROOT_SHELL(
        "root_shell",
        setOf(FreezeMode.FORCE_STOP, FreezeMode.DISABLE, FreezeMode.HIDE, FreezeMode.SUSPEND),
        setOf(
            ProviderCapability.LOCK_SCREEN,
            ProviderCapability.FORCE_STOP,
            ProviderCapability.UNINSTALL,
            ProviderCapability.REINSTALL,
            ProviderCapability.SHELL_COMMANDS,
            ProviderCapability.TERMINAL,
        ),
    ),
    SHIZUKU(
        "shizuku",
        setOf(FreezeMode.FORCE_STOP, FreezeMode.DISABLE, FreezeMode.HIDE, FreezeMode.SUSPEND),
        setOf(
            ProviderCapability.LOCK_SCREEN,
            ProviderCapability.FORCE_STOP,
            ProviderCapability.UNINSTALL,
            ProviderCapability.REINSTALL,
            ProviderCapability.SHELL_COMMANDS,
            ProviderCapability.TERMINAL,
        ),
    ),
    ROOT_GRANTED_PACKAGE_MANAGER(
        "root_package_manager",
        setOf(FreezeMode.DISABLE),
        setOf(
            ProviderCapability.LOCK_SCREEN,
            ProviderCapability.FORCE_STOP,
            ProviderCapability.UNINSTALL,
            ProviderCapability.REINSTALL,
            ProviderCapability.SHELL_COMMANDS,
        ),
    ),
    DHIZUKU(
        "dhizuku",
        setOf(FreezeMode.HIDE, FreezeMode.SUSPEND),
        setOf(ProviderCapability.LOCK_SCREEN, ProviderCapability.FORCE_STOP, ProviderCapability.UNINSTALL),
    ),
    DEVICE_OWNER(
        "device_owner",
        setOf(FreezeMode.HIDE, FreezeMode.SUSPEND),
        setOf(ProviderCapability.LOCK_SCREEN, ProviderCapability.FORCE_STOP, ProviderCapability.UNINSTALL),
    ),
    ISLAND("island", setOf(FreezeMode.HIDE, FreezeMode.SUSPEND), emptySet()),
    PRIVILEGED_APP(
        "privileged_app",
        setOf(FreezeMode.FORCE_STOP, FreezeMode.DISABLE),
        setOf(ProviderCapability.FORCE_STOP),
    ),

    ;

    companion object {
        fun fromId(id: String): FreezeProvider? = entries.firstOrNull { it.id == id }
    }

    fun supports(capability: ProviderCapability): Boolean = capability in capabilities
}

internal data class FreezeConfiguration(
    val provider: FreezeProvider,
    val mode: FreezeMode,
) {
    init {
        require(mode in provider.supportedModes)
    }

    val legacyValue: String?
        get() =
            when (provider to mode) {
                FreezeProvider.ROOT_SHELL to FreezeMode.FORCE_STOP -> HailData.MODE_SU_STOP
                FreezeProvider.ROOT_SHELL to FreezeMode.DISABLE -> HailData.MODE_SU_DISABLE
                FreezeProvider.ROOT_SHELL to FreezeMode.HIDE -> HailData.MODE_SU_HIDE
                FreezeProvider.ROOT_SHELL to FreezeMode.SUSPEND -> HailData.MODE_SU_SUSPEND
                FreezeProvider.SHIZUKU to FreezeMode.FORCE_STOP -> HailData.MODE_SHIZUKU_STOP
                FreezeProvider.SHIZUKU to FreezeMode.DISABLE -> HailData.MODE_SHIZUKU_DISABLE
                FreezeProvider.SHIZUKU to FreezeMode.HIDE -> HailData.MODE_SHIZUKU_HIDE
                FreezeProvider.SHIZUKU to FreezeMode.SUSPEND -> HailData.MODE_SHIZUKU_SUSPEND
                FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER to FreezeMode.DISABLE -> HailData.MODE_JAILBREAK_DISABLE
                FreezeProvider.DHIZUKU to FreezeMode.HIDE -> HailData.MODE_DHIZUKU_HIDE
                FreezeProvider.DHIZUKU to FreezeMode.SUSPEND -> HailData.MODE_DHIZUKU_SUSPEND
                FreezeProvider.DEVICE_OWNER to FreezeMode.HIDE -> HailData.MODE_OWNER_HIDE
                FreezeProvider.DEVICE_OWNER to FreezeMode.SUSPEND -> HailData.MODE_OWNER_SUSPEND
                FreezeProvider.ISLAND to FreezeMode.HIDE -> HailData.MODE_ISLAND_HIDE
                FreezeProvider.ISLAND to FreezeMode.SUSPEND -> HailData.MODE_ISLAND_SUSPEND
                FreezeProvider.PRIVILEGED_APP to FreezeMode.FORCE_STOP -> HailData.MODE_PRIVAPP_STOP
                FreezeProvider.PRIVILEGED_APP to FreezeMode.DISABLE -> HailData.MODE_PRIVAPP_DISABLE
                else -> null
            }

    companion object {
        fun fromIds(
            providerId: String,
            modeId: String,
        ): FreezeConfiguration? =
            FreezeProvider.fromId(providerId)?.let { provider ->
                FreezeMode
                    .fromId(modeId)
                    ?.takeIf { it in provider.supportedModes }
                    ?.let { mode -> FreezeConfiguration(provider, mode) }
            }

        fun fromLegacy(workingMode: String): FreezeConfiguration? = legacyConfigurations[workingMode]

        private val legacyConfigurations =
            mapOf(
                HailData.MODE_SU_STOP to FreezeConfiguration(FreezeProvider.ROOT_SHELL, FreezeMode.FORCE_STOP),
                HailData.MODE_SU_DISABLE to FreezeConfiguration(FreezeProvider.ROOT_SHELL, FreezeMode.DISABLE),
                HailData.MODE_SU_HIDE to FreezeConfiguration(FreezeProvider.ROOT_SHELL, FreezeMode.HIDE),
                HailData.MODE_SU_SUSPEND to FreezeConfiguration(FreezeProvider.ROOT_SHELL, FreezeMode.SUSPEND),
                HailData.MODE_SHIZUKU_STOP to FreezeConfiguration(FreezeProvider.SHIZUKU, FreezeMode.FORCE_STOP),
                HailData.MODE_SHIZUKU_DISABLE to FreezeConfiguration(FreezeProvider.SHIZUKU, FreezeMode.DISABLE),
                HailData.MODE_SHIZUKU_HIDE to FreezeConfiguration(FreezeProvider.SHIZUKU, FreezeMode.HIDE),
                HailData.MODE_SHIZUKU_SUSPEND to FreezeConfiguration(FreezeProvider.SHIZUKU, FreezeMode.SUSPEND),
                HailData.MODE_JAILBREAK_DISABLE to FreezeConfiguration(FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER, FreezeMode.DISABLE),
                HailData.MODE_DHIZUKU_HIDE to FreezeConfiguration(FreezeProvider.DHIZUKU, FreezeMode.HIDE),
                HailData.MODE_DHIZUKU_SUSPEND to FreezeConfiguration(FreezeProvider.DHIZUKU, FreezeMode.SUSPEND),
                HailData.MODE_OWNER_HIDE to FreezeConfiguration(FreezeProvider.DEVICE_OWNER, FreezeMode.HIDE),
                HailData.MODE_OWNER_SUSPEND to FreezeConfiguration(FreezeProvider.DEVICE_OWNER, FreezeMode.SUSPEND),
                HailData.MODE_ISLAND_HIDE to FreezeConfiguration(FreezeProvider.ISLAND, FreezeMode.HIDE),
                HailData.MODE_ISLAND_SUSPEND to FreezeConfiguration(FreezeProvider.ISLAND, FreezeMode.SUSPEND),
                HailData.MODE_PRIVAPP_STOP to FreezeConfiguration(FreezeProvider.PRIVILEGED_APP, FreezeMode.FORCE_STOP),
                HailData.MODE_PRIVAPP_DISABLE to FreezeConfiguration(FreezeProvider.PRIVILEGED_APP, FreezeMode.DISABLE),
            )
    }
}
