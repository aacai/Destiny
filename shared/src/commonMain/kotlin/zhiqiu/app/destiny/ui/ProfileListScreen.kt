package zhiqiu.app.destiny.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import zhiqiu.app.destiny.oinkcompat.AlertDialog
import zhiqiu.app.destiny.oinkcompat.Button
import zhiqiu.app.destiny.oinkcompat.OutlinedButton
import zhiqiu.app.destiny.oinkcompat.DropdownMenu
import zhiqiu.app.destiny.oinkcompat.DropdownMenuItem
import zhiqiu.app.destiny.oinkcompat.ExperimentalMaterial3Api
import zhiqiu.app.destiny.oinkcompat.Icon
import zhiqiu.app.destiny.oinkcompat.IconButton
import zhiqiu.app.destiny.oinkcompat.PlainTooltip
import zhiqiu.app.destiny.oinkcompat.TooltipAnchorPosition
import zhiqiu.app.destiny.oinkcompat.TooltipBox
import zhiqiu.app.destiny.oinkcompat.TooltipDefaults
import zhiqiu.app.destiny.oinkcompat.rememberTooltipState
import androidx.compose.ui.text.input.VisualTransformation
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.oinkcompat.TextButton
import zhiqiu.app.destiny.oinkcompat.CircularProgressIndicator
import zhiqiu.app.destiny.i18n.AppStrings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.icons.FeatherIcons
import compose.icons.feathericons.BookOpen
import compose.icons.feathericons.Aperture
import compose.icons.feathericons.Grid
import compose.icons.feathericons.Compass
import compose.icons.feathericons.Download
import compose.icons.feathericons.Hexagon
import compose.icons.feathericons.Link
import compose.icons.feathericons.Plus
import compose.icons.feathericons.Search
import compose.icons.feathericons.Share2
import compose.icons.feathericons.Settings
import compose.icons.feathericons.Star
import compose.icons.feathericons.Trash2
import compose.icons.feathericons.Upload
import compose.icons.feathericons.Moon
import compose.icons.feathericons.MoreVertical
import compose.icons.feathericons.Sun
import compose.icons.feathericons.X
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import coil3.compose.AsyncImage
import io.github.vinceglb.filekit.*
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import zhiqiu.app.destiny.db.ReaderPrefEntity
import zhiqiu.app.destiny.profile.CaseType
import zhiqiu.app.destiny.profile.SanCai
import zhiqiu.app.destiny.profile.Profile
import zhiqiu.app.destiny.sharing.BackupSharing
import zhiqiu.app.destiny.sharing.generateQrCodePng
import zhiqiu.app.destiny.time.timeIndexLabel
import zhiqiu.app.destiny.oinkcompat.Checkbox
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.ImeAction
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.components.DestinyChip
import zhiqiu.app.destiny.ui.components.DestinyInputField
import zhiqiu.app.destiny.ui.components.DestinyTopBar

private enum class SortKey(val labelKey: String) {
    CREATED("sort_created"), NAME("sort_name"), BIRTH("sort_birth"),
}

/** 从「公历」串里解析 y/m/d 用于生日排序；解析不了返回 Int.MIN_VALUE 排到最后 */
private fun birthSortValue(profile: Profile): Int {
    val text = profile.solarDateDisplay.ifBlank { profile.birthday }
    val m = Regex("(\\d{4})[-/.年](\\d{1,2})[-/.月](\\d{1,2})").find(text) ?: return Int.MIN_VALUE
    val (y, mo, d) = m.destructured
    return (y.toIntOrNull() ?: 0) * 10000 + (mo.toIntOrNull() ?: 0) * 100 + (d.toIntOrNull() ?: 0)
}

/** 带悬浮提示的图标按钮：桌面端鼠标悬浮即显示文字 tooltip，触屏端长按显示 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TipIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = DestinyTheme.accent,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
        tooltip = { PlainTooltip { Text(contentDescription) } },
        state = rememberTooltipState(),
        modifier = modifier,
    ) {
        IconButton(onClick = onClick) {
            Icon(imageVector = icon, contentDescription = contentDescription, tint = tint)
        }
    }
}

@Composable
fun ProfileListScreen(
    profiles: List<Profile>,
    onAdd: () -> Unit,
    onOpen: (Profile) -> Unit,
    onDelete: (Profile) -> Unit,
    onExportBackup: suspend (password: String?) -> ByteArray,
    onImportBackup: suspend (bytes: ByteArray, password: String?) -> Unit,
    sharing: BackupSharing,
    onOpenBooks: () -> Unit = {},
    onOpenLiuyao: () -> Unit = {},
    onOpenXiaoLiuRen: () -> Unit = {},
    onOpenMeiHua: () -> Unit = {},
    onOpenQimen: () -> Unit = {},
    onOpenYangZhai: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    colorMode: DestinyColorMode = DestinyColorMode.Light,
    onToggleColorMode: (Offset) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val Muted = DestinyTheme.muted
    var query by rememberSaveable { mutableStateOf("") }
    var groupFilter by rememberSaveable { mutableStateOf(SanCai.REN) }
    var typeFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var sortKey by rememberSaveable { mutableStateOf(SortKey.CREATED) }
    var ascending by rememberSaveable { mutableStateOf(false) }
    var showFilter by remember { mutableStateOf(false) }
    var showExport by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var themeButtonCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var exportMsg by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<Profile?>(null) }
    var showImport by remember { mutableStateOf(false) }
    var importMsg by remember { mutableStateOf("") }
    var showShare by remember { mutableStateOf(false) }
    var showLinkImport by remember { mutableStateOf(false) }
    var linkImportMsg by remember { mutableStateOf("") }
    var shareMsg by remember { mutableStateOf("") }
    var isSharing by remember { mutableStateOf(false) }
    var isLinkImporting by remember { mutableStateOf(false) }
    val shareQr = remember { mutableStateOf<ByteArray?>(null) }
    val importPassword = remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    val bytesSaver = rememberBytesFileSaver(
        onSaved = { name -> exportMsg = "已导出到 $name" },
        onFailed = { exportMsg = "导出失败" },
    )
    val pickerLauncher = rememberFilePickerLauncher(
        dialogSettings = FileKitDialogSettings.createDefault(),
        type = FileKitType.File(extensions = listOf("zip")),
        onResult = { file: PlatformFile? ->
            if (file != null) {
                scope.launch(Dispatchers.Default) {
                    val bytes = runCatching { file.readBytes() }.getOrNull()
                    importMsg = if (bytes == null) {
                        "读取文件失败"
                    } else {
                        runCatching {
                            onImportBackup(bytes, importPassword.value.ifBlank { null })
                            "导入成功"
                        }.getOrElse { "导入失败：${it.message}" }
                    }
                }
            }
        },
    )

    val q = query.trim()
    val groupTotal = profiles.count { SanCai.of(it.caseType) == groupFilter }
    val filtered = profiles.filter { p ->
        val groupOk = SanCai.of(p.caseType) == groupFilter
        val typeOk = typeFilter == null || p.caseType == typeFilter
        val queryOk = q.isBlank() ||
            p.name.contains(q, ignoreCase = true) ||
            p.birthday.contains(q, ignoreCase = true) ||
            p.solarDateDisplay.contains(q, ignoreCase = true) ||
            p.baziSummary.contains(q, ignoreCase = true) ||
            p.note.contains(q, ignoreCase = true) ||
            p.groupName.contains(q, ignoreCase = true) ||
            AppStrings.caseTypeLabel(p.caseType).contains(q, ignoreCase = true) ||
            p.payload.contains(q, ignoreCase = true)
        groupOk && typeOk && queryOk
    }
    val sorted = when (sortKey) {
        SortKey.NAME ->
            if (ascending) filtered.sortedBy { it.name } else filtered.sortedByDescending { it.name }
        SortKey.BIRTH ->
            if (ascending) filtered.sortedBy { birthSortValue(it) } else filtered.sortedByDescending { birthSortValue(it) }
        SortKey.CREATED ->
            if (ascending) filtered.sortedBy { it.createdAt } else filtered.sortedByDescending { it.createdAt }
    }
    val filterActive = typeFilter != null || sortKey != SortKey.CREATED || !ascending

    Box(modifier = Modifier.fillMaxSize().background(DestinyTheme.page)) {
        Column(modifier = Modifier.fillMaxSize()) {
        DestinyTopBar(
            title = "${sanCaiLabel(groupFilter)} · ${AppStrings.archive}",
            subtitle = when {
                q.isNotBlank() -> "${AppStrings.match} ${sorted.size} / $groupTotal"
                filterActive -> "${sorted.size} / $groupTotal"
                else -> AppStrings.totalArchives(groupTotal)
            },
            actions = {
                Box(modifier = Modifier.onGloballyPositioned { themeButtonCoords = it }) {
                    TipIconButton(
                        icon = if (colorMode == DestinyColorMode.Dark) FeatherIcons.Sun else FeatherIcons.Moon,
                        contentDescription = if (colorMode == DestinyColorMode.Dark) AppStrings.dayMode else AppStrings.nightMode,
                        onClick = {
                            val coords = themeButtonCoords
                            val origin = if (coords != null) {
                                val p = coords.positionInRoot()
                                Offset(
                                    x = p.x + coords.size.width / 2f,
                                    y = p.y + coords.size.height / 2f,
                                )
                            } else Offset.Zero
                            onToggleColorMode(origin)
                        },
                    )
                }
                TipIconButton(
                    icon = FeatherIcons.MoreVertical,
                    contentDescription = AppStrings.dataBackup,
                    onClick = { showMenu = !showMenu },
                )
            },
        )
        Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
            SearchBar(
                query = query,
                onQueryChange = { query = it },
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GroupTabRow(
                    current = groupFilter,
                    counts = remember(profiles) {
                        profiles.groupingBy { SanCai.of(it.caseType) }.eachCount()
                    },
                    onSelect = { group ->
                        if (group != groupFilter) {
                            groupFilter = group
                            typeFilter = null
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilterToggle(
                    active = filterActive,
                    onClick = { showFilter = !showFilter },
                )
            }
            QuickTools(
                group = groupFilter,
                onAdd = onAdd,
                onOpenLiuyao = onOpenLiuyao,
                onOpenXiaoLiuRen = onOpenXiaoLiuRen,
                onOpenMeiHua = onOpenMeiHua,
                onOpenQimen = onOpenQimen,
                onOpenYangZhai = onOpenYangZhai,
            )
            if (showFilter) {
                DestinyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(AppStrings.type, color = DestinyTheme.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        TypeFilterRow(
                            current = typeFilter,
                            types = SanCai.typesOf(groupFilter),
                            counts = remember(profiles) { profiles.groupingBy { it.caseType }.eachCount() },
                            onSelect = { typeFilter = it },
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(AppStrings.sort, color = DestinyTheme.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            SortButton(
                                current = sortKey,
                                ascending = ascending,
                                onSelect = { key ->
                                    if (sortKey == key) {
                                        ascending = !ascending
                                    } else {
                                        sortKey = key
                                        ascending = key != SortKey.BIRTH
                                    }
                                },
                            )
                        }
                        if (filterActive) {
                            TextButton(
                                onClick = {
                                    typeFilter = null
                                    sortKey = SortKey.CREATED
                                    ascending = false
                                },
                            ) { Text(AppStrings.resetFilter, color = DestinyTheme.accent, fontSize = 12.sp) }
                        }
                    }
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (sorted.isEmpty()) {
                    item {
                        EmptyState(
                            searching = q.isNotBlank(),
                            group = groupFilter,
                            onAdd = onAdd,
                        )
                    }
                }
                items(sorted, key = { it.id }) { profile ->
                    ProfileRow(
                        profile = profile,
                        onClick = { onOpen(profile) },
                        onDelete = { pendingDelete = profile },
                    )
                }
            }
        }
        }
        if (showMenu) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = { showMenu = false }),
                contentAlignment = Alignment.TopEnd,
            ) {
                Column(
                    modifier = Modifier
                        .padding(top = 56.dp, end = 8.dp)
                        .width(210.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DestinyTheme.card)
                        .border(1.dp, DestinyTheme.line, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                ) {
                    MenuAction(FeatherIcons.Upload, AppStrings.exportBackup) {
                        showMenu = false
                        exportMsg = ""
                        showExport = true
                    }
                    MenuAction(FeatherIcons.Download, AppStrings.importBackup) {
                        showMenu = false
                        importMsg = ""
                        showImport = true
                    }
                    MenuAction(FeatherIcons.Share2, AppStrings.shareLink) {
                        showMenu = false
                        shareMsg = ""
                        shareQr.value = null
                        showShare = true
                    }
                    MenuAction(FeatherIcons.Link, AppStrings.importLink) {
                        showMenu = false
                        linkImportMsg = ""
                        showLinkImport = true
                    }
                    MenuAction(FeatherIcons.BookOpen, AppStrings.bookshelf) {
                        showMenu = false
                        onOpenBooks()
                    }
                    MenuAction(FeatherIcons.Settings, AppStrings.settings) {
                        showMenu = false
                        onOpenSettings()
                    }
                    MenuAction(FeatherIcons.Aperture, AppStrings.about) {
                        showMenu = false
                        onOpenAbout()
                    }
                }
            }
        }
    }

    pendingDelete?.let { profile ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(AppStrings.confirmDelete, color = DestinyTheme.ink, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    AppStrings.deleteAsk(profile.name.ifBlank { AppStrings.unnamed }),
                    color = DestinyTheme.muted,
                    fontSize = 14.sp,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDelete = null
                        onDelete(profile)
                    },
                ) { Text(AppStrings.delete, color = DestinyTheme.danger) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(AppStrings.cancel, color = DestinyTheme.muted)
                }
            },
        )
    }

    if (showExport) {
        ExportDialog(
            profilesCount = profiles.size,
            message = exportMsg,
            onExport = { password ->
                scope.launch(Dispatchers.Default) {
                    val payload = runCatching { onExportBackup(password.ifBlank { null }) }.getOrNull()
                    if (payload != null) {
                        bytesSaver.save(payload, "destiny-backup.zip")
                    } else {
                        exportMsg = "导出失败"
                    }
                }
            },
            onClose = {
                showExport = false
                exportMsg = ""
            },
        )
    }
    if (showImport) {
        ImportDialog(
            message = importMsg,
            onPickFile = { pw ->
                importPassword.value = pw
                pickerLauncher.launch()
            },
            onClose = {
                showImport = false
                importMsg = ""
            },
        )
    }
    if (showShare) {
        ShareDialog(
            message = shareMsg,
            qrBytes = shareQr.value,
            loading = isSharing,
            onShare = { password ->
                isSharing = true
                scope.launch(Dispatchers.Default) {
                    val result = runCatching {
                        val zip = onExportBackup(password.ifBlank { null })
                        sharing.share(zip)
                    }
                    result.onSuccess { link ->
                        shareQr.value = runCatching { generateQrCodePng(link, cellSize = 8) }.getOrNull()
                        runCatching { clipboard.setText(AnnotatedString(link)) }
                        shareMsg = link
                    }.onFailure { shareMsg = "分享失败：${it.message}" }
                    isSharing = false
                }
            },
            onCopy = { clipboard.setText(AnnotatedString(shareMsg)) },
            onClose = {
                showShare = false
                shareMsg = ""
                shareQr.value = null
            },
        )
    }
    if (showLinkImport) {
        LinkImportDialog(
            message = linkImportMsg,
            loading = isLinkImporting,
            onImport = { link, password ->
                isLinkImporting = true
                scope.launch(Dispatchers.Default) {
                    linkImportMsg = runCatching {
                        val bytes = sharing.fetch(link)
                        onImportBackup(bytes, password.ifBlank { null })
                        "导入成功"
                    }.getOrElse { "导入失败：${it.message}" }
                    isLinkImporting = false
                }
            },
            onClose = {
                showLinkImport = false
                linkImportMsg = ""
            },
        )
    }
}

@Composable
private fun ExportDialog(
    profilesCount: Int,
    message: String,
    onExport: (password: String) -> Unit,
    onClose: () -> Unit,
) {
    var encrypt by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(onClick = onClose) { Text(AppStrings.close, color = DestinyTheme.accent) }
        },
        title = { Text("导出数据", color = DestinyTheme.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "共 $profilesCount 个档案及批注图片。点击「导出为文件」生成 destiny-backup.zip（含全部图片）。",
                    fontSize = 12.sp,
                    color = DestinyTheme.muted,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = encrypt, onCheckedChange = { encrypt = it })
                    Text("加密导出（用密码保护）", fontSize = 12.sp, color = DestinyTheme.ink)
                }
                if (encrypt) {
                    Spacer(Modifier.height(4.dp))
                    BasicInputField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = AppStrings.password,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                    if (password.isBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("请输入密码后再导出", fontSize = 12.sp, color = DestinyTheme.muted)
                    }
                }
                Spacer(Modifier.height(10.dp))
                TextButton(
                    onClick = { onExport(password) },
                    enabled = !encrypt || password.isNotBlank(),
                ) {
                    Text("导出为文件", color = DestinyTheme.accent)
                }
                if (message.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(message, fontSize = 12.sp, color = DestinyTheme.accent)
                }
            }
        },
    )
}

@Composable
private fun ImportDialog(
    message: String,
    onPickFile: (String) -> Unit,
    onClose: () -> Unit,
) {
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(onClick = onClose) { Text(AppStrings.cancel, color = DestinyTheme.muted) }
        },
        title = { Text("导入数据", color = DestinyTheme.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "点击「选择文件导入」选取 destiny-backup.zip。导入按 id 合并，已存在的档案与图片将被覆盖。",
                    fontSize = 12.sp,
                    color = DestinyTheme.muted,
                )
                Spacer(Modifier.height(8.dp))
                BasicInputField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = "密码（加密备份填写）",
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = { onPickFile(password) }) {
                    Text("选择文件导入", color = DestinyTheme.accent)
                }
                if (message.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(message, fontSize = 12.sp, color = DestinyTheme.accent)
                }
            }
        },
    )
}

/** 快捷入口：统一压成一行小 chip，小屏也能横滑看到全部。 */
@Composable
private fun QuickTools(
    group: String,
    onAdd: () -> Unit,
    onOpenLiuyao: () -> Unit,
    onOpenXiaoLiuRen: () -> Unit,
    onOpenMeiHua: () -> Unit,
    onOpenQimen: () -> Unit,
    onOpenYangZhai: () -> Unit,
) {
    Text(
        text = AppStrings.quickTools,
        color = DestinyTheme.muted,
        fontSize = 11.sp,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when (group) {
            SanCai.TIAN -> {
                QuickTool(FeatherIcons.Plus, AppStrings.newLifeCase, primary = true, onClick = onAdd)
                QuickTool(
                    FeatherIcons.Grid,
                    AppStrings.caseTypeLabel(CaseType.QIMEN),
                    onClick = onOpenQimen,
                )
            }

            SanCai.REN -> {
                QuickTool(
                    FeatherIcons.Hexagon,
                    AppStrings.caseTypeLabel(CaseType.LIUYAO),
                    onClick = onOpenLiuyao,
                )
                QuickTool(
                    FeatherIcons.Compass,
                    AppStrings.caseTypeLabel(CaseType.XIAOLIUREN),
                    onClick = onOpenXiaoLiuRen,
                )
                QuickTool(
                    FeatherIcons.Aperture,
                    AppStrings.caseTypeLabel(CaseType.MEIHUA),
                    onClick = onOpenMeiHua,
                )
            }

            SanCai.DI -> QuickTool(FeatherIcons.Star, AppStrings.yangzhai, onClick = onOpenYangZhai)
        }
    }
}

@Composable
private fun QuickTool(
    icon: ImageVector,
    title: String,
    primary: Boolean = false,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .width(84.dp)
            .clip(shape)
            .background(if (primary) theme.accent else theme.card)
            .border(1.dp, if (primary) theme.accent else theme.line, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (primary) Color.White else theme.accent,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            color = if (primary) Color.White else theme.ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun FilterToggle(active: Boolean, onClick: () -> Unit) {
    val theme = DestinyTheme
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (active) theme.accent.copy(alpha = 0.14f) else theme.panel)
            .border(1.dp, if (active) theme.accent else theme.line, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = AppStrings.filter,
                color = if (active) theme.accent else theme.ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
            if (active) {
                Spacer(Modifier.width(5.dp))
                Box(
                    Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(theme.accent),
                )
            }
        }
    }
}

@Composable
private fun MenuAction(icon: ImageVector, text: String, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text, color = DestinyTheme.ink, fontSize = 13.sp) },
        onClick = onClick,
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DestinyTheme.accent,
                modifier = Modifier.size(16.dp),
            )
        },
    )
}

@Composable
private fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    val theme = DestinyTheme
    DestinyInputField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        placeholder = AppStrings.searchHint,
        imeAction = ImeAction.Search,
        leadingIcon = {
            Icon(
                imageVector = FeatherIcons.Search,
                contentDescription = null,
                tint = theme.muted,
                modifier = Modifier.size(16.dp),
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                Icon(
                    imageVector = FeatherIcons.X,
                    contentDescription = "清除",
                    tint = theme.muted,
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .clickable { onQueryChange("") }
                        .padding(2.dp),
                )
            }
        } else null,
    )
}

@Composable
private fun GroupTabRow(
    current: String,
    counts: Map<String, Int>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = DestinyTheme
    Row(modifier = modifier.fillMaxWidth()) {
        val groups = SanCai.ALL
        groups.forEach { group ->
            val active = current == group
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelect(group) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "${sanCaiLabel(group)} ${counts[group] ?: 0}",
                    color = if (active) theme.accent else theme.muted,
                    fontSize = 14.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.42f)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(if (active) theme.accent else Color.Transparent),
                )
            }
        }
    }
}

@Composable
private fun sanCaiLabel(group: String): String = when (group) {
    SanCai.TIAN -> AppStrings.sancaiTian
    SanCai.REN -> AppStrings.sancaiRen
    SanCai.DI -> AppStrings.sancaiDi
    else -> group
}

@Composable
private fun TypeFilterRow(
    modifier: Modifier = Modifier,
    current: String?,
    types: List<String>,
    counts: Map<String, Int>,
    onSelect: (String?) -> Unit,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val options = listOf(null) + types
        options.forEach { type ->
            val label = if (type == null) AppStrings.all else AppStrings.caseTypeLabel(type)
            val active = type == current
            val count = if (type == null) counts.values.sum() else (counts[type] ?: 0)
            DestinyChip(
                text = "$label $count",
                selected = active,
                onClick = { onSelect(type) },
            )
        }
    }
}

@Composable
private fun SortButton(
    current: SortKey,
    ascending: Boolean,
    onSelect: (SortKey) -> Unit,
) {
    val theme = DestinyTheme
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(
                "${AppStrings.sort} · ${AppStrings.t(current.labelKey)} ${if (ascending) "↑" else "↓"}",
                color = theme.muted,
                fontSize = 12.sp,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = theme.card,
        ) {
            SortKey.entries.forEach { key ->
                DropdownMenuItem(
                    text = {
                        Text(
                            AppStrings.t(key.labelKey),
                            color = if (key == current) theme.accent else theme.ink,
                            fontSize = 13.sp,
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(key)
                    },
                )
            }
        }
    }
}

@Composable
private fun EmptyState(
    searching: Boolean,
    group: String,
    onAdd: () -> Unit,
) {
    val theme = DestinyTheme
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = if (searching) FeatherIcons.Search else FeatherIcons.Plus,
            contentDescription = null,
            tint = theme.muted,
            modifier = Modifier.size(32.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            if (searching) AppStrings.noMatch else AppStrings.noArchives,
            color = theme.ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
        if (!searching) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                when (group) {
                    SanCai.REN -> AppStrings.emptyLife
                    SanCai.TIAN -> AppStrings.emptyDivination
                    else -> AppStrings.emptyDi
                },
                color = theme.muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 32.dp),
            )
            if (group == SanCai.REN) {
                Spacer(modifier = Modifier.height(18.dp))
                Button(onClick = onAdd) { Text(AppStrings.newLifeCase, fontSize = 13.sp) }
            }
        }
    }
}

/** 长占问保留首尾、中间省略，避免标题行被挤爆。 */
private fun middleEllipsis(text: String, max: Int = 22): String {
    if (text.length <= max) return text
    val head = (max - 1) / 2
    val tail = max - 1 - head
    return text.take(head) + "…" + text.takeLast(tail)
}

@Composable
private fun ProfileRow(
    profile: Profile,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val theme = DestinyTheme
    val accentBg = if (profile.gender == "女") theme.female else theme.male
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.card)
            .border(1.dp, theme.line.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(accentBg.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                (profile.name.ifBlank { "未" }).take(1),
                color = accentBg,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    middleEllipsis(profile.name.ifBlank { AppStrings.unnamed }),
                    color = theme.ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (profile.gender.isNotBlank()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        profile.gender,
                        color = if (profile.gender == "女") theme.female else theme.male,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                (if (profile.gender == "女") theme.female else theme.male)
                                    .copy(alpha = 0.10f)
                            )
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
                if (profile.caseType != CaseType.BAZI) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        AppStrings.caseTypeLabel(profile.caseType),
                        color = theme.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(theme.accent.copy(alpha = 0.10f))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
                if (profile.caseType == CaseType.BAZI &&
                    profile.groupName.isNotBlank() && profile.groupName != "默认"
                ) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("· ${profile.groupName}", color = theme.muted, fontSize = 11.sp)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            val subtitle = if (profile.birthday.isNotBlank()) {
                "${profile.solarDateDisplay.ifBlank { profile.birthday }} · ${timeIndexLabel(profile.timeIndex)}"
            } else {
                profile.note.lineSequence().firstOrNull { it.isNotBlank() }?.removePrefix("【占问】")?.take(40)
                    ?: AppStrings.caseTypeLabel(profile.caseType)
            }
            Text(subtitle, color = theme.muted, fontSize = 12.sp)
            if (profile.baziSummary.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    profile.baziSummary,
                    color = theme.accent,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
        @OptIn(ExperimentalMaterial3Api::class)
        TooltipBox(
            positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = { PlainTooltip { Text(AppStrings.delete) } },
            state = rememberTooltipState(),
        ) {
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = FeatherIcons.Trash2,
                    contentDescription = AppStrings.delete,
                    tint = theme.danger,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun ShareDialog(
    message: String,
    qrBytes: ByteArray?,
    loading: Boolean = false,
    onShare: (password: String) -> Unit,
    onCopy: () -> Unit,
    onClose: () -> Unit,
) {
    var encrypt by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (message.startsWith("https://")) {
                    TextButton(onClick = onCopy) {
                        Text("复制链接", color = DestinyTheme.accent)
                    }
                }
                TextButton(onClick = onClose) {
                    Text(AppStrings.close, color = DestinyTheme.accent)
                }
            }
        },
        title = { Text(AppStrings.shareLink, color = DestinyTheme.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "生成备份包并上传到临时文件服务（x0.at），得到一个分享链接（至少保留 3 天、最长 100 天；主服务不可用时会自动改用备用服务，有效期更短），请尽快导入。",
                    fontSize = 12.sp,
                    color = DestinyTheme.muted,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = encrypt, onCheckedChange = { encrypt = it })
                    Text("加密备份（用密码保护）", fontSize = 12.sp, color = DestinyTheme.ink)
                }
                if (encrypt) {
                    Spacer(Modifier.height(4.dp))
                    BasicInputField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = AppStrings.password,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
                Spacer(Modifier.height(10.dp))
                TextButton(
                    onClick = { onShare(password) },
                    enabled = (!encrypt || password.isNotBlank()) && !loading,
                ) {
                    if (loading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = DestinyTheme.accent,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("正在生成并上传…", color = DestinyTheme.accent)
                        }
                    } else {
                        Text("生成分享链接", color = DestinyTheme.accent)
                    }
                }
                if (message.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    if (message.startsWith("https://")) {
                        Text("分享链接（可复制或扫码）：", fontSize = 12.sp, color = DestinyTheme.muted)
                        Spacer(Modifier.height(4.dp))
                        SelectionContainer {
                            Text(message, fontSize = 12.sp, color = DestinyTheme.ink)
                        }
                        Spacer(Modifier.height(8.dp))
                        qrBytes?.let { bytes ->
                            AsyncImage(
                                model = bytes,
                                contentDescription = "分享二维码",
                                modifier = Modifier
                                    .size(180.dp)
                                    .align(Alignment.CenterHorizontally),
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        Text("（已自动复制到剪贴板，也可点「复制链接」）", fontSize = 11.sp, color = DestinyTheme.muted)
                    } else {
                        Text(message, fontSize = 12.sp, color = DestinyTheme.accent)
                    }
                }
            }
        },
    )
}

@Composable
private fun LinkImportDialog(
    message: String,
    loading: Boolean = false,
    onImport: (link: String, password: String) -> Unit,
    onClose: () -> Unit,
) {
    var link by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(onClick = onClose) { Text(AppStrings.cancel, color = DestinyTheme.muted) }
        },
        title = { Text(AppStrings.importLink, color = DestinyTheme.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "粘贴他人分享的临时文件链接（x0.at 链接 3~100 天内有效），下载并导入。",
                    fontSize = 12.sp,
                    color = DestinyTheme.muted,
                )
                Spacer(Modifier.height(8.dp))
                BasicInputField(
                    value = link,
                    onValueChange = { link = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = "分享链接",
                    singleLine = true,
                )
                Spacer(Modifier.height(8.dp))
                BasicInputField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = "密码（加密备份填写）",
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                Spacer(Modifier.height(10.dp))
                TextButton(
                    onClick = { onImport(link, password) },
                    enabled = link.isNotBlank() && !loading,
                ) {
                    if (loading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = DestinyTheme.accent,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("正在下载并导入…", color = DestinyTheme.accent)
                        }
                    } else {
                        Text("下载并导入", color = DestinyTheme.accent)
                    }
                }
                if (message.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(message, fontSize = 12.sp, color = DestinyTheme.accent)
                }
            }
        },
    )
}

/**
 * 与 Material3 的 OutlinedTextField 等价，但基于 Foundation 的 BasicTextField，
 * 以避开当前引入的 Material3(alpha) 与 Foundation 版本二进制不兼容（CustomStyle.applyStyle）导致的崩溃。
 */
@Composable
private fun BasicInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = false,
    textStyle: TextStyle = TextStyle.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .border(1.dp, DestinyTheme.muted, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        singleLine = singleLine,
        textStyle = textStyle,
        visualTransformation = visualTransformation,
        decorationBox = { innerTextField ->
            Column {
                if (label != null) {
                    Text(label, fontSize = 12.sp, color = DestinyTheme.muted)
                    Spacer(Modifier.height(4.dp))
                }
                if (value.isEmpty() && placeholder != null) {
                    Text(placeholder, fontSize = 13.sp, color = DestinyTheme.muted)
                }
                innerTextField()
            }
        },
    )
}
