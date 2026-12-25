package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LessonCategory
import com.example.ui.AppTab
import com.example.ui.PumpYarUiState
import com.example.ui.components.HeroGoldenSwoosh
import com.example.ui.components.IndustrialLessonCard
import com.example.ui.components.PumpArtworkImage
import com.example.ui.components.PumpYarWordmark
import com.example.ui.theme.BrandBorderBlue
import com.example.ui.theme.BrandBorderGlow
import com.example.ui.theme.BrandCardHighlight
import com.example.ui.theme.BrandCardSurface
import com.example.ui.theme.BrandMidnight
import com.example.ui.theme.BrandNavyBg
import com.example.ui.theme.BrandPetroleum
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.IndustrialYellow
import com.example.ui.theme.SuccessTeal
import com.example.util.formatPercentFa
import com.example.util.toFa

private val homeFilterCategories = listOf(
    LessonCategory.ALL,
    LessonCategory.BASICS,
    LessonCategory.EQUIPMENT,
    LessonCategory.HYDRAULICS,
    LessonCategory.OPERATIONS,
    LessonCategory.LUBRICATION,
    LessonCategory.TROUBLESHOOTING,
)

@Composable
fun HomeScreen(
    uiState: PumpYarUiState,
    isDark: Boolean,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (LessonCategory) -> Unit,
    onToggleBookmarksOnly: () -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onOpenLab: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isDark) {
                    Brush.verticalGradient(listOf(BrandMidnight, BrandNavyBg, BrandMidnight))
                } else {
                    Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background))
                },
            )
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Full-bleed Hero Header matching reference design
        item {
            HeroShowcaseHeader(
                uiState = uiState,
                onOpenMenu = onOpenMenu,
                onOpenNotifications = onOpenNotifications,
                onStartLearning = { onOpenLesson(uiState.nextRecommendedLesson.id) },
            )
        }

        // 4 Quick Access Cards
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickAccessTile(
                    title = "منحنی عملکرد\nو محاسبات",
                    icon = Icons.Default.Speed,
                    accent = IndustrialYellow,
                    isDark = isDark,
                    onClick = onOpenLab,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_card_lab"),
                )
                QuickAccessTile(
                    title = "مطالب\nآموزشی",
                    icon = Icons.Default.MenuBook,
                    accent = ElectricBlueBright,
                    isDark = isDark,
                    onClick = { onNavigateTab(AppTab.LESSONS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_card_lessons"),
                )
                QuickAccessTile(
                    title = "عیب‌یابی\nو تعمیرات",
                    icon = Icons.Default.Build,
                    accent = HydroCyan,
                    isDark = isDark,
                    onClick = { onNavigateTab(AppTab.TROUBLESHOOT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_card_troubleshoot"),
                )
                QuickAccessTile(
                    title = "آزمون\nو ارزیابی",
                    icon = Icons.Default.Quiz,
                    accent = SuccessTeal,
                    isDark = isDark,
                    onClick = onOpenQuiz,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_card_quiz"),
                )
            }
        }

        // Pill Search Bar
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("lesson_search_input"),
                placeholder = {
                    Text(
                        text = "جستجو در آموزش‌ها، عیب‌ها و محتوا...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = if (isDark) Color.White else MaterialTheme.colorScheme.primary,
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "پاک کردن جستجو")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = if (isDark) BrandPetroleum.copy(alpha = 0.85f) else MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = if (isDark) BrandPetroleum.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                    focusedBorderColor = ElectricBlueBright,
                    unfocusedBorderColor = if (isDark) BrandBorderBlue else MaterialTheme.colorScheme.outlineVariant,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }

        // Category Filter Chips with Bookmarks Star pill
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    CategoryPillChip(
                        label = "نشان‌شده‌ها (${uiState.bookmarkedCount.toFa()})",
                        selected = uiState.showBookmarksOnly,
                        isDark = isDark,
                        leadingIcon = Icons.Default.Star,
                        iconTint = IndustrialYellow,
                        onClick = onToggleBookmarksOnly,
                        modifier = Modifier.testTag("filter_bookmarks_chip"),
                    )
                }
                items(homeFilterCategories) { category ->
                    CategoryPillChip(
                        label = category.titleFa,
                        selected = !uiState.showBookmarksOnly && uiState.selectedCategory == category,
                        isDark = isDark,
                        leadingIcon = null,
                        iconTint = ElectricBlueBright,
                        onClick = { onSelectCategory(category) },
                        modifier = Modifier.testTag("filter_category_${category.name.lowercase()}"),
                    )
                }
            }
        }

        // Section Header with industrial yellow underline
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = IndustrialYellow,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (uiState.showBookmarksOnly) "درس‌های نشان‌شده" else "دوره‌های آموزشی",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Text(
                        text = "مشاهده همه (${uiState.filteredLessons.size.toFa()})",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueBright,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateTab(AppTab.LESSONS) }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(IndustrialYellow),
                )
            }
        }

        if (uiState.filteredLessons.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isDark) BrandBorderBlue else MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            Icons.Outlined.School,
                            contentDescription = null,
                            modifier = Modifier.size(46.dp),
                            tint = ElectricBlueBright.copy(alpha = 0.7f),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("موردی با این فیلتر یافت نشد", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "عبارت جست‌وجو یا دسته‌بندی را تغییر دهید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(uiState.filteredLessons, key = { it.id }) { lesson ->
                IndustrialLessonCard(
                    lesson = lesson,
                    progress = uiState.progressByLessonId[lesson.id],
                    progressFraction = uiState.lessonProgressFraction(lesson.id),
                    isDark = isDark,
                    onClick = { onOpenLesson(lesson.id) },
                    onToggleBookmark = { onToggleBookmark(lesson.id) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun HeroShowcaseHeader(
    uiState: PumpYarUiState,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    onStartLearning: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(BrandMidnight, Color(0xFF0A2A52), BrandNavyBg)),
            ),
    ) {
        // Background pump visual
        PumpArtworkImage(
            resId = R.drawable.img_hero_pumps,
            contentDescription = stringResource(R.string.cd_hero_banner),
            modifier = Modifier
                .fillMaxWidth()
                .height(338.dp),
        )
        // Rich petroleum-navy readability scrim
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BrandMidnight.copy(alpha = 0.86f),
                            BrandMidnight.copy(alpha = 0.42f),
                            Color(0xFF061B36).copy(alpha = 0.88f),
                            BrandNavyBg,
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            // Top bar: Menu + Center PumpYar Wordmark + Notification Bell
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("home_menu_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "منوی برنامه",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }

                PumpYarWordmark(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("home_notifications_button"),
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "اعلان‌ها و نکات ایمنی",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(DangerCrimson),
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // Hero Headline with Industrial Yellow highlight
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                            append("آموزش تخصصی\nپمپ‌های ")
                        }
                        withStyle(SpanStyle(color = IndustrialYellow, fontWeight = FontWeight.Bold)) {
                            append("صنعت گاز")
                        }
                    },
                    fontSize = 25.sp,
                    lineHeight = 35.sp,
                )
                Text(
                    text = "یادگیری حرفه‌ای، همیشه همراه شما",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD9ECFF),
                )

                // Learning Progress Strip + CTA Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = onStartLearning,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricBlue,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("hero_continue_button"),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (uiState.completedCount == 0) "شروع یادگیری" else "ادامه یادگیری",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Surface(
                        color = BrandMidnight.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BrandBorderGlow.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "پیشرفت",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFD0E5FF),
                                )
                                Text(
                                    text = formatPercentFa(uiState.completionFraction),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IndustrialYellow,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { uiState.completionFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = HydroCyan,
                                trackColor = Color.White.copy(alpha = 0.16f),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // Signature golden swoosh accent along bottom edge
        HeroGoldenSwoosh(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(22.dp),
        )
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, if (isDark) BrandBorderGlow.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = if (isDark) 4.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isDark) {
                        Brush.verticalGradient(listOf(BrandCardHighlight, BrandCardSurface))
                    } else {
                        Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface))
                    },
                )
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CategoryPillChip(
    label: String,
    selected: Boolean,
    isDark: Boolean,
    leadingIcon: ImageVector?,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        selected -> ElectricBlue
        isDark -> BrandPetroleum.copy(alpha = 0.9f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        selected -> ElectricBlueBright
        isDark -> BrandBorderBlue
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val textColor = when {
        selected -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) IndustrialYellow else iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}
