package zhiqiu.app.destiny.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalUriHandler
import kotlinx.coroutines.launch
import zhiqiu.app.destiny.update.UpdateResult
import zhiqiu.app.destiny.update.UpdateService
import zhiqiu.app.destiny.update.CURRENT_APP_VERSION
import zhiqiu.app.destiny.i18n.AppStrings
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.ui.IosBackButton
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.components.DestinyCardCorner
import zhiqiu.app.destiny.ui.components.DestinyControlCorner
import zhiqiu.app.destiny.ui.components.DestinyDialogButton
import zhiqiu.app.destiny.ui.components.DestinyTopBar
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import zhiqiu.app.destiny.ui.theme.DestinyThemeSkin
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

private val SettingsCardShadow = Color(0x1A6B5E4B)

private fun Modifier.settingsShadow() = shadow(
    elevation = 8.dp,
    shape = DestinyCardCorner,
    ambientColor = SettingsCardShadow,
    spotColor = SettingsCardShadow,
)

/** 设置页暂时只保留外观模式；语言设置不展示。 */
@Composable
fun SettingsScreen(
    colorMode: DestinyColorMode,
    onColorModeChange: (DestinyColorMode) -> Unit,
    themeSkin: DestinyThemeSkin = DestinyThemeSkin.Oink,
    onThemeSkinChange: (DestinyThemeSkin) -> Unit = {},
    onBack: () -> Unit,
    bottomInset: Dp = 0.dp,
    initialUpdateResult: UpdateResult? = null,
) {
    val theme = DestinyTheme
    var showModeDialog by remember { mutableStateOf(false) }
    var showSkinDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var updateResult by remember(initialUpdateResult) { mutableStateOf(initialUpdateResult) }
    var checkingUpdate by remember { mutableStateOf(false) }
    val updateService = remember { UpdateService() }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    fun checkUpdate() {
        if (checkingUpdate) return
        if (updateResult is UpdateResult.Available) {
            showUpdateDialog = true
            return
        }
        checkingUpdate = true
        updateResult = null
        scope.launch {
            val result = updateService.check()
            updateResult = result
            checkingUpdate = false
            if (result is UpdateResult.Available) showUpdateDialog = true
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(theme.page)) {
        DestinyTopBar(
            title = AppStrings.settings,
            navigationIcon = { IosBackButton(onClick = onBack) },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + bottomInset),
        ) {
            DestinyCard(modifier = Modifier.fillMaxWidth().settingsShadow()) {
                ModeRow(
                    current = colorMode,
                    onClick = { showModeDialog = true },
                )
            }
            Spacer(Modifier.height(16.dp))
            DestinyCard(modifier = Modifier.fillMaxWidth().settingsShadow()) {
                SkinRow(
                    current = themeSkin,
                    onClick = { showSkinDialog = true },
                )
            }
            Spacer(Modifier.height(16.dp))
            DestinyCard(modifier = Modifier.fillMaxWidth().settingsShadow()) {
                UpdateRow(
                    checking = checkingUpdate,
                    result = updateResult,
                    onClick = ::checkUpdate,
                )
            }
        }
    }

    if (showModeDialog) {
        ModePickerDialog(
            current = colorMode,
            onSelect = { mode ->
                showModeDialog = false
                onColorModeChange(mode)
            },
            onDismiss = { showModeDialog = false },
        )
    }
    if (showSkinDialog) {
        SkinPickerDialog(
            current = themeSkin,
            colorMode = colorMode,
            onSelect = { skin ->
                showSkinDialog = false
                onThemeSkinChange(skin)
            },
            onDismiss = { showSkinDialog = false },
        )
    }
    if (showUpdateDialog) {
        UpdateDialog(
            result = updateResult,
            checking = checkingUpdate,
            onClose = { showUpdateDialog = false },
            onDownload = { url -> uriHandler.openUri(url) },
            onRetry = ::checkUpdate,
        )
    }
}

@Composable
private fun UpdateRow(
    checking: Boolean,
    result: UpdateResult?,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("检查更新", color = theme.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                when {
                    checking -> "正在检查最新版本"
                    result is UpdateResult.Available -> "发现新版本 v${result.version}"
                    result is UpdateResult.Current -> "当前已是最新版本 v${result.version}"
                    result is UpdateResult.Failed -> "检查失败，点击重试"
                    else -> "当前版本 v$CURRENT_APP_VERSION"
                },
                color = theme.muted,
                fontSize = 12.sp,
            )
        }
        Text("›", color = theme.muted, fontSize = 18.sp)
    }
}

@Composable
private fun UpdateDialog(
    result: UpdateResult?,
    checking: Boolean,
    onClose: () -> Unit,
    onDownload: (String) -> Unit,
    onRetry: () -> Unit,
) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().background(Color(0x99000000)).clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            DestinyCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).settingsShadow().clickable(enabled = false, onClick = {}),
                shape = DestinyCardCorner,
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("检查更新", color = DestinyTheme.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    when {
                        checking -> Text("正在检查最新版本…", color = DestinyTheme.muted, fontSize = 14.sp)
                        result is UpdateResult.Current -> Text("当前已是最新版本 v${result.version}。", color = DestinyTheme.ink, fontSize = 14.sp)
                        result is UpdateResult.Available -> {
                            Text("发现新版本 v${result.version}", color = DestinyTheme.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            if (result.notes.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(result.notes.take(500), color = DestinyTheme.muted, fontSize = 13.sp, lineHeight = 19.sp)
                            }
                            Spacer(Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                DestinyDialogButton(text = "下载更新", primary = true, onClick = { onDownload(result.downloadUrl) })
                                DestinyDialogButton(text = AppStrings.close, primary = false, onClick = onClose)
                            }
                        }
                        result is UpdateResult.Failed -> Text(result.message, color = DestinyTheme.muted, fontSize = 14.sp)
                        else -> Text("点击检查最新版本。", color = DestinyTheme.muted, fontSize = 14.sp)
                    }
                    if (result !is UpdateResult.Available) {
                        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (result is UpdateResult.Failed) {
                                DestinyDialogButton(text = "重试", primary = false, onClick = onRetry)
                            }
                            DestinyDialogButton(text = AppStrings.close, primary = true, onClick = onClose)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeRow(
    current: DestinyColorMode,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = AppStrings.appearance,
                color = theme.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = AppStrings.appearanceHint,
                color = theme.muted,
                fontSize = 12.sp,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = modeLabel(current),
            color = theme.accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.width(6.dp))
        Text("›", color = theme.muted, fontSize = 18.sp)
    }
}

@Composable
private fun ModePickerDialog(
    current: DestinyColorMode,
    onSelect: (DestinyColorMode) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99000000))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            DestinyCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
                    .settingsShadow()
                    .clickable(enabled = false, onClick = {}),
                shape = DestinyCardCorner,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                ) {
                    Text(
                        text = AppStrings.appearance,
                        color = DestinyTheme.ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(16.dp))
                    DestinyColorMode.entries.forEach { mode ->
                        ModeOption(
                            title = modeLabel(mode),
                            selected = mode == current,
                        ) { onSelect(mode) }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    val shape = DestinyControlCorner
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) theme.accent.copy(alpha = 0.14f) else theme.panel)
            .border(1.dp, if (selected) theme.accent else theme.line, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .border(2.dp, if (selected) theme.accent else theme.line, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(theme.accent),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            color = if (selected) theme.accent else theme.ink,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun modeLabel(mode: DestinyColorMode): String =
    if (mode == DestinyColorMode.Dark) AppStrings.nightMode else AppStrings.dayMode

@Composable
private fun SkinRow(
    current: DestinyThemeSkin,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "主题风格",
                color = theme.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "切换 Oink / Miuix 组件主题",
                color = theme.muted,
                fontSize = 12.sp,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = skinLabel(current),
            color = theme.accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.width(6.dp))
        Text("›", color = theme.muted, fontSize = 18.sp)
    }
}

@Composable
private fun SkinPickerDialog(
    current: DestinyThemeSkin,
    colorMode: DestinyColorMode,
    onSelect: (DestinyThemeSkin) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99000000))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            DestinyCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
                    .settingsShadow()
                    .clickable(enabled = false, onClick = {}),
                shape = DestinyCardCorner,
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Text(
                        text = "主题风格",
                        color = DestinyTheme.ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(16.dp))
                    DestinyThemeSkin.entries.forEach { skin ->
                        ModeOption(
                            title = skinLabel(skin),
                            selected = skin == current,
                        ) { onSelect(skin) }
                        Spacer(Modifier.height(8.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    MiuixNativePreview(colorMode = colorMode)
                }
            }
        }
    }
}

/** 用 miuix 原生组件渲染的实时预览，便于检验 miuix 主题接入效果。 */
@Composable
private fun MiuixNativePreview(colorMode: DestinyColorMode) {
    val colors = if (colorMode == DestinyColorMode.Dark) darkColorScheme() else lightColorScheme()
    var checked by remember { mutableStateOf(true) }
    MiuixTheme(colors = colors) {
        MiuixCard(modifier = Modifier.fillMaxWidth()) {
            MiuixText(text = "Miuix 原生组件预览", fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiuixText(text = "Miuix Switch", modifier = Modifier.weight(1f), fontSize = 13.sp)
                MiuixSwitch(checked = checked, onCheckedChange = { checked = it })
            }
            Spacer(Modifier.height(10.dp))
            MiuixButton(onClick = { checked = !checked }) {
                MiuixText(text = if (checked) "Miuix Button" else "已切换", fontSize = 13.sp)
            }
        }
    }
}

private fun skinLabel(skin: DestinyThemeSkin): String =
    when (skin) {
        DestinyThemeSkin.Oink -> "Oink"
        DestinyThemeSkin.Miuix -> "Miuix"
    }
