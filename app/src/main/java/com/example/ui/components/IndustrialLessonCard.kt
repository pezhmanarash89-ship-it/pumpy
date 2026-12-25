package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LessonProgressEntity
import com.example.data.model.LessonCategory
import com.example.data.model.PumpLesson
import com.example.ui.theme.BadgeBasics
import com.example.ui.theme.BadgeEquipment
import com.example.ui.theme.BadgeHydraulics
import com.example.ui.theme.BadgeLubrication
import com.example.ui.theme.BadgeMaintenance
import com.example.ui.theme.BadgeOperations
import com.example.ui.theme.BadgeSealing
import com.example.ui.theme.BadgeStructure
import com.example.ui.theme.BadgeTroubleshooting
import com.example.ui.theme.BrandBorderBlue
import com.example.ui.theme.BrandCardHighlight
import com.example.ui.theme.BrandCardSurface
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.IndustrialYellow
import com.example.ui.theme.SuccessTeal
import com.example.util.toFa

fun categoryBadgeColor(category: LessonCategory): Color = when (category) {
    LessonCategory.ALL -> BadgeBasics
    LessonCategory.BASICS -> BadgeBasics
    LessonCategory.EQUIPMENT -> BadgeEquipment
    LessonCategory.STRUCTURE -> BadgeStructure
    LessonCategory.HYDRAULICS -> BadgeHydraulics
    LessonCategory.SEALING -> BadgeSealing
    LessonCategory.LUBRICATION -> BadgeLubrication
    LessonCategory.OPERATIONS -> BadgeOperations
    LessonCategory.TROUBLESHOOTING -> BadgeTroubleshooting
    LessonCategory.MAINTENANCE -> BadgeMaintenance
}

@Composable
fun IndustrialLessonCard(
    lesson: PumpLesson,
    progress: LessonProgressEntity?,
    progressFraction: Float,
    isDark: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDone = progress?.isCompleted == true
    val isBookmarked = progress?.isBookmarked == true
    val badgeColor = categoryBadgeColor(lesson.category)

    val borderColor = if (isDark) BrandBorderBlue.copy(alpha = 0.72f) else MaterialTheme.colorScheme.outlineVariant
    val cardBrush = if (isDark) {
        Brush.horizontalGradient(listOf(BrandCardSurface, BrandCardHighlight.copy(alpha = 0.86f)))
    } else {
        Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isDark) 4.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBrush)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Start (Right in RTL): Rounded cutaway thumbnail
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A2240)),
                ) {
                    PumpArtworkImage(
                        resId = lesson.imageRes,
                        contentDescription = lesson.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (isDone) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(5.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(SuccessTeal),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "تکمیل شده",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }

                // Middle: Title, summary, category badge & read duration
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag("bookmark_button_${lesson.id}"),
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isBookmarked) {
                                    stringResource(R.string.action_remove_bookmark)
                                } else {
                                    stringResource(R.string.action_bookmark)
                                },
                                tint = if (isBookmarked) IndustrialYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }

                    Text(
                        text = lesson.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = badgeColor,
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = lesson.category.titleFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "${lesson.readMinutes.toFa()} دقیقه",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // End (Left in RTL): Glowing circular chevron button
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF103563) else MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "مشاهده درس",
                        tint = if (isDark) ElectricBlueBright else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // Study progress indicator bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (isDone) SuccessTeal else ElectricBlueBright,
                    trackColor = if (isDark) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                )
                Text(
                    text = when {
                        isDone -> "تکمیل شده"
                        progressFraction > 0f -> "در حال مطالعه"
                        else -> "شروع نشده"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDone) SuccessTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
