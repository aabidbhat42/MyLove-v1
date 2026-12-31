package com.example.myloveapp.cycle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Preview(name = "Empty cycle ring", showBackground = true)
@Composable
private fun EmptyCycleRingPreview() {
    CycleRing(
        CyclePrediction(null, null, null, null, false, null, null),
        CyclePalette.of(false)
    )
}

@Composable
fun cycleColors(): CycleColors {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return CyclePalette.of(dark)
}

@Composable
fun CycleNav(selected: CycleSection, colors: CycleColors, onSelect: (CycleSection) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CycleSection.entries.toList().chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { section ->
                    val on = section == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (on) colors.rose else colors.card)
                            .clickable { onSelect(section) }
                            .semantics { contentDescription = "${section.navLabel()}${if (on) ", selected" else ""}" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            section.navLabel(),
                            color = if (on) colors.onRose else colors.ink,
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SoftCard(colors: CycleColors, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.card),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}

@Composable
fun InfoCard(title: String, body: String, colors: CycleColors) {
    SoftCard(colors) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = colors.plum)
        Text(body, color = colors.ink)
    }
}

@Composable
fun StatTile(label: String, value: String, colors: CycleColors, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(colors.blush)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics { contentDescription = "$label $value" },
        horizontalAlignment = Alignment.Start
    ) {
        Text(value, color = colors.plum, style = MaterialTheme.typography.titleMedium)
        Text(label, color = colors.muted, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun CycleRing(prediction: CyclePrediction, colors: CycleColors) {
    val day = prediction.currentCycleDay
    val median = prediction.medianCycleLength
    val description = buildString {
        if (day != null && median != null) append("Cycle day $day of a $median day median. ")
        else append("No cycle day is shown. ")
        append(prediction.phaseLabel ?: "Phase is not estimated.")
    }
    Box(Modifier.size(196.dp).semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawArc(
                color = colors.blush,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(14.dp.toPx(), cap = StrokeCap.Round)
            )
            if (median != null && day != null && median > 0) {
                val sweep = (day.toFloat() / median.toFloat()).coerceIn(0f, 1.15f) * 360f
                drawArc(
                    color = if (prediction.isOnPeriod) colors.coral else colors.rose,
                    startAngle = -90f,
                    sweepAngle = sweep.coerceAtMost(360f),
                    useCenter = false,
                    style = Stroke(14.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (day != null) "Day $day" else "No day",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.plum
            )
            Text(
                prediction.phaseLabel ?: "Not estimated",
                color = colors.muted,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 28.dp)
            )
        }
    }
}

@Composable
fun CycleLegend(colors: CycleColors) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LegendRow(colors.coral, "Recorded period", colors)
        LegendRow(colors.blush, "Estimated period", colors)
        LegendRow(colors.lavender, "Spotting", colors)
        LegendRow(colors.sage, "Fertile estimate", colors)
        LegendRow(colors.plum, "Estimated ovulation", colors)
        Text("A small dot means a symptom or check-in was saved. Estimates are not records.", color = colors.muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun LegendRow(swatch: Color, label: String, colors: CycleColors) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(swatch))
        Text(label, color = colors.ink, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun CycleBarChart(values: List<ChartBar>, colors: CycleColors, description: String, unit: String) {
    if (values.isEmpty()) return
    var selected by remember(values) { mutableStateOf<Int?>(null) }
    val spoken = values.joinToString { "${it.label}, ${it.value} $unit" }
    val max = (values.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(132.dp)
            .semantics { contentDescription = "$description. $spoken" }
            .pointerInput(values) {
                detectTapGestures { offset ->
                    val count = values.size
                    val gap = 8.dp.toPx()
                    val bar = ((size.width - gap * (count - 1).coerceAtLeast(0)) / count).coerceAtLeast(4f)
                    val index = (offset.x / (bar + gap)).toInt()
                    if (index in values.indices) selected = index
                }
            }
    ) {
        val gap = 8.dp.toPx()
        val bar = ((size.width - gap * (values.size - 1).coerceAtLeast(0)) / values.size).coerceAtLeast(4f)
        values.forEachIndexed { index, item ->
            val height = (size.height * item.value / max).coerceAtLeast(4.dp.toPx())
            drawRoundRect(
                color = if (item.included) colors.rose else colors.lavender,
                topLeft = Offset(index * (bar + gap), size.height - height),
                size = Size(bar, height),
                cornerRadius = CornerRadius(8.dp.toPx())
            )
        }
    }
    val focus = selected?.let { values.getOrNull(it) }
    Text(
        focus?.let { "${it.label}: ${it.value} $unit" } ?: "Tap a bar to read its value.",
        color = colors.ink,
        style = MaterialTheme.typography.bodyMedium
    )
    if (values.size <= 8) {
        Text(
            values.joinToString("  ") { it.label.take(10) },
            color = colors.muted,
            fontSize = 11.sp
        )
    }
}

@Composable
fun LoggedLines(lines: List<Pair<String, String>>, colors: CycleColors, empty: String) {
    if (lines.isEmpty()) {
        Text(empty, color = colors.muted)
    } else {
        lines.forEach { (label, value) ->
            Text("$label  $value", color = colors.ink)
        }
    }
}
