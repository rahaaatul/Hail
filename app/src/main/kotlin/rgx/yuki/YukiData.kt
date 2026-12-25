package rgx.yuki

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.launch
import rgx.yuki.BuildConfig
import rgx.yuki.utils.StateWriter

object YukiData {
    const val URL_WHY_FREE_SOFTWARE = "https://www.gnu.org/philosophy/free-software-even-more-important.html"
    const val URL_GITHUB = "https://github.com/rahaaatul/Yuki"
    const val URL_README = "$URL_GITHUB#readme"
    const val URL_RELEASES = "$URL_GITHUB/releases"
    const val URL_TELEGRAM = "https://t.me/+yvRXYTounDIxODFl"
    const val URL_QQ = "http://qm.qq.com/cgi-bin/qm/qr?k=I2g_Ymanc6bQMo4cVKTG0knARE0twtSG"
    const val URL_FDROID = "https://f-droid.org/packages/${BuildConfig.APPLICATION_ID}"
    const val URL_ALIPAY = "https://qr.alipay.com/tsx02922ajwj6xekqyd1rbf"
    const val URL_ALIPAY_API = "alipays://platformapi/startapp?saId=10000007&qrcode=$URL_ALIPAY"
    const val URL_KOFI = "https://ko-fi.com/aistra0528"
    const val URL_LIBERAPAY = "https://liberapay.com/aistra0528"
    const val URL_PAYPAL = "https://www.paypal.me/aistra0528"
    const val URL_TRANSLATE = "https://hosted.weblate.org/engage/yuki/"
    const val VERSION = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
    internal const val KEY_ID = "id"
    const val KEY_TAG = "tag"
    internal const val KEY_TAGS = "tags"
    internal const val KEY_PINNED = "pinned"
    internal const val KEY_WHITELISTED = "whitelisted"
    const val KEY_PACKAGE = "package"
    const val KEY_FROZEN = "frozen"
    const val SORT_BY = "sort_by"
    const val SORT_NAME = "name"
    const val SORT_INSTALL = "install"
    const val SORT_UPDATE = "update"
    const val SORT_SIZE = "size"
    const val SORT_LAST_USED = "last_used"
    const val SORT_MOST_USED = "most_used"
    const val FILTER_USER_APPS = "filter_user_apps"
    const val FILTER_SYSTEM_APPS = "filter_system_apps"
    const val FILTER_ENABLED_APPS = "filter_enabled_apps"
    const val FILTER_DISABLED_APPS = "filter_disabled_apps"
    const val FILTER_SUSPENDED_APPS = "filter_suspended_apps"
    const val FILTER_HIDDEN_APPS = "filter_hidden_apps"
    const val FILTER_STOPPED_APPS = "filter_stopped_apps"
    const val FILTER_UNINSTALLED_APPS = "filter_uninstalled_apps"
    const val OWNER = "owner_"
    const val DHIZUKU = "dhizuku_"
    const val SU = "su_"
    const val JAILBREAK = "jailbreak_"
    const val SHIZUKU = "shizuku_"
    const val ISLAND = "island_"
    const val PRIVAPP = "privapp_"
    const val STOP = "stop"
    const val DISABLE = "disable"
    const val HIDE = "hide"
    const val SUSPEND = "suspend"
    const val WORKING_MODE = "working_mode"
    const val MODE_DEFAULT = "default"
    const val MODE_SHIZUKU_STOP = SHIZUKU + STOP
    const val MODE_SHIZUKU_DISABLE = SHIZUKU + DISABLE
    const val MODE_SHIZUKU_HIDE = SHIZUKU + HIDE
    const val MODE_SHIZUKU_SUSPEND = SHIZUKU + SUSPEND
    const val MODE_SU_STOP = SU + STOP
    const val MODE_SU_DISABLE = SU + DISABLE
    const val MODE_SU_HIDE = SU + HIDE
    const val MODE_SU_SUSPEND = SU + SUSPEND
    const val MODE_JAILBREAK_DISABLE = JAILBREAK + DISABLE
    const val MODE_DHIZUKU_HIDE = DHIZUKU + HIDE
    const val MODE_DHIZUKU_SUSPEND = DHIZUKU + SUSPEND
    const val MODE_OWNER_HIDE = OWNER + HIDE
    const val MODE_OWNER_SUSPEND = OWNER + SUSPEND
    const val MODE_ISLAND_HIDE = ISLAND + HIDE
    const val MODE_ISLAND_SUSPEND = ISLAND + SUSPEND
    const val MODE_PRIVAPP_STOP = PRIVAPP + STOP
    const val MODE_PRIVAPP_DISABLE = PRIVAPP + DISABLE
    val WORKING_MODE_VALUES =
        listOf(
            MODE_DEFAULT,
            MODE_SHIZUKU_STOP,
            MODE_SHIZUKU_DISABLE,
            MODE_SHIZUKU_HIDE,
            MODE_SHIZUKU_SUSPEND,
            MODE_SU_STOP,
            MODE_SU_DISABLE,
            MODE_SU_HIDE,
            MODE_SU_SUSPEND,
            MODE_JAILBREAK_DISABLE,
            MODE_DHIZUKU_HIDE,
            MODE_DHIZUKU_SUSPEND,
            MODE_OWNER_HIDE,
            MODE_OWNER_SUSPEND,
            MODE_ISLAND_HIDE,
            MODE_ISLAND_SUSPEND,
            MODE_PRIVAPP_STOP,
            MODE_PRIVAPP_DISABLE,
        )
    const val BIOMETRIC_LOGIN = "biometric_login"
    const val APP_THEME = "app_theme"
    const val FOLLOW_SYSTEM = "follow_system"
    const val THEME_LIGHT = "theme_light"
    const val THEME_DARK = "theme_dark"
    val APP_THEME_VALUES = listOf(FOLLOW_SYSTEM, THEME_LIGHT, THEME_DARK)
    const val ICON_PACK = "icon_pack"
    const val GRAYSCALE_ICON = "grayscale_icon"
    const val HIDE_SECTION_HEADERS = "hide_section_headers"
    const val COMPACT_ICON = "compact_icon"
    const val SYNTHESIZE_ADAPTIVE_ICONS = "synthesize_adaptive_icons"
    const val HOME_FONT_SIZE = "home_font_size_f"
    const val FUZZY_SEARCH = "fuzzy_search"
    const val NINE_KEY_SEARCH = "nine_key"
    const val TILE_ACTION = "tile_action"
    const val ACTION_NONE = "none"
    const val ACTION_FREEZE_ALL = "freeze_all"
    const val ACTION_UNFREEZE_ALL = "unfreeze_all"
    const val ACTION_FREEZE_NON_WHITELISTED = "freeze_non_whitelisted"
    const val ACTION_LOCK = "lock"
    const val ACTION_LOCK_FREEZE = "lock_freeze"
    val TILE_ACTION_VALUES =
        listOf(
            AUTO_FREEZE_AFTER_LOCK,
            ACTION_FREEZE_ALL,
            ACTION_UNFREEZE_ALL,
            ACTION_FREEZE_NON_WHITELISTED,
            ACTION_LOCK,
            ACTION_LOCK_FREEZE,
        )
    const val AUTO_FREEZE_AFTER_LOCK = "auto_freeze_after_lock"
    const val AUTO_FREEZE_DELAY = "auto_freeze_delay_f"
    const val SKIP_WHILE_CHARGING = "skip_while_charging"
    const val SKIP_FOREGROUND_APP = "skip_foreground_app"
    const val SKIP_NOTIFYING_APP = "skip_notifying_app"
    const val DYNAMIC_SHORTCUT_ACTION = "dynamic_shortcut_action"
    val DYNAMIC_SHORTCUT_ACTIONS =
        listOf(
            ACTION_NONE,
            ACTION_FREEZE_ALL,
            ACTION_UNFREEZE_ALL,
            ACTION_FREEZE_NON_WHITELISTED,
            ACTION_LOCK,
            ACTION_LOCK_FREEZE,
        )

    // ── Settings compatibility delegations ──
    // YukiSettings is the canonical settings facade; these delegations keep the members available
    // on YukiData for call sites outside this refactor's scope (the T7/T3 UI files). New code must
    // use YukiSettings directly.

    val sortBy get() = YukiSettings.sortBy

    fun sortAscending(sort: String): Boolean = YukiSettings.sortAscending(sort)

    val filterUserApps get() = YukiSettings.filterUserApps
    val filterSystemApps get() = YukiSettings.filterSystemApps
    val filterEnabledApps get() = YukiSettings.filterEnabledApps
    val filterDisabledApps get() = YukiSettings.filterDisabledApps
    val filterSuspendedApps get() = YukiSettings.filterSuspendedApps
    val filterHiddenApps get() = YukiSettings.filterHiddenApps
    val filterStoppedApps get() = YukiSettings.filterStoppedApps
    val filterUninstalledApps get() = YukiSettings.filterUninstalledApps
    val workingMode get() = YukiSettings.workingMode
    val iconPack get() = YukiSettings.iconPack
    val grayscaleIcon get() = YukiSettings.grayscaleIcon
    val compactIcon get() = YukiSettings.compactIcon
    val synthesizeAdaptiveIcons get() = YukiSettings.synthesizeAdaptiveIcons
    val homeFontSize get() = YukiSettings.homeFontSize
    val nineKeySearch get() = YukiSettings.nineKeySearch

    // ── Room-backed state (checked apps + tags) ──

    // Compose-observable snapshot of the checked package names. Bumped on every add/remove so
    // composables that read it (e.g. AppsAppBar.allSelected) recompose when the checked set changes.
    private val _checkedPackages = mutableStateOf<Set<String>>(emptySet())
    val checkedPackages: State<Set<String>> = _checkedPackages

    internal fun resetCheckedPackagesStateForTest() {
        _checkedPackages.value = emptySet()
    }

    /** Re-syncs the Compose-observable checked set from the Room-backed list. */
    internal fun syncCheckedPackagesState() {
        _checkedPackages.value = checkedList.map { it.packageName }.toSet()
    }

    val checkedList: MutableList<YukiAppInfo> get() = YukiDataStore.checkedList

    fun isChecked(packageName: String): Boolean {
        if (packageName == BuildConfig.APPLICATION_ID) return false
        // Keep the Compose-observable snapshot in sync with the Room-backed list.
        _checkedPackages.value = checkedList.map { it.packageName }.toSet()
        return checkedList.any { it.packageName == packageName }
    }

    fun addCheckedApp(
        packageName: String,
        tagId: Int = 0,
        saveApps: Boolean = true,
    ) {
        if (packageName == BuildConfig.APPLICATION_ID) return
        checkedList.add(YukiAppInfo(packageName, tagIdList = mutableListOf(tagId)))
        _checkedPackages.value = checkedList.map { it.packageName }.toSet()
        if (saveApps) {
            // Row-level write through StateWriter instead of a full snapshot diff.
            YukiDataStore.scope.launch { StateWriter.addChecked(packageName, tagId) }
        }
    }

    fun removeCheckedApp(
        packageName: String,
        saveApps: Boolean = true,
    ) {
        if (packageName == BuildConfig.APPLICATION_ID) return
        checkedList.removeAll { it.packageName == packageName }
        _checkedPackages.value = checkedList.map { it.packageName }.toSet()
        if (saveApps) {
            // Row-level write through StateWriter instead of a full snapshot diff.
            YukiDataStore.scope.launch { StateWriter.removeChecked(packageName) }
        }
    }

    fun saveApps() = YukiDataStore.save()

    val tags: MutableList<Pair<String, Int>> get() = YukiDataStore.tags

    fun saveTags() = YukiDataStore.save()

    suspend fun flush() = YukiDataStore.flush()

    fun warmUp() = YukiDataStore.warmUp()
}
