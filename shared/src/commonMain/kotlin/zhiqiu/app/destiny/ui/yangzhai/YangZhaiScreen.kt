package zhiqiu.app.destiny.ui.yangzhai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import compose.icons.FeatherIcons
import compose.icons.feathericons.Download
import compose.icons.feathericons.FileText
import compose.icons.feathericons.Grid
import compose.icons.feathericons.Plus
import compose.icons.feathericons.Save
import kotlinx.coroutines.launch
import zhiqiu.app.destiny.oinkcompat.Icon
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.ui.IosBackButton
import zhiqiu.app.destiny.ui.books.ReaderStore
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import zhiqiu.yangzhai.BAGUA_GRID
import zhiqiu.yangzhai.HouseData
import zhiqiu.yangzhai.HouseDataLoader
import zhiqiu.yangzhai.MEMBERS
import zhiqiu.yangzhai.interpretationFor

private val Repeatable = setOf("厕", "厨", "厅")

/** 阳宅：只保留户型布局；功能沿用 HouseStudy，外观改为 Destiny 风格。 */
@Composable
fun YangZhaiScreen(
    readerStore: ReaderStore,
    onBack: () -> Unit,
) {
    val theme = DestinyTheme
    val repository = remember(readerStore) { YangZhaiRepository(readerStore) }

    Column(modifier = Modifier.fillMaxSize().background(theme.page)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IosBackButton(onClick = onBack)
            Spacer(Modifier.weight(1f))
            Text("阳宅", color = theme.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
        }
        YangZhaiContent(repository)
    }
}

@Composable
private fun YangZhaiContent(repository: YangZhaiRepository) {
    val scope = rememberCoroutineScope()
    var layout by remember { mutableStateOf<LayoutMap>(emptyMap()) }
    var archives by remember { mutableStateOf<Set<String>>(emptySet()) }
    var data by remember { mutableStateOf<HouseData?>(null) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var showSave by remember { mutableStateOf(false) }
    var showArchive by remember { mutableStateOf(false) }
    var showAnalysis by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        repository.loadDefault()?.let { layout = it }
        archives = repository.listArchives()
        data = runCatching { HouseDataLoader.load() }.getOrNull()
        loaded = true
    }
    LaunchedEffect(layout) {
        if (loaded) repository.saveDefault(layout)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
    ) {
        HeroCard()
        Spacer(Modifier.height(18.dp))
        SectionHeading("九宫格", "点宫位安排成员或房间")
        Spacer(Modifier.height(10.dp))
        BaguaGrid(layout) { selectedIndex = it }

        Spacer(Modifier.height(18.dp))
        CardBox(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PrimaryButton(
                    text = "查看解析",
                    modifier = Modifier.weight(1.2f),
                    icon = FeatherIcons.FileText,
                ) { showAnalysis = true }
                GhostButton(
                    text = "存档",
                    modifier = Modifier.weight(1f),
                    icon = FeatherIcons.Save,
                ) { showSave = true }
                GhostButton(
                    text = "读档",
                    modifier = Modifier.weight(1f),
                    icon = FeatherIcons.Download,
                ) {
                    scope.launch {
                        archives = repository.listArchives()
                        showArchive = true
                    }
                }
            }
        }
    }

    selectedIndex?.let { idx ->
        MemberPickerDialog(
            current = layout[idx] ?: emptyList(),
            onDismiss = { selectedIndex = null },
            onConfirm = { members ->
                layout = applySelection(layout, idx, members)
                selectedIndex = null
            },
        )
    }

    if (showSave) {
        SaveDialog(
            onDismiss = { showSave = false },
        ) { name ->
            scope.launch {
                repository.saveNamed(name, layout)
                archives = repository.listArchives()
                showSave = false
            }
        }
    }

    if (showArchive) {
        ArchiveDialog(
            archives = archives.toList(),
            onDismiss = { showArchive = false },
            onLoad = { name ->
                scope.launch {
                    repository.loadNamed(name)?.let { layout = it }
                    showArchive = false
                }
            },
            onDelete = { name ->
                scope.launch {
                    repository.deleteNamed(name)
                    archives = repository.listArchives()
                }
            },
        )
    }

    if (showAnalysis) {
        AnalysisDialog(layout, data, onDismiss = { showAnalysis = false })
    }
}

private fun applySelection(layout: LayoutMap, idx: Int, members: List<String>): LayoutMap {
    val unique = members.filter { it !in Repeatable }
    val cleaned = layout.mapValues { (i, list) ->
        if (i == idx) list else list.filter { it !in unique }
    }
    return if (members.isEmpty()) cleaned - idx else cleaned + (idx to members)
}

@Composable
private fun HeroCard() {
    val theme = DestinyTheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        theme.accent.copy(alpha = if (theme.isDark) 0.20f else 0.12f),
                        theme.card,
                    ),
                ),
            )
            .border(1.dp, theme.line, RoundedCornerShape(20.dp))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(theme.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = FeatherIcons.Grid,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = theme.accent,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("阳宅布局", color = theme.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("八宅风水 · 九宫格方位安排", color = theme.muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, hint: String) {
    val theme = DestinyTheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, color = theme.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        Text(hint, color = theme.muted, fontSize = 11.sp)
    }
}

@Composable
private fun BaguaGrid(layout: LayoutMap, onClick: (Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (row in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (col in 0 until 3) {
                    val idx = row * 3 + col
                    val (key, dir) = BAGUA_GRID[idx]
                    BaguaCell(
                        key = key,
                        dir = dir,
                        members = layout[idx] ?: emptyList(),
                        modifier = Modifier.weight(1f),
                    ) { onClick(idx) }
                }
            }
        }
    }
}

@Composable
private fun BaguaCell(
    key: String,
    dir: String,
    members: List<String>,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    CardBox(
        modifier = modifier.height(104.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = directionLabel(dir),
                    color = theme.muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = key,
                    color = theme.accent.copy(alpha = 0.75f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (members.isEmpty()) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(theme.accent.copy(alpha = 0.10f))
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = FeatherIcons.Plus,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = theme.accent.copy(alpha = 0.70f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    members.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { m -> Pill(memberLabel(m)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberPickerDialog(
    current: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (List<String>) -> Unit,
) {
    var selected by remember { mutableStateOf(current.toSet()) }
    YangZhaiDialog(
        onDismiss = onDismiss,
        title = "选择成员 / 房间",
        subtitle = "可多选",
        actions = {
            DialogButton("清空", primary = false) { selected = emptySet() }
            DialogButton("确定", primary = true) { onConfirm(selected.toList()) }
        },
    ) {
        MEMBERS.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { (display, short) ->
                    SelectChip(
                        text = memberLabel(display),
                        selected = selected.contains(short),
                        modifier = Modifier.weight(1f),
                    ) {
                        selected = if (selected.contains(short)) selected - short else selected + short
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun AnalysisDialog(
    layout: LayoutMap,
    data: HouseData?,
    onDismiss: () -> Unit,
) {
    val theme = DestinyTheme
    YangZhaiDialog(
        onDismiss = onDismiss,
        title = "方位解析",
        subtitle = "按当前布局逐宫查看",
        actions = {
            DialogButton("关闭", primary = true, onClick = onDismiss)
        },
    ) {
        if (layout.isEmpty()) {
            Text("尚未放置任何成员或房间。", color = theme.muted, fontSize = 12.sp)
        } else {
            BAGUA_GRID.forEachIndexed { idx, pair ->
                val key = pair.first
                val dir = pair.second
                val members = layout[idx] ?: return@forEachIndexed
                if (members.isEmpty()) return@forEachIndexed
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val names = members.map { m ->
                        memberLabel(MEMBERS.firstOrNull { it.second == m }?.first ?: m)
                    }
                    Text(
                        text = "${directionLabel(dir)} · ${names.joinToString("、")}",
                        color = theme.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    members.forEach { m ->
                        val text = data?.interpretationFor(m, key) ?: "暂无解读"
                        Text(text, color = theme.muted, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SaveDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    YangZhaiDialog(
        onDismiss = onDismiss,
        title = "保存方案",
        subtitle = "给当前布局起个名字",
        actions = {
            DialogButton("取消", primary = false, onClick = onDismiss)
            DialogButton(
                text = "保存",
                primary = true,
                enabled = name.isNotBlank(),
            ) { onSave(name.trim()) }
        },
    ) {
        InputField(
            value = name,
            onValueChange = { name = it },
            placeholder = "输入方案名称",
        )
    }
}

@Composable
private fun ArchiveDialog(
    archives: List<String>,
    onDismiss: () -> Unit,
    onLoad: (String) -> Unit,
    onDelete: (String) -> Unit,
) {
    val theme = DestinyTheme
    YangZhaiDialog(
        onDismiss = onDismiss,
        title = "读取方案",
        subtitle = "选择已保存的布局",
        actions = {
            DialogButton("关闭", primary = true, onClick = onDismiss)
        },
    ) {
        if (archives.isEmpty()) {
            Text("暂无存档。", color = theme.muted, fontSize = 12.sp)
        } else {
            archives.forEach { name ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(name, color = theme.ink, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        SmallAction("读取", theme.accent) { onLoad(name) }
                        SmallAction("删除", theme.danger) { onDelete(name) }
                    }
                }
            }
        }
    }
}

@Composable
private fun YangZhaiDialog(
    onDismiss: () -> Unit,
    title: String,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = DestinyTheme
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
            CardBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    .clickable(enabled = false, onClick = {}),
                shape = RoundedCornerShape(22.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(width = 3.dp, height = 18.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(theme.accent),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(title, color = theme.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            if (subtitle != null) {
                                Text(subtitle, color = theme.muted, fontSize = 12.sp)
                            }
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        content = content,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        content = actions,
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) theme.accent.copy(alpha = 0.16f) else theme.panel)
            .border(1.dp, if (selected) theme.accent.copy(alpha = 0.55f) else theme.line, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) theme.accent else theme.ink,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
        )
    }
}

@Composable
private fun Pill(text: String) {
    val theme = DestinyTheme
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(theme.accent.copy(alpha = 0.14f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(text, color = theme.accent, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (enabled) theme.accent else theme.panel)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = if (enabled) Color.White else theme.muted,
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = if (enabled) Color.White else theme.muted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun GhostButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, theme.line, shape)
            .background(theme.panel)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = theme.muted,
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(text, color = theme.ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun RowScope.DialogButton(
    text: String,
    primary: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(shape)
            .background(if (primary) theme.accent else theme.panel)
            .border(1.dp, if (primary) theme.accent else theme.line, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (primary) Color.White else theme.ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SmallAction(text: String, color: Color, onClick: () -> Unit) {
    Text(
        text = text,
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
    )
}

@Composable
private fun CardBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val theme = DestinyTheme
    Box(
        modifier
            .clip(shape)
            .background(theme.card)
            .border(1.dp, theme.line, shape),
        content = content,
    )
}

@Composable
private fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val theme = DestinyTheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(theme.panel)
            .border(1.dp, theme.line, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        if (value.isEmpty()) {
            Text(placeholder, color = theme.muted, fontSize = 13.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(color = theme.ink, fontSize = 13.sp),
            cursorBrush = SolidColor(theme.accent),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun directionLabel(key: String): String = key

private fun memberLabel(name: String): String = name
