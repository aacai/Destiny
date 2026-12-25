package zhiqiu.app.destiny

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import zhiqiu.app.destiny.oinkcompat.AlertDialog
import zhiqiu.app.destiny.oinkcompat.MaterialThemeHost
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.oinkcompat.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import compose.icons.FeatherIcons
import compose.icons.feathericons.FileText
import compose.icons.feathericons.Grid
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Clock
import zhiqiu.app.destiny.update.UpdateResult
import zhiqiu.app.destiny.update.UpdateService
import zhiqiu.applewidgets.kmp.oink.overlay.OinkToastHost
import zhiqiu.applewidgets.kmp.oink.overlay.OinkToastVariant
import zhiqiu.applewidgets.kmp.oink.overlay.rememberOinkToastState
import zhiqiu.app.destiny.i18n.AppStrings
import zhiqiu.app.destiny.profile.CaseType
import zhiqiu.app.destiny.profile.LiuYaoPayload
import zhiqiu.app.destiny.profile.MeiHuaPayload
import zhiqiu.app.destiny.profile.Profile
import zhiqiu.app.destiny.profile.ProfileRepository
import zhiqiu.app.destiny.profile.QimenPayload
import zhiqiu.app.destiny.profile.XiaoLiuRenPayload
import zhiqiu.app.destiny.profile.divinationQuestion
import zhiqiu.app.destiny.platform.AppBackHandler
import zhiqiu.app.destiny.platform.NativeTitleBar
import zhiqiu.app.destiny.platform.NativeTitleBarSync
import zhiqiu.app.destiny.platform.StatusBarIconSync
import zhiqiu.app.destiny.platform.TitleBarBandHeight
import zhiqiu.app.destiny.sharing.BackupSharing
import zhiqiu.app.destiny.sharing.FileIoClient
import zhiqiu.app.destiny.sharing.createSharedHttpClient
import zhiqiu.app.destiny.ui.AboutDialog
import zhiqiu.app.destiny.ui.AddProfileScreen
import zhiqiu.app.destiny.ui.FeaturesScreen
import zhiqiu.app.destiny.ui.ChartPagerScreen
import zhiqiu.app.destiny.ui.CaseEditScreen
import zhiqiu.app.destiny.ui.CaseNoteSection
import zhiqiu.app.destiny.ui.DraggableAddFab
import zhiqiu.app.destiny.ui.SimpleCaseDetail
import zhiqiu.app.destiny.ui.ProfileListScreen
import zhiqiu.app.destiny.ui.books.BookshelfScreen
import zhiqiu.app.destiny.ui.books.ReaderScreen
import zhiqiu.app.destiny.ui.settings.SettingsScreen
import zhiqiu.app.destiny.ui.yangzhai.YangZhaiScreen
import zhiqiu.app.destiny.ui.theme.DestinyAppThemes
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import zhiqiu.app.destiny.ui.theme.DestinyThemeConfig
import zhiqiu.app.destiny.ui.theme.DestinyThemeSkin
import zhiqiu.app.destiny.ui.theme.MiuixDestinyThemeConfig
import zhiqiu.app.destiny.ui.theme.DestinyThemeProvider
import zhiqiu.app.destiny.ui.theme.LocalDestinyAppThemes
import zhiqiu.app.destiny.ui.theme.ThemeRevealOverlay
import zhiqiu.app.destiny.ui.DockItem
import zhiqiu.app.destiny.ui.GlassDock
import zhiqiu.app.destiny.ui.GlassDockContentInset
import zhiqiu.applewidgets.kmp.liquid.liquidBackdropSource
import zhiqiu.applewidgets.kmp.liquid.rememberLiquidBackdrop

import zhiqiu.liuyao.ui.LiuYaoCaseViewer
import zhiqiu.liuyao.ui.LiuYaoScreen
import zhiqiu.liuyao.ui.ZhouyiBrowserScreen
import zhiqiu.meihua.ui.MeiHuaCaseViewer
import zhiqiu.meihua.ui.MeiHuaScreen
import zhiqiu.qimen.ui.QimenCaseViewer
import zhiqiu.qimen.ui.QimenScreen
import zhiqiu.xiaoliuren.ui.XiaoLiuRenCaseViewer
import zhiqiu.xiaoliuren.ui.XiaoLiuRenScreen

private const val MotionDurationShort = 150
private const val MotionDurationMedium = 250
private val MotionEaseEmphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val MotionEaseStandard = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val MotionEaseAccelerate = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val MotionEaseDecelerate = CubicBezierEasing(0f, 0f, 0.2f, 1f)

private const val FabOffsetPrefKey = "ui.fab_offset"
private const val LastUpdateCheckPrefKey = "app.last_update_check"
private const val UpdateCheckIntervalMillis = 24L * 60 * 60 * 1000
private const val UpdateCheckDelayMillis = 2_000L

private fun parseFabOffset(raw: String): Offset? {
    val parts = raw.split(',')
    if (parts.size != 2) return null
    val x = parts[0].toFloatOrNull() ?: return null
    val y = parts[1].toFloatOrNull() ?: return null
    return Offset(x, y)
}

private object Routes {
    const val Features = "features"
    const val List = "list"
    const val Add = "add"
    const val Edit = "edit/{profileId}"
    const val Chart = "chart/{profileId}"
    const val CaseEdit = "caseEdit/{profileId}"
    const val Books = "books"
    const val Reader = "reader/{bookId}"
    const val Liuyao = "liuyao"
    const val Yijing = "yijing"
    const val XiaoLiuRen = "xiaoliuren"
    const val MeiHua = "meihua"
    const val Qimen = "qimen"
    const val YangZhai = "yangzhai"
    const val Settings = "settings"

    fun chart(profileId: String) = "chart/$profileId"
    fun caseEdit(profileId: String) = "caseEdit/$profileId"
    fun edit(profileId: String) = "edit/$profileId"
    fun reader(bookId: String) = "reader/$bookId"
}

@Composable
fun App(aboutOpen: MutableState<Boolean> = rememberSaveable { mutableStateOf(false) }) {
    var repository by remember { mutableStateOf<ProfileRepository?>(null) }
    var schemaError by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadKey) {
        schemaError = false
        try {
            val repo = createProfileRepository()
            // 触发数据库打开与 schema 校验，尽早暴露“结构不兼容”错误（否则会在首次查询时崩溃）
            repo.getAll()
            repository = repo
        } catch (e: IllegalStateException) {
            if (e.message?.contains("cannot verify the data integrity", ignoreCase = true) == true) {
                schemaError = true
            } else {
                throw e
            }
        }
    }

    if (repository != null) {
        App(repository = repository!!, aboutOpen = aboutOpen)
    }

    if (schemaError) {
        AlertDialog(
            onDismissRequest = { /* 必须显式选择，不允许点外部关闭 */ },
            title = { Text("数据库结构已变更") },
            text = {
                Text(
                    "检测到旧数据库与当前应用版本不兼容，无法直接打开。" +
                        "是否删除旧数据（含本地批注图片）并重新创建？此操作不可恢复；" +
                        "如有备份，可在删除后通过“导入备份”恢复。",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteAppData()
                        schemaError = false
                        reloadKey++
                    },
                ) { Text("删除旧数据并继续") }
            },
            dismissButton = {
                TextButton(onClick = { exitApp() }) { Text("退出应用") }
            },
        )
    }
}

@Composable
fun App(
    repository: ProfileRepository,
    themes: DestinyAppThemes = DestinyAppThemes.Default,
    aboutOpen: MutableState<Boolean> = rememberSaveable { mutableStateOf(false) },
) {
    val scope = rememberCoroutineScope()
    val loadedProfiles: List<Profile>? by repository.observeAll().collectAsState(initial = null)
    val profiles = loadedProfiles.orEmpty()
    val readerStore = remember(repository) { repository.readerStore }
    val sharing = remember { BackupSharing(FileIoClient(createSharedHttpClient())) }
    val navController = rememberNavController()
    val toastState = rememberOinkToastState()
    val dockBackdrop = rememberLiquidBackdrop()
    val dockItems = listOf(
        DockItem(Routes.Features, AppStrings.t("dock_features"), FeatherIcons.Grid),
        DockItem(Routes.List, AppStrings.t("dock_archive"), FeatherIcons.FileText),
    )
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showDock = dockItems.any { it.route == currentRoute }
    val wideLayout = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp() >= 840.dp
    }
    // 存档后立刻跳详情时，observeAll 的 Flow 可能还没发新值，先用它兜底。
    var justSaved by remember { mutableStateOf<Profile?>(null) }
    var archiveGroup by rememberSaveable { mutableStateOf(CaseType.LIFE) }
    var archiveReset by rememberSaveable { mutableIntStateOf(0) }
    val savingDivinations = remember { mutableSetOf<String>() }
    // 主页(Routes.List)是导航栈根，永不 pop；防止连点返回把主页 pop 掉导致白屏。
    fun goBack() {
        if (navController.previousBackStackEntry != null) navController.popBackStack()
    }

    fun saveDivination(source: NavBackStackEntry, profile: Profile) {
        if (navController.currentBackStackEntry != source || !savingDivinations.add(source.id)) return
        scope.launch {
            try {
                val saved = repository.upsert(profile)
                toastState.show(AppStrings.t("saved_divination"), OinkToastVariant.Success)
                if (navController.currentBackStackEntry == source) {
                    justSaved = saved
                    archiveGroup = CaseType.DIVINATION_GROUP
                    archiveReset++
                    navController.navigate(Routes.chart(saved.id)) {
                        popUpTo(Routes.Features)
                        launchSingleTop = true
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                toastState.show(AppStrings.t("divination_save_failed"), OinkToastVariant.Danger)
            } finally {
                savingDivinations.remove(source.id)
            }
        }
    }

    fun withQuestion(profile: Profile, question: String): String = when (profile.caseType) {
        CaseType.LIUYAO -> (LiuYaoPayload.decode(profile.payload) ?: LiuYaoPayload()).copy(question = question).encode()
        CaseType.XIAOLIUREN -> (XiaoLiuRenPayload.decode(profile.payload) ?: XiaoLiuRenPayload()).copy(question = question).encode()
        CaseType.MEIHUA -> (MeiHuaPayload.decode(profile.payload) ?: MeiHuaPayload()).copy(question = question).encode()
        CaseType.QIMEN -> (QimenPayload.decode(profile.payload) ?: QimenPayload()).copy(question = question).encode()
        else -> profile.payload
    }

    var colorMode by remember { mutableStateOf(DestinyColorMode.Light) }
    var themeSkin by remember { mutableStateOf(DestinyThemeSkin.Oink) }
    var colorModeReady by remember { mutableStateOf(false) }
    var oldThemePage by remember { mutableStateOf(Color.Unspecified) }
    var currentPageColor by remember { mutableStateOf(Color.Unspecified) }
    currentPageColor = DestinyTheme.page
    var revealOrigin by remember { mutableStateOf(Offset.Zero) }
    var revealToDark by remember { mutableStateOf(false) }
    val revealProgress = remember { Animatable(0f) }
    val themeScope = rememberCoroutineScope()
    var fabOffset by remember { mutableStateOf<Offset?>(null) }
    LaunchedEffect(readerStore) {
        colorMode = DestinyColorMode.fromPref(readerStore.get(DestinyColorMode.PrefKey))
        themeSkin = DestinyThemeSkin.fromPref(readerStore.get(DestinyThemeSkin.PrefKey))
        fabOffset = readerStore.get(FabOffsetPrefKey)?.let(::parseFabOffset)
        colorModeReady = true
    }

    fun setThemeSkin(skin: DestinyThemeSkin) {
        themeSkin = skin
        readerStore.put(DestinyThemeSkin.PrefKey, skin.prefValue)
    }

    // 启动后台检查更新：首屏就绪后延迟执行，24 小时内只查一次，不阻塞界面。
    var backgroundUpdateResult by remember { mutableStateOf<UpdateResult?>(null) }
    LaunchedEffect(readerStore) {
        val lastCheck = readerStore.get(LastUpdateCheckPrefKey)?.toLongOrNull() ?: 0L
        if (Clock.System.now().toEpochMilliseconds() - lastCheck < UpdateCheckIntervalMillis) return@LaunchedEffect
        delay(UpdateCheckDelayMillis)
        val result = UpdateService().check()
        readerStore.put(LastUpdateCheckPrefKey, Clock.System.now().toEpochMilliseconds().toString())
        if (result is UpdateResult.Available) {
            backgroundUpdateResult = result
            toastState.show("发现新版本 v${result.version}，可在设置中下载", OinkToastVariant.Success)
        }
    }

    fun saveFabOffset(offset: Offset) {
        fabOffset = offset
        readerStore.put(FabOffsetPrefKey, "${offset.x},${offset.y}")
    }

    fun setColorMode(mode: DestinyColorMode) {
        colorMode = mode
        readerStore.put(DestinyColorMode.PrefKey, mode.prefValue)
    }

    fun requestThemeToggle(origin: Offset) {
        val target = colorMode.toggle()
        val oldPage = currentPageColor
        themeScope.launch {
            revealProgress.stop()
            revealProgress.snapTo(0f)
            oldThemePage = oldPage
            revealOrigin = origin
            revealToDark = target == DestinyColorMode.Dark
            setColorMode(target)
            revealProgress.animateTo(1f, animationSpec = tween(420, easing = MotionEaseEmphasized))
            oldThemePage = Color.Unspecified
        }
    }

    if (!colorModeReady) return

    val appThemeConfig = if (themeSkin == DestinyThemeSkin.Miuix) MiuixDestinyThemeConfig else themes.app
    val miuixColors = if (colorMode == DestinyColorMode.Dark) darkColorScheme() else lightColorScheme()

    @Composable
    fun SkinProviders(content: @Composable () -> Unit) {
        if (themeSkin == DestinyThemeSkin.Miuix) {
            MiuixTheme(colors = miuixColors) {
                DestinyThemeProvider(mode = colorMode, config = appThemeConfig, content = content)
            }
        } else {
            DestinyThemeProvider(mode = colorMode, config = appThemeConfig, content = content)
        }
    }

    CompositionLocalProvider(
        LocalDestinyAppThemes provides themes,
    ) {
        SkinProviders {
            NativeTitleBarSync(colorMode)
            StatusBarIconSync(colorMode)
            val colors = DestinyTheme
            MaterialThemeHost(darkTheme = colorMode == DestinyColorMode.Dark) {
                // 系统/手势返回键：逐层返回，已在主页则退出应用（不 pop 根页面）。
                AppBackHandler(enabled = true) {
                    if (aboutOpen.value) {
                        aboutOpen.value = false
                    } else if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else {
                        exitApp()
                    }
                }
                Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    // 红绿灯色带由宿主统一留出，各页面顶栏不必各自避让
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.page)
                        .liquidBackdropSource(dockBackdrop)
                        .padding(top = TitleBarBandHeight)
                        .safeDrawingPadding()
                        .imePadding(),
                    navController = navController,
                    startDestination = Routes.Features,
                    enterTransition = {
                        fadeIn(
                            animationSpec = tween(MotionDurationMedium, easing = MotionEaseStandard),
                        ) + slideInHorizontally(
                            initialOffsetX = { it / 8 },
                            animationSpec = tween(MotionDurationMedium, easing = MotionEaseEmphasized),
                        )
                    },
                    exitTransition = {
                        fadeOut(
                            animationSpec = tween(MotionDurationShort, easing = MotionEaseAccelerate),
                        ) + slideOutHorizontally(
                            targetOffsetX = { -it / 12 },
                            animationSpec = tween(MotionDurationShort, easing = MotionEaseAccelerate),
                        )
                    },
                    popEnterTransition = {
                        fadeIn(
                            animationSpec = tween(MotionDurationMedium, easing = MotionEaseDecelerate),
                        ) + slideInHorizontally(
                            initialOffsetX = { -it / 12 },
                            animationSpec = tween(MotionDurationMedium, easing = MotionEaseEmphasized),
                        )
                    },
                    popExitTransition = {
                        fadeOut(
                            animationSpec = tween(MotionDurationMedium, easing = MotionEaseAccelerate),
                        ) + slideOutHorizontally(
                            targetOffsetX = { it / 6 },
                            animationSpec = tween(MotionDurationMedium, easing = MotionEaseEmphasized),
                        )
                    },
                ) {
                composable(Routes.Features) {
                    FeaturesScreen(
                        bottomInset = GlassDockContentInset,
                        onOpenLiuyao = { navController.navigate(Routes.Liuyao) },
                        onOpenXiaoLiuRen = { navController.navigate(Routes.XiaoLiuRen) },
                        onOpenMeiHua = { navController.navigate(Routes.MeiHua) },
                        onOpenQimen = { navController.navigate(Routes.Qimen) },
                        onOpenYangZhai = { navController.navigate(Routes.YangZhai) },
                        onOpenBooks = { navController.navigate(Routes.Books) },
                        onOpenSettings = { navController.navigate(Routes.Settings) },
                        colorMode = colorMode,
                        onToggleColorMode = { origin -> requestThemeToggle(origin) },
                    )
                }
                composable(Routes.List) {
                    ProfileListScreen(
                        bottomInset = GlassDockContentInset,
                        profiles = profiles,
                        group = archiveGroup,
                        onGroupChange = { archiveGroup = it },
                        archiveReset = archiveReset,
                        onOpen = { profile ->
                            navController.navigate(Routes.chart(profile.id))
                        },
                        onDelete = { profile ->
                            scope.launch { repository.delete(profile.id) }
                        },
                        onExportBackup = { password -> repository.exportBackupBytes(password) },
                        onImportBackup = { bytes, password -> repository.importBackupBytes(bytes, password) },
                        sharing = sharing,
                        onOpenSettings = { navController.navigate(Routes.Settings) },
                        colorMode = colorMode,
                        onToggleColorMode = { origin -> requestThemeToggle(origin) },
                        onOpenAbout = { aboutOpen.value = true },
                    )
                }
                composable(Routes.Settings) {
                    SettingsScreen(
                        colorMode = colorMode,
                        onColorModeChange = { setColorMode(it) },
                        themeSkin = themeSkin,
                        onThemeSkinChange = ::setThemeSkin,
                        onBack = { goBack() },
                        initialUpdateResult = backgroundUpdateResult,
                    )
                }
                composable(Routes.XiaoLiuRen) { entry ->
                    XiaoLiuRenScreen(
                        onBack = { goBack() },
                        darkTheme = colorMode == DestinyColorMode.Dark,
                        themeConfig = themes.xlr,
                        onSave = { save ->
                            val now = Clock.System.now().toEpochMilliseconds()
                            saveDivination(
                                entry,
                                Profile(
                                    id = save.id,
                                    name = save.name,
                                    gender = "",
                                    birthdayType = "",
                                    birthday = "",
                                    timeIndex = 0,
                                    note = save.note,
                                    caseType = CaseType.XIAOLIUREN,
                                    payload = XiaoLiuRenPayload(
                                        mode = save.mode, question = save.question,
                                        solarYear = save.solarYear, solarMonth = save.solarMonth,
                                        solarDay = save.solarDay, solarHour = save.solarHour,
                                        solarMinute = save.solarMinute,
                                        lunarMonth = save.lunarMonth, lunarDay = save.lunarDay,
                                        hourBranchIndex = save.hourBranchIndex,
                                        isLeapMonth = save.isLeapMonth,
                                        countMonth = save.countMonth, countDay = save.countDay,
                                        countHour = save.countHour, castText = save.castText,
                                    ).encode(),
                                    groupName = save.groupName,
                                    createdAt = now,
                                    updatedAt = now,
                                ),
                            )
                        },
                    )
                }
                composable(Routes.MeiHua) { entry ->
                    MeiHuaScreen(
                        onBack = { goBack() },
                        darkTheme = colorMode == DestinyColorMode.Dark,
                        themeConfig = themes.mh,
                        onSave = { save ->
                            val now = Clock.System.now().toEpochMilliseconds()
                            saveDivination(
                                entry,
                                Profile(
                                    id = save.id,
                                    name = save.name,
                                    gender = "", birthdayType = "", birthday = "", timeIndex = 0,
                                    note = save.note,
                                    caseType = CaseType.MEIHUA,
                                    payload = MeiHuaPayload(
                                        tab = save.tab, question = save.question,
                                        lunarMonth = save.lunarMonth, lunarDay = save.lunarDay,
                                        hourBranch = save.hourBranch, yearBranch = save.yearBranch,
                                        leap = save.leap, upperNum = save.upperNum,
                                        lowerNum = save.lowerNum, summary = save.summary,
                                        upperTrigram = save.upperTrigram, lowerTrigram = save.lowerTrigram,
                                        movingYao = save.movingYao, posture = save.posture,
                                        solarText = save.solarText, hexagramSummary = save.hexagramSummary,
                                    ).encode(),
                                    groupName = save.groupName,
                                    createdAt = now, updatedAt = now,
                                ),
                            )
                        },
                    )
                }
                composable(Routes.Qimen) { entry ->
                    QimenScreen(
                        onBack = { goBack() },
                        darkTheme = colorMode == DestinyColorMode.Dark,
                        onSave = { save ->
                            val now = Clock.System.now().toEpochMilliseconds()
                            saveDivination(
                                entry,
                                Profile(
                                    id = save.id,
                                    name = save.name,
                                    gender = "", birthdayType = "", birthday = "", timeIndex = 0,
                                    note = save.note,
                                    caseType = CaseType.QIMEN,
                                    payload = QimenPayload(
                                        mode = save.mode, question = save.question,
                                        year = save.year, month = save.month, day = save.day,
                                        hour = save.hour, minute = save.minute,
                                        plate = save.plate, boundary = save.boundary,
                                        solarText = save.solarText, pillarText = save.pillarText,
                                        yuanText = save.yuanText, dunText = save.dunText,
                                    ).encode(),
                                    groupName = save.groupName,
                                    createdAt = now, updatedAt = now,
                                ),
                            )
                        },
                    )
                }
                composable(Routes.YangZhai) {
                    YangZhaiScreen(
                        readerStore = readerStore,
                        onBack = { goBack() },
                    )
                }
                composable(Routes.Liuyao) { entry ->
                    LiuYaoScreen(
                        onBack = { goBack() },
                        onOpenYijing = { navController.navigate(Routes.Yijing) },
                        darkTheme = colorMode == DestinyColorMode.Dark,
                        themeConfig = themes.pan,
                        onSave = { save ->
                            val now = Clock.System.now().toEpochMilliseconds()
                            saveDivination(
                                entry,
                                Profile(
                                    id = save.id,
                                    name = save.name,
                                    gender = "",
                                    birthdayType = "",
                                    birthday = "",
                                    timeIndex = 0,
                                    note = save.note,
                                    caseType = CaseType.LIUYAO,
                                    payload = LiuYaoPayload(
                                        yaoKinds = save.yaoKinds,
                                        year = save.year, month = save.month, day = save.day,
                                        hour = save.hour, minute = save.minute,
                                        topic = save.topic, sub = save.sub,
                                        guaZhu = save.guaZhu, gender = save.gender,
                                        question = save.question,
                                    ).encode(),
                                    groupName = save.groupName,
                                    createdAt = now,
                                    updatedAt = now,
                                ),
                            )
                        },
                    )
                }
                composable(Routes.Yijing) {
                    ZhouyiBrowserScreen(
                        onBack = { goBack() },
                        darkTheme = colorMode == DestinyColorMode.Dark,
                        themeConfig = themes.pan,
                    )
                }
                composable(Routes.Books) {
                    BookshelfScreen(
                        onBack = { goBack() },
                        onOpen = { bookId -> navController.navigate(Routes.reader(bookId)) },
                        readerStore = readerStore,
                    )
                }
                composable(
                    route = Routes.Reader,
                    arguments = listOf(
                        navArgument("bookId") { type = NavType.StringType },
                    ),
                ) { entry ->
                    val bookId = entry.arguments?.read { getStringOrNull("bookId") }.orEmpty()
                    ReaderScreen(
                        bookId = bookId,
                        readerStore = readerStore,
                        onBack = { goBack() },
                    )
                }
                composable(Routes.Add) {
                    AddProfileScreen(
                        onSave = { profile ->
                            scope.launch {
                                repository.upsert(profile)
                                goBack()
                            }
                        },
                        onCancel = { goBack() },
                    )
                }
                composable(
                    route = Routes.Edit,
                    arguments = listOf(
                        navArgument("profileId") { type = NavType.StringType },
                    ),
                ) { entry ->
                    val profileId = entry.arguments?.read { getStringOrNull("profileId") }
                    val profile = remember(profileId, profiles, justSaved) {
                        profiles.find { it.id == profileId }
                            ?: justSaved?.takeIf { it.id == profileId }
                    }
                    if (profile == null) {
                        LaunchedEffect(profileId) { goBack() }
                    } else {
                        AddProfileScreen(
                            initial = profile,
                            onSave = { updated ->
                                scope.launch {
                                    repository.upsert(updated)
                                    toastState.show(AppStrings.t("saved"), OinkToastVariant.Success)
                                    goBack()
                                }
                            },
                            onCancel = { goBack() },
                        )
                    }
                }
                composable(
                    route = Routes.Chart,
                    arguments = listOf(
                        navArgument("profileId") { type = NavType.StringType },
                    ),
                ) { entry ->
                    val profileId = entry.arguments?.read { getStringOrNull("profileId") }
                    val profile = remember(profileId, profiles, justSaved) {
                        profiles.find { it.id == profileId }
                            ?: justSaved?.takeIf { it.id == profileId }
                    }
                    if (profile == null) {
                        if (loadedProfiles != null) {
                            LaunchedEffect(profileId) { goBack() }
                        }
                    } else {
                        val noteSection: @Composable () -> Unit = {
                            CaseNoteSection(
                                question = profile.divinationQuestion(),
                                note = profile.note,
                                onSaveNote = { newNote ->
                                    scope.launch {
                                        repository.upsert(
                                            profile.copy(
                                                note = newNote,
                                                updatedAt = Clock.System.now().toEpochMilliseconds(),
                                            ),
                                        )
                                        toastState.show(AppStrings.t("saved"), OinkToastVariant.Success)
                                    }
                                },
                            )
                        }
                        when (profile.caseType) {
                            CaseType.LIUYAO -> {
                                val p = remember(profile.payload) { LiuYaoPayload.decode(profile.payload) }
                                LiuYaoCaseViewer(
                                    yaoKinds = p?.yaoKinds.orEmpty(),
                                    year = p?.year ?: 0, month = p?.month ?: 0, day = p?.day ?: 0,
                                    hour = p?.hour ?: 0, minute = p?.minute ?: 0,
                                    topic = p?.topic ?: "NONE", sub = p?.sub.orEmpty(),
                                    guaZhu = p?.guaZhu.orEmpty(), gender = p?.gender ?: "男",
                                    question = p?.question ?: profile.name,
                                    note = profile.note,
                                    onBack = { goBack() },
                                    onEdit = { navController.navigate(Routes.caseEdit(profile.id)) },
                                    noteSection = noteSection,
                                    darkTheme = colorMode == DestinyColorMode.Dark,
                                    themeConfig = themes.pan,
                                )
                            }
                            CaseType.XIAOLIUREN -> {
                                val p = remember(profile.payload) { XiaoLiuRenPayload.decode(profile.payload) }
                                XiaoLiuRenCaseViewer(
                                    mode = p?.mode ?: "NOW", question = p?.question ?: profile.name,
                                    solarYear = p?.solarYear ?: 0, solarMonth = p?.solarMonth ?: 0,
                                    solarDay = p?.solarDay ?: 0, solarHour = p?.solarHour ?: 0,
                                    solarMinute = p?.solarMinute ?: 0,
                                    lunarMonth = p?.lunarMonth ?: 0, lunarDay = p?.lunarDay ?: 0,
                                    hourBranchIndex = p?.hourBranchIndex ?: 0,
                                    isLeapMonth = p?.isLeapMonth ?: false,
                                    countMonth = p?.countMonth ?: 0, countDay = p?.countDay ?: 0,
                                    countHour = p?.countHour ?: 0,
                                    onBack = { goBack() },
                                    onEdit = { navController.navigate(Routes.caseEdit(profile.id)) },
                                    noteSection = noteSection,
                                    darkTheme = colorMode == DestinyColorMode.Dark,
                                    themeConfig = themes.xlr,
                                )
                            }
                            CaseType.MEIHUA -> {
                                val p = remember(profile.payload) { MeiHuaPayload.decode(profile.payload) }
                                MeiHuaCaseViewer(
                                    tab = p?.tab ?: "NOW",
                                    question = p?.question ?: profile.name,
                                    lunarMonth = p?.lunarMonth ?: 1,
                                    lunarDay = p?.lunarDay ?: 1,
                                    hourBranch = p?.hourBranch ?: 1,
                                    yearBranch = p?.yearBranch ?: 1,
                                    leap = p?.leap ?: false,
                                    upperNum = p?.upperNum ?: "3",
                                    lowerNum = p?.lowerNum ?: "5",
                                    summary = p?.summary.orEmpty(),
                                    upperTrigram = p?.upperTrigram.orEmpty(),
                                    lowerTrigram = p?.lowerTrigram.orEmpty(),
                                    movingYao = p?.movingYao ?: 0,
                                    posture = p?.posture.orEmpty(),
                                    solarText = p?.solarText.orEmpty(),
                                    onBack = { goBack() },
                                    onEdit = { navController.navigate(Routes.caseEdit(profile.id)) },
                                    noteSection = noteSection,
                                    darkTheme = colorMode == DestinyColorMode.Dark,
                                    themeConfig = themes.mh,
                                )
                            }
                            CaseType.QIMEN -> {
                                val p = remember(profile.payload) { QimenPayload.decode(profile.payload) }
                                QimenCaseViewer(
                                    question = p?.question ?: profile.name,
                                    year = p?.year ?: 0,
                                    month = p?.month ?: 0,
                                    day = p?.day ?: 0,
                                    hour = p?.hour ?: 0,
                                    minute = p?.minute ?: 0,
                                    plate = p?.plate ?: "Zhuan",
                                    boundary = p?.boundary ?: "Hour23",
                                    solarText = p?.solarText.orEmpty(),
                                    pillarText = p?.pillarText.orEmpty(),
                                    yuanText = p?.yuanText.orEmpty(),
                                    dunText = p?.dunText.orEmpty(),
                                    onBack = { goBack() },
                                    onEdit = { navController.navigate(Routes.caseEdit(profile.id)) },
                                    noteSection = noteSection,
                                    darkTheme = colorMode == DestinyColorMode.Dark,
                                )
                            }
                            else -> ChartPagerScreen(
                                profile = profile,
                                repository = repository,
                                onBack = { goBack() },
                                backdrop = dockBackdrop,
                                wideLayout = wideLayout,
                                colorMode = colorMode,
                                onColorModeChange = ::setColorMode,
                                onSaveQizhengPanZhi = { panZhi ->
                                    scope.launch {
                                        repository.upsert(profile.copy(qizhengPanZhi = panZhi))
                                    }
                                },
                                onEditProfile = { navController.navigate(Routes.edit(profile.id)) },
                            )
                        }
                    }
                }
                composable(
                    route = Routes.CaseEdit,
                    arguments = listOf(
                        navArgument("profileId") { type = NavType.StringType },
                    ),
                ) { entry ->
                    val profileId = entry.arguments?.read { getStringOrNull("profileId") }
                    val profile = remember(profileId, profiles, justSaved) {
                        profiles.find { it.id == profileId }
                            ?: justSaved?.takeIf { it.id == profileId }
                    }
                    if (profile == null) {
                        LaunchedEffect(profileId) { goBack() }
                    } else {
                        CaseEditScreen(
                            profile = profile,
                            question = profile.divinationQuestion(),
                            onBack = { goBack() },
                            onSave = { name, question, note ->
                                scope.launch {
                                    repository.upsert(
                                        profile.copy(
                                            name = name,
                                            note = note,
                                            payload = withQuestion(profile, question),
                                            updatedAt = Clock.System.now().toEpochMilliseconds(),
                                        ),
                                    )
                                    toastState.show(AppStrings.t("saved"), OinkToastVariant.Success)
                                    goBack()
                                }
                            },
                        )
                    }
                }
            }
            NativeTitleBar(colorMode)
            ThemeRevealOverlay(
                oldColor = oldThemePage,
                origin = revealOrigin,
                toDark = revealToDark,
                progress = revealProgress.value,
            )
            if (showDock) {
                GlassDock(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    backdrop = dockBackdrop,
                    items = dockItems,
                    current = currentRoute,
                    wideLayout = wideLayout,
                    onSelect = { route ->
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                popUpTo(Routes.Features)
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }
            if (showDock) {
                DraggableAddFab(
                    savedOffset = fabOffset,
                    onOffsetChange = ::saveFabOffset,
                    onClick = { navController.navigate(Routes.Add) },
                    bottomInset = GlassDockContentInset,
                )
            }
            OinkToastHost(state = toastState, modifier = Modifier.fillMaxSize())
            if (aboutOpen.value) AboutDialog(onClose = { aboutOpen.value = false })
            }
        }
        }
    }
}

/** 构建数据库实例（可能抛出 Room 的 schema 不兼容异常）。由各平台 actual 实现。 */
expect fun createProfileRepository(): ProfileRepository

/** 删除旧数据库文件与本地批注图片目录，用于 schema 不兼容时由用户确认后重建。 */
expect fun deleteAppData()

/** 退出应用；Web 端无进程可退时为 no-op。 */
expect fun exitApp()

@Composable
expect fun rememberProfileRepository(): ProfileRepository
