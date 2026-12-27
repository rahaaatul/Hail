package rgx.yuki.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rgx.yuki.YukiAppManager
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.PackageState
import rgx.yuki.utils.SettingsData
import rgx.yuki.utils.SettingsDataStore
import rgx.yuki.utils.StateWriter

/**
 * ViewModel for the Home screen (T4, plan decisions D1/D5, C9).
 *
 * Combines [AppMetaCache.revision], [SettingsDataStore.settingsFlow] and local user inputs
 * (selection/query/tag) into a single [uiState]. Section bucketing lives in
 * [HomeSectionBuilder]; this class owns state inputs and mutations, delegating to
 * the same APIs as the Home screen (Ruling F): freeze via
 * [YukiAppManager.setListFrozen], pin/tag/remove/import via [YukiData].
 */
class HomeViewModel : ViewModel() {
    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }

    private data class Inputs(
        val selection: Set<String> = emptySet(),
        val query: String = "",
        val tag: String? = null,
        val refresh: Int = 0,
    )

    private val inputs = MutableStateFlow(Inputs())

    private val _overflowVisible = MutableStateFlow(false)
    val overflowVisible: StateFlow<Boolean> = _overflowVisible

    private val _filterVisible = MutableStateFlow(false)
    val filterVisible: StateFlow<Boolean> = _filterVisible

    fun setSheetVisible(
        overflow: Boolean? = null,
        filter: Boolean? = null,
    ) {
        overflow?.let { _overflowVisible.value = it }
        filter?.let { _filterVisible.value = it }
    }

    val uiState: StateFlow<HomeUiState> =
        combine(
            AppMetaCache.revision,
            YukiSettings.settingsData,
            inputs,
        ) { _, settings, inputs ->
            buildUiState(settings, inputs)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            HomeUiState(
                sections = emptyList(),
                selection = emptySet(),
                query = "",
                tag = null,
                sortBy = YukiData.SORT_NAME,
                sortDirections = emptyMap(),
                tagCounts =
                    buildMap<String?, Int> {
                        put(null, 0)
                        YukiData.tags.forEach { entry -> put(entry.first, 0) }
                    },
            ),
        )

    /**
     * Builds [Map<String?, Int>] tag counts from the UNFILTERED [checkedList].
     * Key is the tag name, with `null` key = "All" representing distinct package count.
     * "All" count = total number of distinct packages in checkedList.
     * Per-tag count = number of apps in checkedList whose tagIdList contains that tag's id.
     */
    private fun buildUiState(
        settings: SettingsData,
        inputs: Inputs,
    ): HomeUiState {
        // Tag name → id (YukiData.tags pairs name with id). An unknown name matches
        // nothing (sentinel -1, tag ids are never negative); null tag means "all".
        val tagId: Int? =
            when (inputs.tag) {
                null -> null
                else -> YukiData.tags.firstOrNull { it.first == inputs.tag }?.second ?: -1
            }
        val query = inputs.query.trim()
        val filtered = HomeSectionBuilder.filterHomeApps(YukiData.checkedList, tagId, query, settings)
        return HomeUiState(
            sections = HomeSectionBuilder.buildSections(filtered, settings),
            selection = inputs.selection,
            query = inputs.query,
            tag = inputs.tag,
            sortBy = settings.sortBy,
            sortDirections = settings.sortDirections,
            tagCounts =
                buildMap<String?, Int> {
                    put(null, YukiData.checkedList.size)
                    for (entry in YukiData.tags) {
                        put(
                            entry.first,
                            YukiData.checkedList.count { app -> entry.second in app.tagIdList },
                        )
                    }
                },
        )
    }

    fun setQuery(query: String) {
        inputs.update { it.copy(query = query) }
    }

    fun selectTag(tag: String?) {
        inputs.update { it.copy(tag = tag) }
    }

    /** Forces [uiState] to recompute (e.g. after filter/sort changes that already persist via YukiSettings). */
    val refresh: () -> Unit = { inputs.update { it.copy(refresh = it.refresh + 1) } }

    fun toggleSelection(packageName: String) {
        inputs.update { current ->
            val selected = current.selection
            current.copy(selection = if (packageName in selected) selected - packageName else selected + packageName)
        }
    }

    fun selectAllVisible(packageNames: Collection<String>) {
        inputs.update { it.copy(selection = it.selection + packageNames) }
    }

    fun clearSelection() {
        inputs.update { it.copy(selection = emptySet()) }
    }

    fun setFrozen(
        frozen: Boolean,
        packageNames: Collection<String>,
    ) {
        val nameSet = packageNames.toSet()
        val targets =
            YukiData.checkedList
                .map { it.packageName }
                .filter { it in nameSet && YukiAppManager.isAppFrozen(it) != frozen }
        if (targets.isEmpty()) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                YukiAppManager.setListFrozen(frozen, targets)
            }
        }
    }

    fun togglePin(packageName: String) {
        val app = YukiData.checkedList.firstOrNull { it.packageName == packageName } ?: return
        app.pinned = !app.pinned
        // Row-level write through StateWriter instead of a full snapshot diff.
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                StateWriter.setPinned(packageName, app.pinned)
            }
        }
    }

    fun applyTagSet(
        packageNames: Collection<String>,
        tagId: Int,
        add: Boolean,
    ) {
        val nameSet = packageNames.toSet()
        var changed = false
        val affected = mutableListOf<String>()
        for (app in YukiData.checkedList) {
            if (app.packageName !in nameSet) continue
            if (add) {
                if (tagId !in app.tagIdList) {
                    app.tagIdList.add(tagId)
                    changed = true
                    affected += app.packageName
                }
            } else if (app.tagIdList.removeAll { it == tagId }) {
                changed = true
                affected += app.packageName
            }
        }
        if (changed) {
            // Row-level write through StateWriter instead of a full snapshot diff.
            viewModelScope.launch {
                withContext(Dispatchers.IO) {
                    for (pkg in affected) {
                        val app = YukiData.checkedList.firstOrNull { it.packageName == pkg } ?: continue
                        StateWriter.setTags(pkg, app.tagIdList.toList())
                    }
                }
            }
        }
    }

    fun removeFromChecked(packageNames: Collection<String>) {
        var changed = false
        val removed = mutableSetOf<String>()
        for (packageName in packageNames) {
            if (YukiData.isChecked(packageName)) {
                YukiData.removeCheckedApp(packageName, saveApps = false)
                removed += packageName
                changed = true
            }
        }
        if (changed) YukiData.saveApps()
        inputs.update { it.copy(selection = it.selection - removed) }
    }

    /** Adds installed, not-yet-checked packages (legacy import semantics); returns how many were added. */
    fun importPackages(
        names: Collection<String>,
        tagId: Int = 0,
    ): Int {
        var added = 0
        for (rawName in names) {
            val packageName = rawName.trim()
            if (packageName.isNotEmpty() && PackageState.isInstalled(packageName) && !YukiData.isChecked(packageName)) {
                YukiData.addCheckedApp(packageName, tagId, saveApps = false)
                added++
            }
        }
        if (added > 0) YukiData.saveApps()
        return added
    }
}
