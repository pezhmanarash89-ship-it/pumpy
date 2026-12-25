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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.PumpYarUiState
import com.example.ui.components.PumpYarLogoIcon
import com.example.ui.theme.BrandBorderBlue
import com.example.ui.theme.BrandCardHighlight
import com.example.ui.theme.BrandCardSurface
import com.example.ui.theme.BrandMidnight
import com.example.ui.theme.BrandNavyBg
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.IndustrialYellow
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessTeal
import com.example.ui.theme.WarningContainer
import com.example.util.formatPercentFa
import com.example.util.toFa

@Composable
fun ProfileProgressScreen(
    uiState: PumpYarUiState,
    isDark: Boolean,
    onOpenLesson: (String) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenLab: () -> Unit,
    onOpenQuiz: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onResetAllProgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("بازنشانی پیشرفت") },
            text = { Text("آیا مطمئن هستید که می‌خواهید وضعیت تکمیل درس‌ها، نشان‌ها، چک‌لیست‌ها و تاریخچه آزمون‌ها پاک شوند؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetAllProgress()
                    },
                ) {
                    Text("بله، پاک شود", color = DangerCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("انصراف") }
            },
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isDark) Brush.verticalGradient(listOf(BrandMidnight, BrandNavyBg))
                else Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background)),
            )
            .testTag("profile_progress_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header + Brand progress card
        item {
            Text(
                text = "پروفایل و پیشرفت",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, if (isDark) BrandBorderBlue else MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isDark) Brush.horizontalGradient(listOf(BrandCardSurface, BrandCardHighlight))
                            else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)),
                        )
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(82.dp)) {
                        CircularProgressIndicator(
                            progress = { uiState.completionFraction },
                            modifier = Modifier.fillMaxSize(),
                            color = HydroCyan,
                            trackColor = if (isDark) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                            strokeWidth = 7.dp,
                        )
                        Text(
                            text = formatPercentFa(uiState.completionFraction),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) IndustrialYellow else ElectricBlue,
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "مهندس / بهره‌بردار پمپ‌یار",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "حالت آفلاین و ذخیره‌سازی محلی فعال است",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${uiState.completedCount.toFa()} از ${uiState.totalLessons.toFa()} درس تکمیل شده",
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricBlueBright,
                        )
                    }
                }
            }
        }

        // 3 Stat Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProfileStatTile(
                    label = "تکمیل‌شده",
                    value = uiState.completedCount.toFa(),
                    icon = Icons.Default.CheckCircle,
                    accent = SuccessTeal,
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                )
                ProfileStatTile(
                    label = "نشان‌شده",
                    value = uiState.bookmarkedCount.toFa(),
                    icon = Icons.Default.Bookmark,
                    accent = IndustrialYellow,
                    isDark = isDark,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenBookmarks),
                )
                ProfileStatTile(
                    label = "بهترین نمره",
                    value = uiState.bestQuizScore?.let { "${it.score.toFa()}/${it.totalQuestions.toFa()}" } ?: "—",
                    icon = Icons.Default.EmojiEvents,
                    accent = ElectricBlueBright,
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Quick Tools Entry Cards
        item {
            ProfileActionRow(
                title = "آزمون و ارزیابی تخصصی",
                subtitle = "۱۲ سؤال چهارگزینه‌ای با پاسخ تشریحی",
                icon = Icons.Default.Quiz,
                accent = SuccessTeal,
                isDark = isDark,
                onClick = onOpenQuiz,
                modifier = Modifier.testTag("profile_open_quiz"),
            )
        }
        item {
            ProfileActionRow(
                title = "منحنی عملکرد و محاسبات مهندسی",
                subtitle = "شبیه‌ساز پروانه، توان هیدرولیک و NPSH",
                icon = Icons.Default.Speed,
                accent = IndustrialYellow,
                isDark = isDark,
                onClick = onOpenLab,
                modifier = Modifier.testTag("profile_open_lab"),
            )
        }

        // Theme Toggle Setting
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (isDark) BrandBorderBlue else MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = if (isDark) IndustrialYellow else ElectricBlue,
                        )
                        Column {
                            Text("حالت تاریک صنعتی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (isDark) "تم سرمه‌ای و آبی نفتی فعال است" else "تم روشن صنعتی فعال است",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = isDark,
                        onCheckedChange = { onToggleDarkMode() },
                        modifier = Modifier.testTag("profile_dark_mode_switch"),
                    )
                }
            }
        }

        // Bookmarked lessons quick list
        if (uiState.bookmarkedLessons.isNotEmpty()) {
            item {
                Text(
                    text = "درس‌های نشان‌شده",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            items(uiState.bookmarkedLessons.take(4), key = { it.id }) { lesson ->
                Surface(
                    onClick = { onOpenLesson(lesson.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isDark) BrandBorderBlue else MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = IndustrialYellow, modifier = Modifier.size(18.dp))
                        Text(lesson.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = ElectricBlueBright)
                    }
                }
            }
        }

        // Quiz History
        if (uiState.quizAttempts.isNotEmpty()) {
            item {
                Text(
                    text = "سابقه آزمون‌ها",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            items(uiState.quizAttempts.take(5), key = { it.id }) { attempt ->
                val pct = attempt.score.toFloat() / attempt.totalQuestions.coerceAtLeast(1).toFloat()
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isDark) BrandBorderBlue else MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "نمره ${attempt.score.toFa()} از ${attempt.totalQuestions.toFa()}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Surface(
                            color = if (pct >= 0.65f) SuccessContainer else WarningContainer,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = formatPercentFa(pct),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (pct >= 0.65f) SuccessTeal else IndustrialYellow,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }

        // Reset Button
        item {
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_reset_progress_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.65f)),
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = DangerCrimson)
                Spacer(Modifier.width(8.dp))
                Text("بازنشانی تمام پیشرفت‌ها", color = DangerCrimson)
            }
        }

        // Brand footer
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PumpYarLogoIcon(size = 22.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "پمپ‌یار نسخه ۱.۰.۰ | کاملاً آفلاین",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isDark) BrandBorderBlue else MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isDark) BrandBorderBlue else MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF103563) else MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = if (isDark) ElectricBlueBright else ElectricBlue,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
