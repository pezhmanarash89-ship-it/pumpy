package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LessonCategory
import com.example.ui.PumpYarUiState
import com.example.ui.components.IndustrialLessonCard
import com.example.ui.theme.BrandBorderBlue
import com.example.ui.theme.BrandCardHighlight
import com.example.ui.theme.BrandCardSurface
import com.example.ui.theme.BrandMidnight
import com.example.ui.theme.BrandNavyBg
import com.example.ui.theme.BrandPetroleum
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.IndustrialYellow
import com.example.util.formatPercentFa
import com.example.util.toFa

@Composable
fun LessonsScreen(
    uiState: PumpYarUiState,
    isDark: Boolean,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (LessonCategory) -> Unit,
    onToggleBookmarksOnly: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isDark) Brush.verticalGradient(listOf(BrandMidnight, BrandNavyBg))
                else Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background)),
            )
            .testTag("lessons_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "سرفصل‌های آموزشی",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, if (isDark) BrandBorderBlue else MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                if (isDark) Brush.horizontalGradient(listOf(BrandCardSurface, BrandCardHighlight))
                                else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)),
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${uiState.completedCount.toFa()} از ${uiState.totalLessons.toFa()} درس تکمیل شده",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = formatPercentFa(uiState.completionFraction),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) IndustrialYellow else ElectricBlue,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { uiState.completionFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = HydroCyan,
                            trackColor = if (isDark) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lessons_search_input"),
                placeholder = { Text("جستجو در عنوان و متن درس‌ها...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "پاک کردن")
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
                ),
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = uiState.showBookmarksOnly,
                        onClick = onToggleBookmarksOnly,
                        label = { Text("نشان‌شده‌ها (${uiState.bookmarkedCount.toFa()})") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (uiState.showBookmarksOnly) Icons.Default.Star else Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = IndustrialYellow,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
                items(LessonCategory.entries) { category ->
                    FilterChip(
                        selected = !uiState.showBookmarksOnly && uiState.selectedCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category.titleFa) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }

        if (uiState.filteredLessons.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.School, contentDescription = null, modifier = Modifier.size(48.dp), tint = ElectricBlueBright)
                        Spacer(Modifier.height(8.dp))
                        Text("درسی با این فیلتر پیدا نشد", style = MaterialTheme.typography.titleMedium)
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
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
