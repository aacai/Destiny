package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.*
import com.tencent.kuikly.compose.ComposeContainer
import com.tencent.kuikly.compose.setContent
import com.tencent.kuikly.compose.foundation.background
import com.tencent.kuikly.compose.foundation.clickable
import com.tencent.kuikly.compose.foundation.layout.*
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.foundation.Canvas
import com.tencent.kuikly.compose.ui.Alignment
import com.tencent.kuikly.compose.ui.geometry.Offset
import com.tencent.kuikly.compose.ui.geometry.Size
import com.tencent.kuikly.compose.ui.graphics.drawscope.Stroke
import zhiqiu.app.destiny.ui.*
import zhiqiu.app.destiny.ui.components.*
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.text.font.FontWeight
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.module.SharedPreferencesModule
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import zhiqiu.applewidgets.kmp.oink.theme.*

internal abstract class ComposePage : ComposeContainer() {
    protected var dark by mutableStateOf(false)
        private set

    override fun createExternalModules() = super.createExternalModules().orEmpty() + ohosExternalModules()

    override fun willInit() {
        super.willInit()
        setContent {
            val palette = remember(dark) { if (dark) oinkDarkColors() else oinkLightColors() }
            CompositionLocalProvider(LocalOinkColors provides palette) {
                Column(Modifier.fillMaxSize().background(palette.bg).padding(
                    top = pagerData.safeAreaInsets.top.dp, bottom = pagerData.safeAreaInsets.bottom.dp
                )) { Screen() }
            }
        }
    }

    override fun pageDidAppear() {
        super.pageDidAppear()
        val sp = acquireModule<SharedPreferencesModule>(SharedPreferencesModule.MODULE_NAME)
        dark = sp.getString(zhiqiu.app.destiny.ui.theme.DestinyColorMode.PrefKey) == "Dark" ||
            sp.getString("dark_mode") == "1"
    }

    protected fun applyColorMode(mode: zhiqiu.app.destiny.ui.theme.DestinyColorMode) {
        dark = mode == zhiqiu.app.destiny.ui.theme.DestinyColorMode.Dark
        val sp = acquireModule<SharedPreferencesModule>(SharedPreferencesModule.MODULE_NAME)
        sp.setString(zhiqiu.app.destiny.ui.theme.DestinyColorMode.PrefKey,
            if (dark) "Dark" else "Light")
        sp.setString("dark_mode", if (dark) "1" else "0")
    }

    protected fun toggleTheme() {
        applyColorMode(if (dark) zhiqiu.app.destiny.ui.theme.DestinyColorMode.Light
        else zhiqiu.app.destiny.ui.theme.DestinyColorMode.Dark)
    }

    @Composable
    protected fun Header(title: String, back: Boolean = true, actions: @Composable RowScope.() -> Unit = {}) {
        DestinyTopBar(title, navigationIcon = if (back) {
            { Action("‹ 返回") { close() } }
        } else null, actions = actions)
    }

    protected fun close() = acquireModule<RouterModule>(RouterModule.MODULE_NAME).closePage()

    @Composable
    protected fun BoxScope.BottomDock(archive: Boolean, select: (Boolean) -> Unit) {
        val current = if (archive) "archive" else "features"
        DestinyCard(Modifier.align(Alignment.BottomCenter).padding(bottom = DockBottomMargin)
            .widthIn(max = 328.dp).fillMaxWidth(), DestinyPillCorner) {
            DockContent(
                items = listOf(DockTab("features", "功能"), DockTab("archive", "存档")),
                current = current,
                onSelect = { route -> select(route == "archive") },
                wideLayout = false,
            ) { route, tint ->
                Canvas(Modifier.size(15.dp)) {
                    val u = size.width / 16f
                    val outline = Stroke(1.4f * u)
                    if (route == "features") {
                        for (x in listOf(1f, 9f)) for (y in listOf(1f, 9f)) {
                            drawRect(tint, Offset(x*u, y*u), Size(5*u, 5*u), style = outline)
                        }
                    } else {
                        drawRect(tint, Offset(3*u,u), Size(10*u,14*u), style = outline)
                        for (y in listOf(6f, 10f)) drawLine(tint, Offset(5*u,y*u), Offset(11*u,y*u), 1.4f*u)
                    }
                }
            }
        }
    }

    @Composable
    protected abstract fun Screen()
}

@Composable
internal fun Action(label: String, onClick: () -> Unit) {
    Text(label, Modifier.clickable(onClick = onClick).padding(12.dp),
        color = DestinyTheme.accent, fontSize = 16.sp, fontWeight = FontWeight.Medium)
}
