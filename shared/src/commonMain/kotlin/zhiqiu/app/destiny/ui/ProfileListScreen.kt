package zhiqiu.app.destiny.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import zhiqiu.app.destiny.oinkcompat.AlertDialog
import zhiqiu.app.destiny.oinkcompat.Button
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
import androidx.compose.runtime.key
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.icons.FeatherIcons
import compose.icons.feathericons.BookOpen
import compose.icons.feathericons.Aperture
import compose.icons.feathericons.Grid
import compose.icons.feathericons.Compass
import compose.icons.feathericons.Home
import compose.icons.feathericons.Sliders
import compose.icons.feathericons.Download
import compose.icons.feathericons.Hexagon
import compose.icons.feathericons.Link
import compose.icons.feathericons.Search
import compose.icons.feathericons.Share2
import compose.icons.feathericons.Settings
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
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import zhiqiu.app.destiny.profile.CaseType
import zhiqiu.app.destiny.profile.divinationQuestion
import zhiqiu.app.destiny.profile.divinationResult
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
    group: String,
    onGroupChange: (String) -> Unit,
    archiveReset: Int,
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
    bottomInset: Dp = 0.dp,
) {
    val scope = rememberCoroutineScope()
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

    Box(modifier = Modifier.fillMaxSize().background(DestinyTheme.page)) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize().align(Alignment.TopCenter),
        ) {
            DestinyTopBar(
                title = AppStrings.t("home_title"),
                actions = {
                    TipIconButton(
                        icon = FeatherIcons.Home,
                        contentDescription = AppStrings.yangzhai,
                        onClick = onOpenYangZhai,
                    )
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
                    Box {
                        TipIconButton(
                            icon = FeatherIcons.MoreVertical,
                            contentDescription = AppStrings.t("more"),
                            onClick = { showMenu = true },
                        )
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            containerColor = DestinyTheme.card,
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
                },
            )
            GroupTabRow(current = group, onSelect = onGroupChange)
            key(group, archiveReset) {
                ArchiveContent(
                    profiles = profiles,
                    group = group,
                    bottomInset = bottomInset,
                    onAdd = onAdd,
                    onOpen = onOpen,
                    onDelete = { pendingDelete = it },
                    onOpenLiuyao = onOpenLiuyao,
                    onOpenXiaoLiuRen = onOpenXiaoLiuRen,
                    onOpenMeiHua = onOpenMeiHua,
                    onOpenQimen = onOpenQimen,
                )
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

@Composable
private fun ArchiveContent(
    profiles: List<Profile>,
    group: String,
    bottomInset: Dp,
    onAdd: () -> Unit,
    onOpen: (Profile) -> Unit,
    onDelete: (Profile) -> Unit,
    onOpenLiuyao: () -> Unit,
    onOpenXiaoLiuRen: () -> Unit,
    onOpenMeiHua: () -> Unit,
    onOpenQimen: () -> Unit,
) {
    val isDivination = group == CaseType.DIVINATION_GROUP
    var query by rememberSaveable { mutableStateOf("") }
    var typeFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var sortKey by rememberSaveable { mutableStateOf(SortKey.CREATED) }
    var ascending by rememberSaveable { mutableStateOf(false) }
    val groupProfiles = remember(profiles, group) { profiles.filter { CaseType.groupOf(it.caseType) == group } }
    val counts = remember(groupProfiles) { groupProfiles.groupingBy { it.caseType }.eachCount() }
    val term = query.trim()
    val language = AppStrings.language
    val sorted = remember(groupProfiles, term, typeFilter, sortKey, ascending, language) {
        val filtered = groupProfiles.filter { profile ->
            (typeFilter == null || profile.caseType == typeFilter) &&
                (term.isBlank() || profile.matchesArchiveSearch(term))
        }
        val comparator = when (sortKey) {
            SortKey.CREATED -> compareBy<Profile> { it.createdAt }.thenBy { it.id }
            SortKey.NAME -> compareBy<Profile> { it.name }.thenBy { it.id }
            SortKey.BIRTH -> compareBy<Profile> { birthSortValue(it) }.thenBy { it.id }
        }
        filtered.sortedWith(if (ascending) comparator else comparator.reversed())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 28.dp + bottomInset),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (isDivination) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ArchiveHeading(AppStrings.t("new_divination"))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CastingTile(FeatherIcons.Hexagon, CaseType.LIUYAO, Modifier.weight(1f), onOpenLiuyao)
                        CastingTile(FeatherIcons.Compass, CaseType.XIAOLIUREN, Modifier.weight(1f), onOpenXiaoLiuRen)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CastingTile(FeatherIcons.Aperture, CaseType.MEIHUA, Modifier.weight(1f), onOpenMeiHua)
                        CastingTile(FeatherIcons.Grid, CaseType.QIMEN, Modifier.weight(1f), onOpenQimen)
                    }
                }
            }
        }
        item {
            Column(
                modifier = Modifier.padding(top = if (isDivination) 12.dp else 0.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        ArchiveHeading(AppStrings.t(if (isDivination) "divination_records" else "life_records"))
                        Text(
                            if (term.isNotEmpty() || typeFilter != null) {
                                "${AppStrings.match} ${sorted.size} / ${groupProfiles.size}"
                            } else {
                                AppStrings.totalArchives(groupProfiles.size)
                            },
                            color = DestinyTheme.muted,
                            fontSize = 12.sp,
                        )
                    }
                    if (!isDivination) {
                        Button(onClick = onAdd) { Text(AppStrings.newLifeCase) }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SearchBar(
                        query = query,
                        onQueryChange = { query = it },
                        placeholder = if (isDivination) AppStrings.t("divination_search_hint") else AppStrings.searchHint,
                        modifier = Modifier.weight(1f),
                    )
                    SortButton(
                        current = sortKey,
                        ascending = ascending,
                        isDivination = isDivination,
                        onSelect = { key ->
                            if (sortKey == key) {
                                ascending = !ascending
                            } else {
                                sortKey = key
                                ascending = key == SortKey.NAME
                            }
                        },
                    )
                }
                if (isDivination) {
                    TypeFilterRow(
                        current = typeFilter,
                        types = CaseType.DIVINATION_TYPES,
                        counts = counts,
                        total = groupProfiles.size,
                        onSelect = { typeFilter = it },
                    )
                }

            }
        }
        if (sorted.isEmpty()) {
            item {
                EmptyState(
                    title = if (term.isNotEmpty() || typeFilter != null) {
                        AppStrings.noMatch
                    } else {
                        AppStrings.t(if (isDivination) "no_divination_records" else "no_life_records")
                    },
                    hint = when {
                        term.isNotEmpty() || typeFilter != null -> null
                        isDivination -> AppStrings.emptyDivination
                        else -> AppStrings.emptyLife
                    },
                    onReset = if (term.isNotEmpty() || typeFilter != null) {
                        {
                            query = ""
                            typeFilter = null
                        }
                    } else null,
                )
            }
        }
        items(sorted, key = { it.id }) { profile ->
            if (isDivination) {
                DivinationRow(profile, onClick = { onOpen(profile) }, onDelete = { onDelete(profile) })
            } else {
                ProfileRow(profile, onClick = { onOpen(profile) }, onDelete = { onDelete(profile) })
            }
        }
    }
}

private fun Profile.matchesArchiveSearch(term: String): Boolean =
    listOf(name, birthday, solarDateDisplay, baziSummary, note, groupName, AppStrings.caseTypeLabel(caseType))
        .any { it.contains(term, ignoreCase = true) } ||
        (caseType != CaseType.BAZI &&
            (divinationQuestion().contains(term, ignoreCase = true) ||
                divinationResult().contains(term, ignoreCase = true)))

@Composable
private fun ArchiveHeading(title: String) {
    Text(title, color = DestinyTheme.ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun CastingTile(icon: ImageVector, type: String, modifier: Modifier, onClick: () -> Unit) {
    DestinyCard(
        modifier = modifier.clickable(onClick = onClick, role = Role.Button),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Icon(icon, contentDescription = null, tint = DestinyTheme.accent, modifier = Modifier.size(19.dp))
            Text(
                AppStrings.caseTypeLabel(type),
                color = DestinyTheme.ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val theme = DestinyTheme
    DestinyInputField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = placeholder,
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
                    contentDescription = AppStrings.t("clear"),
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
private fun GroupTabRow(current: String, onSelect: (String) -> Unit) {
    val theme = DestinyTheme
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .background(theme.panel, shape).padding(4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(CaseType.DIVINATION_GROUP to AppStrings.divination, CaseType.LIFE to AppStrings.lifeCase)
            .forEach { (group, label) ->
                val selected = group == current
                Box(
                    modifier = Modifier.weight(1f)
                        .clip(shape)
                        .background(if (selected) theme.card else Color.Transparent)
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(group) })
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        color = if (selected) theme.accent else theme.muted,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
    }
}

@Composable
private fun TypeFilterRow(
    modifier: Modifier = Modifier,
    current: String?,
    types: List<String>,
    counts: Map<String, Int>,
    total: Int,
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
            val count = if (type == null) total else (counts[type] ?: 0)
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
    isDivination: Boolean,
    onSelect: (SortKey) -> Unit,
) {
    val theme = DestinyTheme
    var expanded by remember { mutableStateOf(false) }
    Box {
        TipIconButton(
            icon = FeatherIcons.Sliders,
            contentDescription = AppStrings.sort,
            onClick = { expanded = true },
            tint = if (current != SortKey.CREATED || ascending) theme.accent else theme.muted,
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = theme.card,
        ) {
            SortKey.entries.filter { !isDivination || it != SortKey.BIRTH }.forEach { key ->
                val label = AppStrings.t(if (isDivination && key == SortKey.CREATED) "sort_saved" else key.labelKey)
                DropdownMenuItem(
                    text = {
                        Text(
                            if (key == current) "$label ${if (ascending) "↑" else "↓"}" else label,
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
private fun EmptyState(title: String, hint: String?, onReset: (() -> Unit)?) {
    DestinyCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, color = DestinyTheme.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (hint != null) Text(hint, color = DestinyTheme.muted, fontSize = 13.sp)
            if (onReset != null) {
                TextButton(onClick = onReset) { Text(AppStrings.resetFilter) }
            }
        }
    }
}

@Composable
private fun DivinationRow(profile: Profile, onClick: () -> Unit, onDelete: () -> Unit) {
    val theme = DestinyTheme
    val type = AppStrings.caseTypeLabel(profile.caseType)
    val result = remember(profile) { profile.divinationResult() }
    val question = remember(profile) { profile.divinationQuestion().trim() }
    val title = profile.name.trim().ifBlank { question.ifBlank { type } }
    val detail = listOf(question, result).filter { it.isNotBlank() && it != title }.distinct()
    val savedAt = remember(profile.createdAt) {
        profile.createdAt.takeIf { it > 0 }?.let {
            val dateTime = Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.currentSystemDefault())
            "${dateTime.date} ${dateTime.hour.toString().padStart(2, '0')}:${dateTime.minute.toString().padStart(2, '0')}"
        }
    }
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier.fillMaxWidth().clip(shape).background(theme.card)
            .border(1.dp, theme.line, shape).clickable(onClick = onClick, role = Role.Button)
            .padding(start = 14.dp, end = 6.dp, top = 11.dp, bottom = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                listOfNotNull(type, savedAt).joinToString("  ·  "),
                color = theme.accent,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                title,
                color = theme.ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            detail.forEach {
                Text(it, color = theme.muted, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        RecordActions(onDelete = onDelete)
    }
}

@Composable
private fun RecordActions(onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TipIconButton(
            icon = FeatherIcons.MoreVertical,
            contentDescription = AppStrings.t("record_actions"),
            tint = DestinyTheme.muted,
            onClick = { expanded = true },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = DestinyTheme.card) {
            MenuAction(FeatherIcons.Trash2, AppStrings.delete) {
                expanded = false
                onDelete()
            }
        }
    }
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
                    profile.name.ifBlank { AppStrings.unnamed },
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
                if (profile.groupName.isNotBlank() && profile.groupName != "默认") {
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
        RecordActions(onDelete = onDelete)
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
