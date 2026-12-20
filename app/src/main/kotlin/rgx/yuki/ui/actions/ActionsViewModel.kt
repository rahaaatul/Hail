package rgx.yuki.ui.actions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rgx.yuki.utils.ActionsRepository
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.LaunchAction
import rgx.yuki.utils.Packages

class ActionsViewModel : ViewModel() {
    val ui = ActionsUiState()

    fun loadActions() {
        viewModelScope.launch {
            val actions = ActionsRepository.loadAll()
            ui.actionRows = withContext(Dispatchers.IO) { resolveRows(actions) }
            ui.pickerApps =
                withContext(Dispatchers.IO) {
                    AppMetaCache.getInstalledApplicationsCacheFirst()
                }
        }
    }

    private fun resolveRows(actions: List<LaunchAction>): List<ActionRow> =
        actions.map { action ->
            ActionRow(
                action = action,
                launchApp = resolveApp(action.launchPackage),
                unfreezeApps = action.unfreezePackages.map(::resolveApp),
            )
        }

    private fun resolveApp(packageName: String): ResolvedApp =
        ResolvedApp(
            name = AppMetaCache.displayName(packageName),
            applicationInfo = Packages.getApplicationInfoOrNull(packageName),
        )
}
