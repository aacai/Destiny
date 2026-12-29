package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.module.NetworkModule
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.module.SharedPreferencesModule
import zhiqiu.app.destiny.ui.settings.SettingsScreen
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyThemeSkin
import zhiqiu.app.destiny.update.OhosUpdateNetworkHolder

/** 设置页：直接复用主工程 SettingsScreen，外观与主题偏好走 SharedPreferencesModule。 */
@Page("destiny_settings")
internal class SettingsPager : ComposePage() {
    @Composable
    override fun Screen() {
        val sp = acquireModule<SharedPreferencesModule>(SharedPreferencesModule.MODULE_NAME)
        OhosUpdateNetworkHolder.network = runCatching {
            acquireModule<NetworkModule>(NetworkModule.MODULE_NAME)
        }.getOrNull()
        var skin by remember {
            mutableStateOf(
                runCatching { DestinyThemeSkin.valueOf(sp.getString(DestinyThemeSkin.PrefKey)) }
                    .getOrDefault(DestinyThemeSkin.Oink),
            )
        }
        SettingsScreen(
            colorMode = if (dark) DestinyColorMode.Dark else DestinyColorMode.Light,
            onColorModeChange = { applyColorMode(it) },
            themeSkin = skin,
            onThemeSkinChange = { chosen ->
                skin = chosen
                sp.setString(DestinyThemeSkin.PrefKey, chosen.name)
            },
            onBack = { acquireModule<RouterModule>(RouterModule.MODULE_NAME).closePage() },
        )
    }
}
