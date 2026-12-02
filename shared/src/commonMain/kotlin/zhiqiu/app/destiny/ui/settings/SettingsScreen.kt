package zhiqiu.app.destiny.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import zhiqiu.app.destiny.i18n.AppStrings
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.ui.IosBackButton
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.components.DestinyTopBar
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyTheme

/** 设置页暂时只保留外观模式；语言设置不展示。 */
@Composable
fun SettingsScreen(
    colorMode: DestinyColorMode,
    onColorModeChange: (DestinyColorMode) -> Unit,
    onBack: () -> Unit,
) {
    val theme = DestinyTheme
    var showModeDialog by remember { mutableStateOf(false) }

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
                .padding(16.dp),
        ) {
            DestinyCard(modifier = Modifier.fillMaxWidth()) {
                ModeRow(
                    current = colorMode,
                    onClick = { showModeDialog = true },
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
                    .clickable(enabled = false, onClick = {}),
                shape = RoundedCornerShape(22.dp),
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
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) theme.accent.copy(alpha = 0.14f) else theme.panel)
            .border(1.dp, if (selected) theme.accent else theme.line, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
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
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun modeLabel(mode: DestinyColorMode): String =
    if (mode == DestinyColorMode.Dark) AppStrings.nightMode else AppStrings.dayMode
