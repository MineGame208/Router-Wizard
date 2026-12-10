package com.routerwizard.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.routerwizard.app.R
import com.routerwizard.app.i18n.t

@Composable
fun PlacementScreen(onBack: () -> Unit) {
    val s = t
    val accents = appAccents()
    var area by remember { mutableIntStateOf(1) }
    var walls by remember { mutableIntStateOf(1) }
    // Позиция роутера в долях 0..1 от схемы квартиры.
    var routerX by remember { mutableFloatStateOf(0.5f) }
    var routerY by remember { mutableFloatStateOf(0.5f) }

    // Радиус покрытия (условные единицы) зависит от площади и стен.
    val radiusUnits = when (walls) {
        0 -> 0.95f
        1 -> 0.78f
        else -> 0.6f
    } * when (area) {
        0 -> 1.0f
        1 -> 0.9f
        else -> 0.78f
    }

    // Оценка покрытия: центр квартиры лучше, углы хуже.
    val cornerPenalty = ((routerX - 0.5f).let { it * it } + (routerY - 0.5f).let { it * it }) * 2f
    val coverage = (radiusUnits - cornerPenalty).coerceIn(0.2f, 1f)

    val (verdictText, verdictColor) = when {
        coverage >= 0.72f -> s.placementMeshNoShort to accents.good
        coverage >= 0.5f -> s.placementMeshMaybeShort to accents.warn
        else -> s.placementMeshYesShort to accents.warn
    }

    Scaffold(topBar = { AppTopBar(s.placementTitle, onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    s.placementIntro,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Схема квартиры с тепловой картой.
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            s.placementPosition,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            s.placementDragHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        ApartmentHeatmap(
                            routerX = routerX,
                            routerY = routerY,
                            radius = radiusUnits,
                            onMove = { x, y ->
                                routerX = x.coerceIn(0.08f, 0.92f)
                                routerY = y.coerceIn(0.08f, 0.92f)
                            },
                        )
                        Spacer(Modifier.height(12.dp))
                        LegendRow(s, accents)
                    }
                }
            }

            // Параметры — крупные чипы.
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(s.placementArea, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SegmentOption(
                                Modifier.weight(1f),
                                selected = area == 0,
                                label = s.placementAreaSmall,
                                accent = accents.network,
                                onClick = { area = 0 },
                            )
                            SegmentOption(
                                Modifier.weight(1f),
                                selected = area == 1,
                                label = s.placementAreaMedium,
                                accent = accents.network,
                                onClick = { area = 1 },
                            )
                            SegmentOption(
                                Modifier.weight(1f),
                                selected = area == 2,
                                label = s.placementAreaLarge,
                                accent = accents.network,
                                onClick = { area = 2 },
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                        Text(s.placementWalls, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SegmentOption(
                                Modifier.weight(1f),
                                selected = walls == 0,
                                label = s.placementWallsThin,
                                accent = accents.network,
                                onClick = { walls = 0 },
                            )
                            SegmentOption(
                                Modifier.weight(1f),
                                selected = walls == 1,
                                label = s.placementWallsNormal,
                                accent = accents.network,
                                onClick = { walls = 1 },
                            )
                            SegmentOption(
                                Modifier.weight(1f),
                                selected = walls == 2,
                                label = s.placementWallsThick,
                                accent = accents.network,
                                onClick = { walls = 2 },
                            )
                        }
                    }
                }
            }

            // Итоговая рекомендация.
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = verdictColor.copy(alpha = 0.10f)),
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(verdictColor.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (coverage >= 0.5f) "✓" else "!",
                                color = verdictColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(s.placementResult, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(verdictText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = verdictColor)
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        BulletPoint(s.placementTipCenter)
                        BulletPoint(s.placementTipHigh)
                        BulletPoint(s.placementTip5)
                        BulletPoint(s.placementTipMhz)
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentOption(
    modifier: Modifier,
    selected: Boolean,
    label: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .then(if (selected) Modifier.border(1.5.dp, accent, RoundedCornerShape(14.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
        )
    }
}

@Composable
private fun ApartmentHeatmap(
    routerX: Float,
    routerY: Float,
    radius: Float,
    onMove: (Float, Float) -> Unit,
) {
    val accents = appAccents()
    val surfaceBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val wallColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
    val good = Color(0xFF2E7D32)
    val fair = Color(0xFFF9A825)
    val poor = Color(0xFFD84315)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(20.dp))
            .background(surfaceBg)
            .pointerInput(radius) {
                detectDragGestures(
                    onDragStart = { pos ->
                        onMove(pos.x / size.width, pos.y / size.height)
                    },
                    onDrag = { change, _ ->
                        onMove(change.position.x / size.width, change.position.y / size.height)
                        change.consume()
                    },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Плавная тепловая карта: радиальный градиент от роутера.
            val center = Offset(routerX * w, routerY * h)
            val maxR = radius * w
            val brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to good.copy(alpha = 0.55f),
                    0.45f to good.copy(alpha = 0.40f),
                    0.55f to fair.copy(alpha = 0.40f),
                    0.72f to fair.copy(alpha = 0.26f),
                    0.80f to poor.copy(alpha = 0.26f),
                    1.00f to poor.copy(alpha = 0f),
                ),
                center = center,
                radius = maxR,
            )
            drawCircle(brush = brush, radius = maxR, center = center)

            // Стены квартиры (рамка) и лёгкие «комнаты».
            val inset = w * 0.06f
            drawRoundRect(
                color = wallColor,
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2, h - inset * 2),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.04f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.012f),
            )
            // Внутренняя перегородка.
            drawLine(
                color = wallColor,
                start = Offset(w * 0.55f, inset),
                end = Offset(w * 0.55f, h * 0.58f),
                strokeWidth = w * 0.008f,
            )
        }

        // Иконка роутера в позиции.
        BoxWithRouterMarker(
            fx = routerX,
            fy = routerY,
            accent = accents.network,
        )
    }
}

@Composable
private fun BoxWithRouterMarker(fx: Float, fy: Float, accent: Color) {
    androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cx = maxWidth * fx
        val cy = maxHeight * fy
        Box(
            modifier = Modifier
                .padding(start = cx - 22.dp, top = cy - 22.dp)
                .size(46.dp)
                .clip(CircleShape)
                .background(accent)
                .border(3.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_wifi),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun LegendRow(s: com.routerwizard.app.i18n.Strings, accents: AppAccents) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LegendItem(Color(0xFF2E7D32), s.placementCoverGood)
        LegendItem(Color(0xFFF9A825), s.placementCoverFair)
        LegendItem(Color(0xFFD84315), s.placementCoverPoor)
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
