package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.AnimatedImpellerCanvas
import com.example.ui.components.NpshGaugeCanvas
import com.example.ui.components.PumpCurveCanvas
import com.example.ui.theme.CopperTertiary
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessTeal
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.util.toFa
import kotlin.math.pow

@Composable
fun EngineeringLabScreen(
    modifier: Modifier = Modifier,
) {
    var selectedTool by remember { mutableIntStateOf(0) }
    val toolTitles = listOf("شبیه‌ساز", "محاسبه‌گر توان", "کاویتاسیون")

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("engineering_lab_screen"),
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "آزمایشگاه و محاسبات مهندسی",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "شبیه‌سازی دور موتور، محاسبه توان شفت و بررسی خطر کاویتاسیون",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTool,
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            toolTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTool == index,
                    onClick = { selectedTool = index },
                    text = {
                        Text(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    modifier = Modifier.testTag("lab_tab_$index"),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (selectedTool) {
                0 -> item { AffinitySimulatorSection() }
                1 -> item { PowerCalculatorSection() }
                else -> item { NpshCalculatorSection() }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun AffinitySimulatorSection() {
    var rpmRatio by remember { mutableFloatStateOf(1.0f) }
    var flowFraction by remember { mutableFloatStateOf(0.58f) }

    val baseRpm = 1450f
    val currentRpm = (baseRpm * rpmRatio).toInt()
    val baseFlow = 80f
    val baseHead = 45f
    val basePower = 12.5f

    val newFlow = baseFlow * rpmRatio
    val newHead = baseHead * rpmRatio.pow(2)
    val newPower = basePower * rpmRatio.pow(3)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Live Impeller Animation Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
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
                        text = "شبیه‌ساز چرخش پروانه",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = "${currentRpm.toFa()} RPM",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                AnimatedImpellerCanvas(
                    rpmRatio = rpmRatio,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(185.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                )
                Text(
                    text = "تغییر دور الکتروموتور (اینورتر VFD): ${(rpmRatio * 100).toInt().toFa()}٪ دور نامی",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = rpmRatio,
                    onValueChange = { rpmRatio = it },
                    valueRange = 0.5f..1.25f,
                    modifier = Modifier.testTag("rpm_slider"),
                )
            }
        }

        // Affinity Law Results
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AffinityMetricTile(
                title = "دبی (Q ∝ N)",
                value = "${newFlow.toFa(1)}",
                unit = "m³/h",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            AffinityMetricTile(
                title = "هد (H ∝ N²)",
                value = "${newHead.toFa(1)}",
                unit = "m",
                accent = CopperTertiary,
                modifier = Modifier.weight(1f),
            )
            AffinityMetricTile(
                title = "توان (P ∝ N³)",
                value = "${newPower.toFa(1)}",
                unit = "kW",
                accent = SuccessTeal,
                modifier = Modifier.weight(1f),
            )
        }

        // Live Shifted H-Q Curve
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "جابجایی منحنی H-Q با تغییر دور",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "خط‌چین خاکستری منحنی نامی (۱۰۰٪ دور) و منحنی آبی وضعیت فعلی است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PumpCurveCanvas(
                    shutoffHead = 60f,
                    ratedFlow = baseFlow,
                    ratedHead = baseHead,
                    rpmRatio = rpmRatio,
                    operatingFlowFraction = flowFraction,
                )
                Text(
                    text = "جابجایی نقطه کار روی منحنی",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = flowFraction,
                    onValueChange = { flowFraction = it },
                    valueRange = 0.1f..0.95f,
                    modifier = Modifier.testTag("sim_flow_slider"),
                )
            }
        }
    }
}

@Composable
private fun AffinityMetricTile(
    title: String,
    value: String,
    unit: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.10f),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PowerCalculatorSection() {
    var flowText by remember { mutableStateOf("60") }
    var headText by remember { mutableStateOf("40") }
    var densityText by remember { mutableStateOf("1000") }
    var efficiencyText by remember { mutableStateOf("75") }

    val flow = flowText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val head = headText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val density = densityText.toDoubleOrNull()?.coerceAtLeast(100.0) ?: 1000.0
    val eff = (efficiencyText.toDoubleOrNull() ?: 75.0).coerceIn(1.0, 100.0) / 100.0

    val hydraulicKw = (density * 9.81 * flow * head) / 3_600_000.0
    val shaftKw = hydraulicKw / eff
    val recommendedMotorKw = shaftKw * 1.15
    val shaftHp = shaftKw * 1.34102

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "ورودی‌های محاسبه توان پمپ",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumericInputField(
                        label = "دبی (m³/h)",
                        value = flowText,
                        onValueChange = { flowText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_flow_input"),
                    )
                    NumericInputField(
                        label = "هد کل (m)",
                        value = headText,
                        onValueChange = { headText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_head_input"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumericInputField(
                        label = "چگالی (kg/m³)",
                        value = densityText,
                        onValueChange = { densityText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_density_input"),
                    )
                    NumericInputField(
                        label = "راندمان پمپ (٪)",
                        value = efficiencyText,
                        onValueChange = { efficiencyText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_efficiency_input"),
                    )
                }
            }
        }

        // Result Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "نتایج محاسبه هیدرولیکی",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }

                ResultRow("توان هیدرولیکی خالص:", "${hydraulicKw.toFa(2)} کیلووات (kW)")
                ResultRow("توان روی محور (Shaft Power):", "${shaftKw.toFa(2)} kW  (${shaftHp.toFa(2)} HP)")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "توان پیشنهادی الکتروموتور (+۱۵٪)",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = "${recommendedMotorKw.toFa(2)} kW",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NpshCalculatorSection() {
    var atmHeadText by remember { mutableStateOf("10.1") }
    var staticHeadText by remember { mutableStateOf("2.0") }
    var frictionText by remember { mutableStateOf("1.2") }
    var vaporText by remember { mutableStateOf("0.24") }
    var npshrText by remember { mutableStateOf("3.5") }

    val atmHead = atmHeadText.toFloatOrNull() ?: 10.1f
    val staticHead = staticHeadText.toFloatOrNull() ?: 0f // positive = flooded suction, negative = suction lift
    val friction = (frictionText.toFloatOrNull() ?: 0f).coerceAtLeast(0f)
    val vapor = (vaporText.toFloatOrNull() ?: 0.24f).coerceAtLeast(0f)
    val npshr = (npshrText.toFloatOrNull() ?: 3.5f).coerceAtLeast(0.1f)

    val npsha = (atmHead + staticHead - friction - vapor)
    val margin = npsha - npshr

    val (statusTitle, statusBody, statusColor, statusBg, statusIcon) = when {
        margin >= 1.0f -> StatusTuple(
            "وضعیت کاملاً ایمن",
            "حاشیه اطمینان مناسب است (${margin.toFa(2)} متر). خطر کاویتاسیون وجود ندارد.",
            SuccessTeal,
            SuccessContainer,
            Icons.Default.CheckCircle,
        )
        margin >= 0.0f -> StatusTuple(
            "حاشیه امن ضعیف (هشدار)",
            "اختلاف فقط ${margin.toFa(2)} متر است. در افزایش دما یا دبی احتمال کاویتاسیون وجود دارد.",
            WarningAmber,
            WarningContainer,
            Icons.Default.Warning,
        )
        else -> StatusTuple(
            "خطر قطعی کاویتاسیون!",
            "کمبود هد مکش (${margin.toFa(2)} متر). فوراً خط مکش را کوتاه، پهن‌تر یا ارتفاع مخزن را زیاد کنید.",
            DangerCrimson,
            DangerContainer,
            Icons.Default.Error,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "سنجش ایمنی کاویتاسیون (NPSHa در برابر NPSHr)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.fillMaxWidth()) {
                    NpshGaugeCanvas(npsha = npsha.coerceAtLeast(0f), npshr = npshr)
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 12.dp)) {
                        Text(
                            text = "${npsha.toFa(2)} m",
                            style = MaterialTheme.typography.headlineMedium,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "NPSHa موجود (حداقل: ${npshr.toFa(1)} m)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = statusBg.copy(alpha = 0.78f),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(28.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(statusTitle, style = MaterialTheme.typography.titleSmall, color = statusColor, fontWeight = FontWeight.Bold)
                            Text(statusBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "پارامترهای سیستم مکش (بر حسب متر)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumericInputField("فشار اتمسفر/مخزن", atmHeadText, { atmHeadText = it }, Modifier.weight(1f))
                    NumericInputField("هد استاتیک (±)", staticHeadText, { staticHeadText = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumericInputField("افت اصطکاک مکش", frictionText, { frictionText = it }, Modifier.weight(1f))
                    NumericInputField("فشار بخار سیال", vaporText, { vaporText = it }, Modifier.weight(1f))
                }
                NumericInputField("NPSHr پمپ (از کاتالوگ)", npshrText, { npshrText = it }, Modifier.fillMaxWidth())
                Text(
                    text = "راهنما: اگر مخزن مکش بالاتر از پمپ است هد استاتیک را مثبت (+) و اگر پایین‌تر است منفی (-) وارد کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private data class StatusTuple(
    val title: String,
    val body: String,
    val color: androidx.compose.ui.graphics.Color,
    val bg: androidx.compose.ui.graphics.Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

@Composable
private fun NumericInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { text ->
            val filtered = text.filter { it.isDigit() || it == '.' || it == '-' }
            onValueChange(filtered)
        },
        label = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier,
    )
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(text = value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}
