@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import rgx.yuki.ui.components.SearchPage
import rgx.yuki.ui.navigation.Navigator

@Composable
fun SettingsSearchRoute(navigator: Navigator? = null) {
    var query by rememberSaveable { mutableStateOf("") }
    SearchPage(
        query = query,
        onQueryChange = { query = it },
        onBack = { navigator?.goBack() },
    )
}
