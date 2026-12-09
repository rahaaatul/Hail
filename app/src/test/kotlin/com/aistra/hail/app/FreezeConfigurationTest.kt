package com.aistra.hail.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class FreezeConfigurationTest {
    @Test
    fun `every provider accepts only its supported method matrix`() {
        FreezeProvider.entries.forEach { provider ->
            FreezeMode.entries.forEach { mode ->
                if (mode in provider.supportedModes) {
                    val configuration = FreezeConfiguration(provider, mode)

                    assertEquals(provider, configuration.provider)
                    assertEquals(mode, configuration.mode)
                    assertEquals(
                        configuration,
                        FreezeConfiguration.fromIds(provider.id, mode.id),
                    )
                    assertNotNull("Supported pair has no legacy mirror: ${provider.id}/${mode.id}", configuration.legacyValue)
                } else {
                    assertNull(
                        "Unsupported pair must not decode: ${provider.id}/${mode.id}",
                        FreezeConfiguration.fromIds(provider.id, mode.id),
                    )
                    assertThrows(IllegalArgumentException::class.java) {
                        FreezeConfiguration(provider, mode)
                    }
                }
            }
        }
    }

    @Test
    fun `provider method matrix contains every supported freeze pair`() {
        val actual =
            FreezeProvider.entries
                .flatMap { provider -> provider.supportedModes.map { mode -> provider to mode } }
                .toSet()
        val expected =
            setOf(
                FreezeProvider.ROOT_SHELL to FreezeMode.FORCE_STOP,
                FreezeProvider.ROOT_SHELL to FreezeMode.DISABLE,
                FreezeProvider.ROOT_SHELL to FreezeMode.HIDE,
                FreezeProvider.ROOT_SHELL to FreezeMode.SUSPEND,
                FreezeProvider.SHIZUKU to FreezeMode.FORCE_STOP,
                FreezeProvider.SHIZUKU to FreezeMode.DISABLE,
                FreezeProvider.SHIZUKU to FreezeMode.HIDE,
                FreezeProvider.SHIZUKU to FreezeMode.SUSPEND,
                FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER to FreezeMode.DISABLE,
                FreezeProvider.DHIZUKU to FreezeMode.HIDE,
                FreezeProvider.DHIZUKU to FreezeMode.SUSPEND,
                FreezeProvider.DEVICE_OWNER to FreezeMode.HIDE,
                FreezeProvider.DEVICE_OWNER to FreezeMode.SUSPEND,
                FreezeProvider.ISLAND to FreezeMode.HIDE,
                FreezeProvider.ISLAND to FreezeMode.SUSPEND,
                FreezeProvider.PRIVILEGED_APP to FreezeMode.FORCE_STOP,
                FreezeProvider.PRIVILEGED_APP to FreezeMode.DISABLE,
            )

        assertEquals(expected, actual)
    }

    @Test
    fun `legacy values decode exactly and round trip through split ids`() {
        HailData.WORKING_MODE_VALUES
            .filterNot { it == HailData.MODE_DEFAULT }
            .forEach { workingMode ->
                val configuration = FreezeConfiguration.fromLegacy(workingMode)

                assertNotNull("Unmapped legacy mode: $workingMode", configuration)
                assertEquals(workingMode, configuration?.legacyValue)
                assertEquals(
                    configuration,
                    FreezeConfiguration.fromIds(configuration?.provider?.id.orEmpty(), configuration?.mode?.id.orEmpty()),
                )
            }
    }

    @Test
    fun `provider capability matrix remains provider specific`() {
        assertTrue(FreezeProvider.ROOT_SHELL.supports(ProviderCapability.TERMINAL))
        assertTrue(FreezeProvider.SHIZUKU.supports(ProviderCapability.TERMINAL))
        assertFalse(FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER.supports(ProviderCapability.TERMINAL))
        assertFalse(FreezeProvider.DHIZUKU.supports(ProviderCapability.SHELL_COMMANDS))
        assertFalse(FreezeProvider.DEVICE_OWNER.supports(ProviderCapability.SHELL_COMMANDS))
        assertFalse(FreezeProvider.ISLAND.supports(ProviderCapability.FORCE_STOP))
        assertTrue(FreezeProvider.PRIVILEGED_APP.supports(ProviderCapability.FORCE_STOP))

        assertTrue(FreezeProvider.DHIZUKU.supports(ProviderCapability.UNINSTALL))
        assertTrue(FreezeProvider.DEVICE_OWNER.supports(ProviderCapability.UNINSTALL))
        assertFalse(FreezeProvider.ISLAND.supports(ProviderCapability.UNINSTALL))
        assertFalse(FreezeProvider.PRIVILEGED_APP.supports(ProviderCapability.UNINSTALL))
    }

    @Test
    fun `default and unknown legacy values do not create configurations`() {
        assertNull(FreezeConfiguration.fromLegacy(HailData.MODE_DEFAULT))
        assertNull(FreezeConfiguration.fromLegacy("unknown_mode"))
        assertNull(FreezeConfiguration.fromIds("unknown_provider", FreezeMode.HIDE.id))
        assertNull(FreezeConfiguration.fromIds(FreezeProvider.ISLAND.id, "unknown_mode"))
    }
}
