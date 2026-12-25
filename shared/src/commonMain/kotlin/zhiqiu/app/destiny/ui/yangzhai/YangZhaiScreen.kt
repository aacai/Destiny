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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import compose.icons.FeatherIcons
import compose.icons.feathericons.Download
import compose.icons.feathericons.FileText
import compose.icons.feathericons.Plus
import compose.icons.feathericons.Save
import kotlinx.coroutines.launch
import zhiqiu.app.destiny.i18n.AppStrings
import zhiqiu.app.destiny.oinkcompat.Icon
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.ui.IosBackButton
import zhiqiu.app.destiny.ui.books.ReaderStore
import zhiqiu.app.destiny.ui.components.DestinyControlCorner
import zhiqiu.app.destiny.ui.components.DestinyInputField
import zhiqiu.app.destiny.ui.components.DestinyPrimaryButton
import zhiqiu.app.destiny.ui.components.DestinyTopBar
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import zhiqiu.yangzhai.BAGUA_GRID
import zhiqiu.yangzhai.HouseData
import zhiqiu.yangzhai.HouseDataLoader
import zhiqiu.yangzhai.MEMBERS
import zhiqiu.yangzhai.interpretationFor

private val Repeatable = setOf("厕", "厨", "厅")
private val CardShadow = Color(0x1A6B5E4B)
private val YangZhaiCardShape = RoundedCornerShape(18.dp)

/** 阳宅：只保留户型布局；功能沿用 HouseStudy，外观改为 Destiny 风格。 */
@Composable
fun YangZhaiScreen(
    readerStore: ReaderStore,
    onBack: () -> Unit,
) {
    val theme = DestinyTheme
    val repository = remember(readerStore) { YangZhaiRepository(readerStore) }

    Column(modifier = Modifier.fillMaxSize().background(theme.page)) {
        DestinyTopBar(
            title = AppStrings.yangzhai,
            navigationIcon = { IosBackButton(onClick = onBack) },
        )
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
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        BaguaGrid(layout) { selectedIndex = it }

        Spacer(Modifier.height(24.dp))
        Text(
            AppStrings.baguaGridHint,
            color = DestinyTheme.muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(24.dp))
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PrimaryButton(
                text = AppStrings.viewAnalysis,
                modifier = Modifier.fillMaxWidth(),
                icon = FeatherIcons.FileText,
            ) { showAnalysis = true }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SmallAction(AppStrings.saveAs, DestinyTheme.muted, FeatherIcons.Save) { showSave = true }
                Spacer(Modifier.width(24.dp))
                SmallAction(AppStrings.loadHome, DestinyTheme.muted, FeatherIcons.Download) {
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
    val center = key == "中"
    CardBox(
        modifier = modifier.height(116.dp).clickable(onClick = onClick),
        containerColor = if (center) theme.accent.copy(alpha = 0.07f) else theme.card,
        borderColor = if (center) theme.accent.copy(alpha = 0.28f) else theme.line,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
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
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = key,
                    color = if (center) theme.accent else theme.ink,
                    fontSize = 20.sp,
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
        title = AppStrings.selectMember,
        subtitle = AppStrings.multiSelect,
        actions = {
            DialogButton(AppStrings.clear, primary = false) { selected = emptySet() }
            DialogButton(AppStrings.confirm, primary = true) { onConfirm(selected.toList()) }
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
        title = AppStrings.analysis,
        subtitle = AppStrings.analysisHint,
        actions = {
            DialogButton(AppStrings.close, primary = true, onClick = onDismiss)
        },
    ) {
        if (layout.isEmpty()) {
            Text(AppStrings.emptyLayout, color = theme.muted, fontSize = 12.sp)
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
                        val text = data?.interpretationFor(m, key) ?: AppStrings.noInterpretation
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
        title = AppStrings.saveAs,
        subtitle = AppStrings.whoseHome,
        actions = {
            DialogButton(AppStrings.cancel, primary = false, onClick = onDismiss)
            DialogButton(
                text = AppStrings.save,
                primary = true,
                enabled = name.isNotBlank(),
            ) { onSave(name.trim()) }
        },
    ) {
        InputField(
            value = name,
            onValueChange = { name = it },
            placeholder = AppStrings.homePlaceholder,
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
        title = AppStrings.openHome,
        subtitle = AppStrings.savedHomes,
        actions = {
            DialogButton(AppStrings.close, primary = true, onClick = onDismiss)
        },
    ) {
        if (archives.isEmpty()) {
            Text(AppStrings.noSavedHome, color = theme.muted, fontSize = 12.sp)
        } else {
            archives.forEach { name ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(name, color = theme.ink, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        SmallAction(AppStrings.open, theme.accent) { onLoad(name) }
                        SmallAction(AppStrings.delete, theme.danger) { onDelete(name) }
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
                shape = YangZhaiCardShape,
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
                            Text(title, color = theme.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        content = content,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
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
    val shape = DestinyControlCorner
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) theme.accent else theme.panel)
            .border(1.dp, if (selected) theme.accent else theme.line, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else theme.ink,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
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
) = DestinyPrimaryButton(
    text = text,
    modifier = modifier,
    enabled = enabled,
    icon = icon,
    onClick = onClick,
)

@Composable
private fun RowScope.DialogButton(
    text: String,
    primary: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    val shape = RoundedCornerShape(14.dp)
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
private fun SmallAction(
    text: String,
    color: Color,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = color, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun CardBox(
    modifier: Modifier = Modifier,
    shape: Shape = YangZhaiCardShape,
    containerColor: Color? = null,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val theme = DestinyTheme
    Box(
        modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = CardShadow,
                spotColor = CardShadow,
            )
            .clip(shape)
            .background(containerColor ?: theme.card)
            .border(1.dp, borderColor ?: theme.line, shape),
        content = content,
    )
}

@Composable
private fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) = DestinyInputField(
    value = value,
    onValueChange = onValueChange,
    placeholder = placeholder,
    modifier = modifier,
)

private fun directionLabel(key: String): String = key

private fun memberLabel(name: String): String = name
