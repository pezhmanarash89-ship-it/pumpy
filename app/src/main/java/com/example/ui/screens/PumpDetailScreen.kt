package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PumpFamilyGroup
import com.example.data.model.PumpTypeProfile
import com.example.ui.components.PumpArtworkImage
import com.example.ui.components.PumpCurveCanvas
import com.example.ui.theme.CopperTertiary
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.SuccessTeal
import com.example.util.toFa

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PumpDetailScreen(
    pump: PumpTypeProfile,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var operatingFraction by remember(pump.id) { mutableFloatStateOf(0.62f) }
    val isPD = pump.group == PumpFamilyGroup.POSITIVE_DISPLACEMENT
    val maxActiveQ = pump.curveRatedFlow * 1.48f
    val currentFlow = (maxActiveQ * operatingFraction).coerceAtLeast(1f)
    val currentHead = if (isPD) {
        (pump.curveShutoffHead - (currentFlow / pump.curveRatedFlow) * 3.5f).coerceAtLeast(0f)
    } else {
        val coeff = (pump.curveShutoffHead - pump.curveRatedHead) / (pump.curveRatedFlow * pump.curveRatedFlow)
        (pump.curveShutoffHead - coeff * currentFlow * currentFlow).coerceAtLeast(0f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pump.nameFa, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("pump_detail_back_button"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("pump_detail_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                PumpArtworkImage(
                    resId = pump.imageRes,
                    contentDescription = pump.nameFa,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(22.dp)),
                )
            }

            item {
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

            // Working Principle
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "نحوه عملکرد",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = pump.workingPrinciple,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = "ویسکوزیته مجاز سیال: ${pump.viscosityRange}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Interactive H-Q Curve
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "منحنی عملکرد (H-Q)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "سبز: BEP | نارنجی: نقطه کار",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        PumpCurveCanvas(
                            shutoffHead = pump.curveShutoffHead,
                            ratedFlow = pump.curveRatedFlow,
                            ratedHead = pump.curveRatedHead,
                            rpmRatio = 1f,
                            operatingFlowFraction = operatingFraction,
                            isPositiveDisplacement = isPD,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            Text(
                                text = "دبی: ${currentFlow.toFa(1)} m³/h",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "هد: ${currentHead.toFa(1)} m",
                                style = MaterialTheme.typography.labelLarge,
                                color = CopperTertiary,
                            )
                        }
                        Slider(
                            value = operatingFraction,
                            onValueChange = { operatingFraction = it },
                            valueRange = 0.08f..0.95f,
                            modifier = Modifier.testTag("pump_curve_slider"),
                        )
                    }
                }
            }

            // Key Components
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "اجزای کلیدی",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pump.keyComponents.forEach { part ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(
                                        text = part,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pros & Cons
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("مزایا", style = MaterialTheme.typography.titleMedium, color = SuccessTeal)
                        pump.pros.forEach { pro ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.AddCircle, contentDescription = null, tint = SuccessTeal, modifier = Modifier.size(18.dp))
                                Text(pro, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("محدودیت‌ها", style = MaterialTheme.typography.titleMedium, color = DangerCrimson)
                        pump.cons.forEach { con ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.RemoveCircle, contentDescription = null, tint = DangerCrimson, modifier = Modifier.size(18.dp))
                                Text(con, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Applications
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("کاربردهای رایج", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        pump.applications.forEach { app ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                                Text(app, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
