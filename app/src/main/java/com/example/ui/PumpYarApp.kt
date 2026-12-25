package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.PumpYarWordmark
import com.example.ui.screens.EngineeringLabScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.LessonsScreen
import com.example.ui.screens.ProfileProgressScreen
import com.example.ui.screens.PumpDetailScreen
import com.example.ui.screens.PumpTypesScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.TroubleshootScreen
import com.example.ui.theme.BrandBorderBlue
import com.example.ui.theme.BrandCardSurface
import com.example.ui.theme.BrandMidnight
import com.example.ui.theme.BrandNavyBg
import com.example.ui.theme.BrandPetroleum
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.IndustrialYellow
import com.example.ui.theme.SafetyBannerBg
import com.example.ui.theme.SafetyBannerText
import kotlinx.coroutines.launch

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navDestinations = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    NavDestination(AppTab.LESSONS, R.string.nav_lessons, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    NavDestination(AppTab.TYPES, R.string.nav_types, Icons.Filled.Category, Icons.Outlined.Category),
    NavDestination(AppTab.TROUBLESHOOT, R.string.nav_troubleshoot, Icons.Filled.Build, Icons.Outlined.Build),
    NavDestination(AppTab.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PumpYarApp(
    uiState: PumpYarUiState,
    viewModel: PumpYarViewModel,
    isDark: Boolean,
) {
    val activeLesson = uiState.selectedLesson()
    val activePump = uiState.selectedPump()

    if (activeLesson != null) {
        val progress = uiState.progressByLessonId[activeLesson.id]
        LessonDetailScreen(
            lesson = activeLesson,
            isCompleted = progress?.isCompleted == true,
            isBookmarked = progress?.isBookmarked == true,
            onBack = viewModel::closeOverlay,
            onToggleComplete = { viewModel.toggleLessonCompleted(activeLesson.id) },
            onToggleBookmark = { viewModel.toggleLessonBookmarked(activeLesson.id) },
        )
        return
    }

    if (activePump != null) {
        PumpDetailScreen(
            pump = activePump,
            onBack = viewModel::closeOverlay,
        )
        return
    }

    if (uiState.overlay == AppOverlay.Lab) {
        OverlayToolScaffold(
            title = "منحنی عملکرد و محاسبات",
            onBack = viewModel::closeOverlay,
        ) { modifier ->
            EngineeringLabScreen(modifier = modifier)
        }
        return
    }

    if (uiState.overlay == AppOverlay.Quiz) {
        OverlayToolScaffold(
            title = "آزمون و ارزیابی تخصصی",
            onBack = viewModel::closeOverlay,
        ) { modifier ->
            QuizScreen(
                uiState = uiState,
                onSelectOption = viewModel::selectQuizOption,
                onNextQuestion = viewModel::nextQuizQuestion,
                onRestartQuiz = viewModel::restartQuiz,
                onResetAllProgress = viewModel::resetAllProgress,
                modifier = modifier,
            )
        }
        return
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showNotificationsSheet by remember { mutableStateOf(false) }

    if (showNotificationsSheet) {
        SafetyNotificationsSheet(
            isDark = isDark,
            onDismiss = { showNotificationsSheet = false },
            onOpenSafetyLesson = {
                showNotificationsSheet = false
                viewModel.openLesson("lesson_10")
            },
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = if (isDark) BrandNavyBg else MaterialTheme.colorScheme.surface,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(BrandMidnight, BrandPetroleum)))
                        .padding(vertical = 24.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PumpYarWordmark()
                }
                Spacer(Modifier.height(10.dp))
                DrawerNavItem("خانه", Icons.Default.Home, uiState.activeTab == AppTab.HOME) {
                    scope.launch { drawerState.close() }
                    viewModel.selectTab(AppTab.HOME)
                }
                DrawerNavItem("مطالب آموزشی (۱۰ درس)", Icons.Default.MenuBook, uiState.activeTab == AppTab.LESSONS) {
                    scope.launch { drawerState.close() }
                    viewModel.selectTab(AppTab.LESSONS)
                }
                DrawerNavItem("دانشنامه انواع پمپ", Icons.Default.Category, uiState.activeTab == AppTab.TYPES) {
                    scope.launch { drawerState.close() }
                    viewModel.selectTab(AppTab.TYPES)
                }
                DrawerNavItem("منحنی عملکرد و محاسبات", Icons.Default.Speed, false) {
                    scope.launch { drawerState.close() }
                    viewModel.openLab()
                }
                DrawerNavItem("آزمون و ارزیابی", Icons.Default.Quiz, false) {
                    scope.launch { drawerState.close() }
                    viewModel.openQuiz()
                }
                DrawerNavItem("درس‌های نشان‌شده", Icons.Default.Bookmark, false) {
                    scope.launch { drawerState.close() }
                    viewModel.openBookmarksFilter()
                }
                DrawerNavItem("عیب‌یابی و تعمیرات", Icons.Default.Build, uiState.activeTab == AppTab.TROUBLESHOOT) {
                    scope.launch { drawerState.close() }
                    viewModel.selectTab(AppTab.TROUBLESHOOT)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))
                DrawerNavItem(
                    label = if (isDark) "تغییر به حالت روشن" else "تغییر به حالت تاریک صنعتی",
                    icon = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                    selected = false,
                ) {
                    scope.launch { drawerState.close() }
                    viewModel.toggleDarkMode()
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "دانشنامه آفلاین پمپ‌های صنعت گاز | نسخه ۱.۰.۰",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        },
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            if (useNavRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        navDestinations.forEach { dest ->
                            val selected = uiState.activeTab == dest.tab
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("nav_rail_${dest.tab.route}"),
                            )
                        }
                    }

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        TabContentHost(
                            uiState = uiState,
                            viewModel = viewModel,
                            isDark = isDark,
                            onOpenMenu = { scope.launch { drawerState.open() } },
                            onOpenNotifications = { showNotificationsSheet = true },
                            modifier = Modifier.widthIn(max = 760.dp),
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        IndustrialBottomBar(
                            activeTab = uiState.activeTab,
                            isDark = isDark,
                            onSelectTab = viewModel::selectTab,
                        )
                    },
                ) { innerPadding ->
                    TabContentHost(
                        uiState = uiState,
                        viewModel = viewModel,
                        isDark = isDark,
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onOpenNotifications = { showNotificationsSheet = true },
                        modifier = Modifier
                            .padding(bottom = innerPadding.calculateBottomPadding())
                            .let { mod ->
                                if (uiState.activeTab == AppTab.HOME) mod
                                else mod.statusBarsPadding()
                            },
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null) },
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = ElectricBlue.copy(alpha = 0.2f),
            selectedIconColor = ElectricBlueBright,
            selectedTextColor = ElectricBlueBright,
        ),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
    )
}

/**
 * Sleek custom industrial bottom navigation bar matching the reference mockup
 * with electric-blue active pill highlight and full navigationBars inset handling.
 */
@Composable
private fun IndustrialBottomBar(
    activeTab: AppTab,
    isDark: Boolean,
    onSelectTab: (AppTab) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (isDark) BrandMidnight else MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) BrandBorderBlue.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navDestinations.forEach { dest ->
                val selected = activeTab == dest.tab
                val label = stringResource(dest.labelRes)
                val bgBrush = if (selected) {
                    Brush.verticalGradient(listOf(ElectricBlueBright, ElectricBlue))
                } else {
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgBrush)
                        .clickable { onSelectTab(dest.tab) }
                        .testTag("nav_bar_${dest.tab.route}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = label,
                            tint = when {
                                selected -> Color.White
                                isDark -> Color(0xFFB5CBE6)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                selected -> Color.White
                                isDark -> Color(0xFFB5CBE6)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OverlayToolScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable (Modifier) -> Unit,
) {
    BackHandler(onBack = onBack)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("overlay_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SafetyNotificationsSheet(
    isDark: Boolean,
    onDismiss: () -> Unit,
    onOpenSafetyLesson: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) BrandCardSurface else MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = IndustrialYellow)
                Text(
                    text = "یادآورهای ایمنی و نگهداری",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            SafetyAlertItem(
                title = "ایمنی پیش از تعمیرات (LOTO)",
                body = "پیش از باز کردن هر پمپ در تأسیسات گاز، مجوز کار، ایزولاسیون انرژی و تخلیه کامل فشار را تأیید کنید.",
                isDark = isDark,
            )
            SafetyAlertItem(
                title = "پایش کاویتاسیون در دبی بالا",
                body = "در صورت شنیدن صدای شبیه برخورد سنگ‌ریزه یا نوسان فشار مکش، فوراً حاشیه NPSHa را بررسی نمایید.",
                isDark = isDark,
            )
            SafetyAlertItem(
                title = "مراقبت از Mechanical Seal",
                body = "هرگز پمپ دارای مکانیکال سیل را حتی برای چند ثانیه بدون سیال (Dry Run) روشن نکنید.",
                isDark = isDark,
            )
            Surface(
                onClick = onOpenSafetyLesson,
                shape = RoundedCornerShape(14.dp),
                color = ElectricBlue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("مطالعه درس نگهداری پیشگیرانه و ایمنی", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SafetyAlertItem(
    title: String,
    body: String,
    isDark: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) SafetyBannerBg.copy(alpha = 0.65f) else MaterialTheme.colorScheme.tertiaryContainer,
        border = BorderStroke(1.dp, IndustrialYellow.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = if (isDark) SafetyBannerText else MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TabContentHost(
    uiState: PumpYarUiState,
    viewModel: PumpYarViewModel,
    isDark: Boolean,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Crossfade(
        targetState = uiState.activeTab,
        modifier = modifier.fillMaxSize(),
        label = "tab_crossfade",
    ) { tab ->
        when (tab) {
            AppTab.HOME -> HomeScreen(
                uiState = uiState,
                isDark = isDark,
                onOpenLesson = viewModel::openLesson,
                onToggleBookmark = viewModel::toggleLessonBookmarked,
                onSearchChange = viewModel::updateSearchQuery,
                onSelectCategory = viewModel::selectCategory,
                onToggleBookmarksOnly = viewModel::toggleBookmarksOnly,
                onNavigateTab = viewModel::selectTab,
                onOpenLab = viewModel::openLab,
                onOpenQuiz = viewModel::openQuiz,
                onOpenMenu = onOpenMenu,
                onOpenNotifications = onOpenNotifications,
            )
            AppTab.LESSONS -> LessonsScreen(
                uiState = uiState,
                isDark = isDark,
                onOpenLesson = viewModel::openLesson,
                onToggleBookmark = viewModel::toggleLessonBookmarked,
                onSearchChange = viewModel::updateSearchQuery,
                onSelectCategory = viewModel::selectCategory,
                onToggleBookmarksOnly = viewModel::toggleBookmarksOnly,
            )
            AppTab.TYPES -> PumpTypesScreen(
                onOpenPumpDetail = viewModel::openPumpDetail,
            )
            AppTab.TROUBLESHOOT -> TroubleshootScreen(
                checklistStates = uiState.checklistStates,
                onToggleChecklist = viewModel::toggleChecklistItem,
            )
            AppTab.PROFILE -> ProfileProgressScreen(
                uiState = uiState,
                isDark = isDark,
                onOpenLesson = viewModel::openLesson,
                onOpenBookmarks = viewModel::openBookmarksFilter,
                onOpenLab = viewModel::openLab,
                onOpenQuiz = viewModel::openQuiz,
                onToggleDarkMode = viewModel::toggleDarkMode,
                onResetAllProgress = viewModel::resetAllProgress,
            )
        }
    }
}
