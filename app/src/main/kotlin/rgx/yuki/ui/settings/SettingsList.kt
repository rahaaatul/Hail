package rgx.yuki.ui.settings

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import rgx.yuki.R
import rgx.yuki.ui.icons.About
import rgx.yuki.ui.icons.Advanced
import rgx.yuki.ui.icons.Appearance
import rgx.yuki.ui.icons.Automation
import rgx.yuki.ui.icons.Data
import rgx.yuki.ui.icons.Developer
import rgx.yuki.ui.icons.General
import rgx.yuki.ui.icons.Privacy
import rgx.yuki.ui.icons.Security

data class SettingsRowModel(
    val id: String,
    @StringRes val title: Int,
    val icon: ImageVector,
    val iconColor: SettingsTileColor,
    @StringRes val subtitle: Int? = null,
)

internal data class SettingsGroupModel(
    val id: String,
    val rows: List<SettingsRowModel>,
)

internal val settingsGroups: List<SettingsGroupModel> =
    listOf(
        SettingsGroupModel(
            id = "general",
            rows =
                listOf(
                    SettingsRowModel(
                        id = "general",
                        title = R.string.title_general,
                        icon = General,
                        iconColor = SettingsTileColor.GRAY,
                    ),
                    SettingsRowModel(
                        id = "appearance",
                        title = R.string.title_appearance,
                        icon = Appearance,
                        iconColor = SettingsTileColor.PINK,
                    ),
                ),
        ),
        SettingsGroupModel(
            id = "security",
            rows =
                listOf(
                    SettingsRowModel(
                        id = "security",
                        title = R.string.title_security,
                        icon = Security,
                        iconColor = SettingsTileColor.ORANGE,
                    ),
                    SettingsRowModel(
                        id = "privacy",
                        title = R.string.title_privacy,
                        icon = Privacy,
                        iconColor = SettingsTileColor.GREEN,
                    ),
                    SettingsRowModel(
                        id = "data",
                        title = R.string.title_data,
                        icon = Data,
                        iconColor = SettingsTileColor.TEAL,
                    ),
                ),
        ),
        SettingsGroupModel(
            id = "advanced",
            rows =
                listOf(
                    SettingsRowModel(
                        id = "advanced",
                        title = R.string.title_advanced,
                        icon = Advanced,
                        iconColor = SettingsTileColor.PURPLE,
                    ),
                    SettingsRowModel(
                        id = "automation",
                        title = R.string.title_automation,
                        icon = Automation,
                        iconColor = SettingsTileColor.BROWN,
                    ),
                    SettingsRowModel(
                        id = "developer",
                        title = R.string.title_developer,
                        icon = Developer,
                        iconColor = SettingsTileColor.INDIGO,
                    ),
                ),
        ),
        SettingsGroupModel(
            id = "about",
            rows =
                listOf(
                    SettingsRowModel(
                        id = "about",
                        title = R.string.title_about,
                        icon = About,
                        iconColor = SettingsTileColor.BLUE,
                    ),
                ),
        ),
    )
