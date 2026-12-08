package com.aistra.hail.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.aistra.hail.R
import com.aistra.hail.app.FreezeConfiguration
import com.aistra.hail.app.FreezeMode
import com.aistra.hail.app.FreezeProvider
import com.aistra.hail.app.HailData
import com.aistra.hail.app.HailSettings
import com.aistra.hail.app.SettingsData
import com.aistra.hail.ui.main.MainFragment
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.FreezeProviderReadiness
import com.aistra.hail.utils.HIsland
import com.aistra.hail.utils.HPolicy
import com.aistra.hail.utils.HUI
import com.aistra.hail.utils.freezeProviderReadiness
import com.aistra.hail.utils.requestFreezeProviderPermission
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textview.MaterialTextView
import me.zhanghai.compose.preference.ProvidePreferenceTheme
import me.zhanghai.compose.preference.preferenceCategory

/**
 * The General settings screen.
 *
 * Shows a "Working mode" category with two expandable segmented lists (Provider and Mode) built
 * from radio-button options. Persistence goes through [HailSettings.setFreezeConfiguration] and is
 * gated by the shared [freezeProviderReadiness] helper so unusable configurations can't be stored.
 *
 * Navigation to this screen (task-3) and the settings-root row (task-4) are intentionally not wired
 * here yet.
 */
class GeneralFragment : MainFragment() {
    private var pendingFreezePermissionAction: (() -> Unit)? = null
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val action = pendingFreezePermissionAction
            pendingFreezePermissionAction = null
            if (granted) {
                HIsland.checkOwnerApp()
                action?.invoke()
            } else {
                HUI.showToast(R.string.permission_denied)
            }
        }

    private lateinit var composeView: ComposeView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        composeView =
            ComposeView(requireContext()).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                setContent {
                    AppTheme {
                        ProvidePreferenceTheme {
                            GeneralScreen()
                        }
                    }
                }
            }
        return composeView
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun GeneralScreen() {
        val settingsState = HailSettings.settingsData.collectAsState()

        val freezeProvider =
            rememberSettingState(
                settingsState,
                { it.freezeConfiguration?.provider?.id ?: HailData.MODE_DEFAULT },
            ) { providerId -> onFreezeProviderChanged(settingsState.value, providerId) }
        val freezeMode =
            rememberSettingState(
                settingsState,
                { it.freezeConfiguration?.mode?.id ?: FreezeMode.FORCE_STOP.id },
            ) { modeId -> onFreezeModeChanged(settingsState.value, modeId) }

        val providerValues = listOf(HailData.MODE_DEFAULT) + FreezeProvider.entries.map { it.id }
        val providerLabelById =
            providerValues.zip(resources.getStringArray(R.array.freeze_provider_entries).toList()).toMap()
        val modeLabelById =
            FreezeMode.entries
                .mapIndexed { index, mode ->
                    mode.id to resources.getStringArray(R.array.freeze_mode_entries)[index]
                }.toMap()

        LazyColumn(modifier = Modifier.fillMaxSize().animateContentSize()) {
            preferenceCategory(key = "working_mode", title = { Text(text = stringResource(R.string.working_mode)) })
            WorkingModeProviderRow(
                state = freezeProvider,
                providerValues = providerValues,
                providerLabelById = providerLabelById,
                onProviderSelected = { providerId -> freezeProvider.value = providerId },
            )
            WorkingModeModeRow(
                state = freezeMode,
                providerState = freezeProvider,
                modeLabelById = modeLabelById,
                onModeSelected = { modeId -> freezeMode.value = modeId },
            )
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun WorkingModeProviderRow(
        state: MutableState<String>,
        providerValues: List<String>,
        providerLabelById: Map<String, String>,
        onProviderSelected: (String) -> Unit,
    ) {
        var expanded by remember { mutableStateOf(false) }
        val providerId = state.value
        val currentLabel = providerLabelById[providerId] ?: providerId

        WorkingModeHeader(R.string.freeze_provider, currentLabel, expanded) { expanded = !expanded }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            itemsIndexed(items = providerValues, key = { _, id -> id }) { index, id ->
                val selected = id == providerId
                ListItem(
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = providerValues.size),
                    leadingContent = {
                        RadioButton(
                            selected = selected,
                            onClick = { onProviderSelected(id) },
                        )
                    },
                    headlineContent = { Text(text = providerLabelById[id] ?: id) },
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun WorkingModeModeRow(
        state: MutableState<String>,
        providerState: MutableState<String>,
        modeLabelById: Map<String, String>,
        onModeSelected: (String) -> Unit,
    ) {
        var expanded by remember { mutableStateOf(false) }
        val providerId = providerState.value
        val modeId = state.value
        val modeOptions =
            if (providerId == HailData.MODE_DEFAULT) {
                FreezeMode.entries
            } else {
                FreezeProvider
                    .fromId(providerId)
                    ?.supportedModes
                    ?.toList()
                    ?.sortedBy { FreezeMode.entries.indexOf(it) }
                    ?: emptyList()
            }
        val enabled = providerId != HailData.MODE_DEFAULT
        val currentLabel = modeLabelById[modeId] ?: modeId

        WorkingModeHeader(R.string.freeze_mode, currentLabel, expanded) { expanded = !expanded }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertical(),
            exit = shrinkVertical(),
        ) {
            itemsIndexed(items = modeOptions, key = { _, mode -> mode.id }) { index, mode ->
                val selected = mode.id == modeId
                ListItem(
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = modeOptions.size),
                    enabled = enabled,
                    leadingContent = {
                        RadioButton(
                            selected = selected,
                            onClick = { onModeSelected(mode.id) },
                            enabled = enabled,
                        )
                    },
                    headlineContent = { Text(text = modeLabelById[mode.id] ?: mode.id) },
                )
            }
        }
    }

    @Composable
    private fun WorkingModeHeader(
        titleId: Int,
        currentLabel: String,
        expanded: Boolean,
        onToggle: () -> Unit,
    ) = item {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { onToggle() },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(titleId),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = currentLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Icon(
                imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                contentDescription = null,
            )
        }
    }

    private fun onFreezeProviderChanged(
        settings: SettingsData,
        providerId: String,
    ) {
        if (providerId == HailData.MODE_DEFAULT) {
            applyFreezeConfiguration(null)
            return
        }
        val provider = FreezeProvider.fromId(providerId) ?: return
        val currentMode = settings.freezeConfiguration?.mode
        val mode =
            currentMode?.takeIf { it in provider.supportedModes } ?: provider.supportedModes.first()
        applyFreezeConfiguration(FreezeConfiguration(provider, mode))
    }

    private fun onFreezeModeChanged(
        settings: SettingsData,
        modeId: String,
    ) {
        val configuration =
            settings.freezeConfiguration?.provider?.let { provider ->
                FreezeMode.fromId(modeId)?.takeIf { it in provider.supportedModes }?.let { mode ->
                    FreezeConfiguration(provider, mode)
                }
            } ?: return
        applyFreezeConfiguration(configuration)
    }

    private fun applyFreezeConfiguration(configuration: FreezeConfiguration?) {
        if (configuration == null) {
            HailSettings.setFreezeConfiguration(null)
            return
        }
        when (freezeProviderReadiness(configuration)) {
            FreezeProviderReadiness.READY -> {
                HailSettings.setFreezeConfiguration(configuration)
            }

            FreezeProviderReadiness.PERMISSION_REQUIRED -> {
                requestFreezeProviderPermission(
                    configuration,
                    lifecycleScope,
                    { HailSettings.setFreezeConfiguration(configuration) },
                ) { permission, onReady ->
                    pendingFreezePermissionAction = onReady
                    requestPermissionLauncher.launch(permission)
                }
            }

            FreezeProviderReadiness.SETUP_REQUIRED -> {
                showDeviceOwnerSetup()
            }

            FreezeProviderReadiness.UNAVAILABLE -> {
                HUI.showToast(R.string.permission_denied)
            }
        }
    }

    private fun showDeviceOwnerSetup() {
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle(R.string.title_set_owner)
            .setMessage(getString(R.string.msg_set_owner, HPolicy.ADB_COMMAND))
            .setPositiveButton(android.R.string.ok, null)
            .setNeutralButton(android.R.string.copy) { _, _ -> HUI.copyText(HPolicy.ADB_COMMAND) }
            .show()
            .findViewById<MaterialTextView>(android.R.id.message)
            ?.setTextIsSelectable(true)
    }
}
