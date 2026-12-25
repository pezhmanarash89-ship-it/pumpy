package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.PumpCurriculumData
import com.example.data.model.PumpFamilyGroup
import com.example.data.model.PumpTypeProfile
import com.example.ui.components.PumpArtworkImage
import com.example.ui.theme.CopperTertiary
import com.example.ui.theme.SuccessTeal
import com.example.util.toFa

@Composable
fun PumpTypesScreen(
    onOpenPumpDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedGroup by remember { mutableStateOf<PumpFamilyGroup?>(null) }

    val filteredPumps = remember(selectedGroup) {
        if (selectedGroup == null) {
            PumpCurriculumData.pumpProfiles
        } else {
            PumpCurriculumData.pumpProfiles.filter { it.group == selectedGroup }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("pump_types_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "دانشنامه انواع پمپ‌ها",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "مشخصات فنی، کاربردها، مزایا و منحنی عملکرد هر خانواده",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedGroup == null,
                        onClick = { selectedGroup = null },
                        label = { Text("همه (${PumpCurriculumData.pumpProfiles.size.toFa()})") },
                        modifier = Modifier.testTag("pump_filter_all"),
                    )
                }
                items(PumpFamilyGroup.entries) { group ->
                    FilterChip(
                        selected = selectedGroup == group,
                        onClick = { selectedGroup = group },
                        label = { Text(group.titleFa) },
                        modifier = Modifier.testTag("pump_filter_${group.name.lowercase()}"),
                    )
                }
            }
        }

        items(filteredPumps, key = { it.id }) { pump ->
            PumpTypeCard(
                pump = pump,
                onClick = { onOpenPumpDetail(pump.id) },
            )
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun PumpTypeCard(
    pump: PumpTypeProfile,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("pump_card_${pump.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PumpArtworkImage(
                resId = pump.imageRes,
                contentDescription = pump.nameFa,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(16.dp)),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pump.nameFa,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                        color = if (pump.group == PumpFamilyGroup.DYNAMIC) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer
                        },
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = if (pump.group == PumpFamilyGroup.DYNAMIC) "دینامیکی" else "جابجایی مثبت",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (pump.group == PumpFamilyGroup.DYNAMIC) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    text = pump.nameEn,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = pump.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PumpSpecBadge(
                    icon = Icons.Default.VerticalAlignTop,
                    label = "حداکثر هد",
                    value = "${pump.maxHeadMeters.toInt().toFa()} m",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                PumpSpecBadge(
                    icon = Icons.Default.WaterDrop,
                    label = "حداکثر دبی",
                    value = "${pump.maxFlowM3h.toInt().toFa()} m³/h",
                    accent = CopperTertiary,
                    modifier = Modifier.weight(1f),
                )
                PumpSpecBadge(
                    icon = Icons.Default.Speed,
                    label = "راندمان",
                    value = "${pump.typicalEfficiency.toFa()}٪",
                    accent = SuccessTeal,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun PumpSpecBadge(
    icon: ImageVector,
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = accent.copy(alpha = 0.09f),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
