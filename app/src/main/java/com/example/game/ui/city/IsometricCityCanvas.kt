package com.example.game.ui.city

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import com.example.game.model.BusinessRuntime
import com.example.game.model.DistrictId
import com.example.game.model.ExpansionPlotId
import com.example.game.model.FloatingPopup
import com.example.ui.theme.SkylinePalette
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val TILE_HALF_W = 46f
private const val TILE_HALF_H = 23f
private const val GRID_SIZE = 9

private data class CoinBurst(
    val id: Long,
    val gx: Float,
    val gy: Float,
    val createdAtMs: Long,
    val angle: Float,
    val speed: Float,
    val color: Color
)

@Composable
fun IsometricCityCanvas(
    businesses: List<BusinessRuntime>,
    unlockedDistricts: Set<DistrictId>,
    ownedExpansions: Set<ExpansionPlotId> = emptySet(),
    popups: List<FloatingPopup>,
    palette: SkylinePalette,
    isTr: Boolean,
    ecoMode: Boolean,
    lastTappedPulse: Pair<String, Long>?,
    focusDistrictRequest: Pair<DistrictId, Long>?,
    resetCameraToken: Long,
    onBusinessTap: (String) -> Unit,
    onLockedDistrictTap: (DistrictId) -> Unit,
    modifier: Modifier = Modifier
) {
    var animTime by remember { mutableFloatStateOf(0f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(-52f) }
    var zoom by remember { mutableFloatStateOf(1.22f) }
    val coinBursts = remember { mutableStateListOf<CoinBurst>() }
    var burstSeq by remember { mutableStateOf(1L) }

    // Continuous 60fps-targeted animation clock (throttled cleanly in ecoMode)
    LaunchedEffect(ecoMode) {
        val startMs = withFrameMillis { it }
        var lastTick = startMs
        while (true) {
            withFrameMillis { frameMs ->
                if (!ecoMode || frameMs - lastTick >= 30L) {
                    animTime = (frameMs - startMs) / 1000f
                    lastTick = frameMs
                }
            }
        }
    }

    // Spawn golden coin arc particles whenever player taps a building
    LaunchedEffect(lastTappedPulse?.second) {
        val pulse = lastTappedPulse ?: return@LaunchedEffect
        val biz = businesses.firstOrNull { it.def.id == pulse.first } ?: return@LaunchedEffect
        if (!ecoMode) {
            val now = System.currentTimeMillis()
            val maxBurst = if (coinBursts.size > 30) 2 else 6
            for (i in 0 until maxBurst) {
                coinBursts.add(
                    CoinBurst(
                        id = burstSeq++,
                        gx = biz.def.gridX.toFloat(),
                        gy = biz.def.gridY.toFloat(),
                        createdAtMs = now,
                        angle = (-2.6f + i * (2.2f / maxBurst)),
                        speed = 36f + (i % 3) * 14f,
                        color = if (i % 2 == 0) Color(0xFFFBBF24) else Color(0xFF34D399)
                    )
                )
            }
            coinBursts.removeAll { now - it.createdAtMs > 850L }
        }
    }

    // Center camera onto requested district
    LaunchedEffect(focusDistrictRequest?.second) {
        focusDistrictRequest?.first?.let { district ->
            val iso = gridToIso(district.centerGx, district.centerGy)
            panX = -iso.x * zoom
            panY = -iso.y * zoom + 20f
        }
    }

    // Reset camera to Downtown hero view
    LaunchedEffect(resetCameraToken) {
        if (resetCameraToken > 0L) {
            zoom = 1.22f
            val iso = gridToIso(1.5f, 1.5f)
            panX = -iso.x * zoom
            panY = -iso.y * zoom + 15f
        }
    }

    val carColors = remember {
        listOf(
            Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF3B82F6),
            Color(0xFF10B981), Color(0xFFF8FAFC), Color(0xFFEC4899)
        )
    }

    val badgeTextPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            color = android.graphics.Color.WHITE
        }
    }
    val districtLabelPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            setShadowLayer(5f, 0f, 2f, android.graphics.Color.argb(170, 8, 18, 36))
        }
    }
    val popupTextPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            setShadowLayer(6f, 0f, 2f, android.graphics.Color.argb(185, 10, 18, 35))
        }
    }

    val parkTiles = remember {
        setOf(1 to 1, 4 to 1, 1 to 4, 4 to 4, 7 to 2, 7 to 5, 4 to 7, 3 to 7)
    }
    val lampTiles = remember {
        listOf(2.45f to 0.3f, 2.45f to 2.2f, 2.45f to 4.1f, 0.4f to 2.45f, 4.1f to 2.45f, 5.45f to 1.4f, 5.45f to 4.2f)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    val nextZoom = (zoom * gestureZoom).coerceIn(0.60f, 2.35f)
                    zoom = nextZoom
                    panX = (panX + pan.x).coerceIn(-920f * zoom, 920f * zoom)
                    panY = (panY + pan.y).coerceIn(-640f * zoom, 640f * zoom)
                }
            }
            .pointerInput(businesses, unlockedDistricts) {
                detectTapGestures { tapOffset ->
                    val originX = size.width / 2f + panX
                    val originY = size.height * 0.42f + panY

                    var bestBiz: BusinessRuntime? = null
                    var bestDist = 58f * zoom
                    for (biz in businesses) {
                        val iso = gridToIso(biz.def.gridX.toFloat(), biz.def.gridY.toFloat())
                        val sx = originX + iso.x * zoom
                        val sy = originY + iso.y * zoom - (if (biz.owned) 22f * zoom else 0f)
                        val d = hypot(tapOffset.x - sx, tapOffset.y - sy)
                        if (d < bestDist) {
                            bestDist = d
                            bestBiz = biz
                        }
                    }
                    if (bestBiz != null) {
                        if (bestBiz.def.district in unlockedDistricts) {
                            onBusinessTap(bestBiz.def.id)
                        } else {
                            onLockedDistrictTap(bestBiz.def.district)
                        }
                    }
                }
            }
    ) {
        // 1. Sky gradient + Sun/Moon + Stars + Birds + Clouds
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(palette.skyTop, palette.skyMid, palette.skyBottom)
            )
        )
        if (palette.isNight) {
            val starCount = if (ecoMode) 16 else 32
            for (i in 0 until starCount) {
                val sx = ((i * 197 + 43) % 1000) / 1000f * size.width
                val sy = ((i * 113 + 29) % 450) / 1000f * size.height
                val twinkle = 0.35f + 0.65f * ((sin(animTime * 2.2f + i) + 1f) / 2f)
                drawCircle(Color.White.copy(alpha = twinkle), radius = if (i % 5 == 0) 2.5f else 1.4f, center = Offset(sx, sy))
            }
        }
        val sunCenter = Offset(size.width * 0.80f, size.height * 0.16f)
        drawCircle(palette.sunColor.copy(alpha = 0.16f), radius = 104f, center = sunCenter)
        drawCircle(palette.sunColor.copy(alpha = 0.28f), radius = 64f, center = sunCenter)
        drawCircle(palette.sunColor.copy(alpha = 0.94f), radius = 36f, center = sunCenter)

        // Drifting stylized clouds
        val cloudCount = if (ecoMode) 2 else 4
        for (i in 0 until cloudCount) {
            val speed = 11f + i * 3.5f
            val cx = ((animTime * speed + i * 320f) % (size.width + 260f)) - 130f
            val cy = size.height * (0.09f + (i % 3) * 0.08f)
            drawCloud(Offset(cx, cy), scale = 0.68f + (i % 2) * 0.35f, color = palette.cloudColor.copy(alpha = 0.56f))
        }

        // Tiny drifting sky birds (daytime / sunset)
        if (!ecoMode && !palette.isNight) {
            for (b in 0 until 3) {
                val bx = ((animTime * (22f + b * 6f) + b * 240f) % (size.width + 120f)) - 60f
                val by = size.height * (0.14f + b * 0.055f) + sin(animTime * 4f + b) * 6f
                val wing = sin(animTime * 11f + b * 2f) * 3.5f
                drawLine(Color(0x88334155), Offset(bx - 6f, by + wing), Offset(bx, by), 1.6f)
                drawLine(Color(0x88334155), Offset(bx, by), Offset(bx + 6f, by + wing), 1.6f)
            }
        }

        val originX = size.width / 2f + panX
        val originY = size.height * 0.42f + panY

        // 2. Floating island strata plinth & turquoise canal water rim
        val topCorner = toScreen(originX, originY, -0.5f, -0.5f, zoom)
        val rightCorner = toScreen(originX, originY, GRID_SIZE - 0.5f, -0.5f, zoom)
        val bottomCorner = toScreen(originX, originY, GRID_SIZE - 0.5f, GRID_SIZE - 0.5f, zoom)
        val leftCorner = toScreen(originX, originY, -0.5f, GRID_SIZE - 0.5f, zoom)
        val plinthDepth = 40f * zoom

        val islandShadow = Path().apply {
            moveTo(topCorner.x, topCorner.y + plinthDepth + 18f * zoom)
            lineTo(rightCorner.x, rightCorner.y + plinthDepth + 24f * zoom)
            lineTo(bottomCorner.x, bottomCorner.y + plinthDepth + 34f * zoom)
            lineTo(leftCorner.x, leftCorner.y + plinthDepth + 24f * zoom)
            close()
        }
        drawPath(islandShadow, Color(0x2B061224))

        val skirtLeft = Path().apply {
            moveTo(leftCorner.x, leftCorner.y)
            lineTo(bottomCorner.x, bottomCorner.y)
            lineTo(bottomCorner.x, bottomCorner.y + plinthDepth)
            lineTo(leftCorner.x, leftCorner.y + plinthDepth)
            close()
        }
        drawPath(skirtLeft, palette.islandEdgeLight)

        val skirtRight = Path().apply {
            moveTo(rightCorner.x, rightCorner.y)
            lineTo(bottomCorner.x, bottomCorner.y)
            lineTo(bottomCorner.x, bottomCorner.y + plinthDepth)
            lineTo(rightCorner.x, rightCorner.y + plinthDepth)
            close()
        }
        drawPath(skirtRight, palette.islandEdgeDark)

        // Shimmering turquoise canal rim
        val waterBand = 13f * zoom
        val wLeft = Path().apply {
            moveTo(leftCorner.x, leftCorner.y + 4f * zoom)
            lineTo(bottomCorner.x, bottomCorner.y + 4f * zoom)
            lineTo(bottomCorner.x, bottomCorner.y + 4f * zoom + waterBand)
            lineTo(leftCorner.x, leftCorner.y + 4f * zoom + waterBand)
            close()
        }
        drawPath(wLeft, palette.waterTop.copy(alpha = 0.88f))
        val wRight = Path().apply {
            moveTo(rightCorner.x, rightCorner.y + 4f * zoom)
            lineTo(bottomCorner.x, bottomCorner.y + 4f * zoom)
            lineTo(bottomCorner.x, bottomCorner.y + 4f * zoom + waterBand)
            lineTo(rightCorner.x, rightCorner.y + 4f * zoom + waterBand)
            close()
        }
        drawPath(wRight, palette.waterSide.copy(alpha = 0.92f))

        // Tiny canal ferry boat gliding smoothly along the front water strip
        if (!ecoMode) {
            val boatT = (animTime * 0.08f) % 1f
            val bx = leftCorner.x + (bottomCorner.x - leftCorner.x) * boatT
            val by = leftCorner.y + (bottomCorner.y - leftCorner.y) * boatT + 9f * zoom + sin(animTime * 3.5f) * 1.4f * zoom
            drawIsoBox(bx, by, 7.5f * zoom, 3.6f * zoom, 3.2f * zoom, Color.White, Color(0xFFF8FAFC), Color(0xFF0284C7))
            drawCircle(Color.White.copy(alpha = 0.45f), 2.5f * zoom, Offset(bx - 10f * zoom, by + 2f * zoom))
        }

        val bizByCell = businesses.associateBy { it.def.gridX to it.def.gridY }

        // 3. Terrain tiles back-to-front with subtle avenue markings
        for (sum in 0 until (GRID_SIZE * 2 - 1)) {
            for (gx in 0 until GRID_SIZE) {
                val gy = sum - gx
                if (gy !in 0 until GRID_SIZE) continue
                val district = districtForCell(gx, gy)
                val unlocked = district != null && district in unlockedDistricts
                val center = toScreen(originX, originY, gx.toFloat(), gy.toFloat(), zoom)

                val tileColor = when {
                    district == null -> palette.waterTop.copy(alpha = 0.56f)
                    !unlocked -> Color(0xFF64748B).copy(alpha = 0.46f)
                    (gx + gy) % 2 == 0 -> district.groundTop
                    else -> district.groundAlt
                }
                drawIsoDiamond(center, TILE_HALF_W * zoom, TILE_HALF_H * zoom, tileColor, Color(0x1CFFFFFF))

                if (district != null && unlocked && (gx % 3 == 2 || gy % 3 == 2)) {
                    drawRoadEdge(center, zoom, palette, isRightEdge = (gx % 3 == 2), isFrontEdge = (gy % 3 == 2))
                }

                // Subtle moving cloud shadow on tiles
                if (!ecoMode && district != null) {
                    val cloudWave = sin((gx * 0.55f + gy * 0.42f) - animTime * 0.42f)
                    if (cloudWave > 0.74f) {
                        drawIsoDiamond(center, TILE_HALF_W * zoom, TILE_HALF_H * zoom, palette.cloudShadow, null)
                    }
                }
            }
        }

        // 4. Street lamps with warm evening glow pools
        for ((lx, ly) in lampTiles) {
            val lp = toScreen(originX, originY, lx, ly, zoom)
            drawLine(Color(0xFF334155), lp, Offset(lp.x, lp.y - 11f * zoom), strokeWidth = 1.6f * zoom)
            val bulbColor = if (palette.isNight || palette.windowGlowAlpha > 0.65f) Color(0xFFFDE047) else Color(0xFFF8FAFC)
            if (palette.isNight || palette.windowGlowAlpha > 0.65f) {
                drawCircle(Color(0xFFFDE047).copy(alpha = 0.24f), radius = 10f * zoom, center = Offset(lp.x, lp.y - 11f * zoom))
            }
            drawCircle(bulbColor, radius = 2.0f * zoom, center = Offset(lp.x, lp.y - 11f * zoom))
        }

        // 5. Animated cars & bobbing pedestrians
        drawAnimatedCars(originX, originY, zoom, animTime, carColors, palette, ecoMode)
        drawAnimatedPedestrians(originX, originY, zoom, animTime, unlockedDistricts, ecoMode)

        // 6. Buildings, parks, fountains & blueprints in strict back-to-front painter's order
        val nowMs = System.currentTimeMillis()
        for (sum in 0 until (GRID_SIZE * 2 - 1)) {
            for (gx in 0 until GRID_SIZE) {
                val gy = sum - gx
                if (gy !in 0 until GRID_SIZE) continue
                val district = districtForCell(gx, gy) ?: continue
                val unlocked = district in unlockedDistricts
                val center = toScreen(originX, originY, gx.toFloat(), gy.toFloat(), zoom)
                val biz = bizByCell[gx to gy]

                if (biz != null) {
                    if (!unlocked) {
                        drawIsoDiamond(
                            center,
                            TILE_HALF_W * 0.74f * zoom,
                            TILE_HALF_H * 0.74f * zoom,
                            Color(0x551E293B),
                            district.accent.copy(alpha = 0.58f)
                        )
                        drawLockMarker(center, zoom, district.accent)
                    } else if (!biz.owned) {
                        val pulse = 0.55f + 0.35f * sin(animTime * 2.5f + gx + gy)
                        drawIsoDiamond(
                            center,
                            TILE_HALF_W * 0.78f * zoom,
                            TILE_HALF_H * 0.78f * zoom,
                            Color(0x380EA5E9),
                            Color(0xFF38BDF8).copy(alpha = pulse)
                        )
                        drawPlusBuildMarker(center, zoom, Color(0xFF34D399))
                    } else {
                        // Tactile squash-and-stretch bounce on recent tap!
                        val tapBounce = if (lastTappedPulse?.first == biz.def.id) {
                            val age = ((nowMs - lastTappedPulse.second) / 260f).coerceIn(0f, 1f)
                            if (age < 1f) 1f + sin(age * Math.PI).toFloat() * 0.14f else 1f
                        } else 1f
                        val breathe = if (ecoMode) 1f else 1f + 0.011f * sin(animTime * 2.2f + biz.def.index)
                        drawBusinessBuilding(
                            cx = center.x,
                            baseY = center.y + 4f * zoom,
                            scale = zoom * 0.96f,
                            def = biz.def,
                            stage = biz.stage,
                            palette = palette,
                            animTime = animTime,
                            pulseScale = breathe * tapBounce,
                            lowDetail = ecoMode
                        )
                        val pillY = center.y - (35f + biz.stage * 11.5f + if (biz.def.index >= 14) 24f else 0f) * zoom
                        drawLevelBadge(
                            cx = center.x,
                            cy = pillY,
                            zoom = zoom,
                            level = biz.level,
                            hasManager = biz.assignedManagerId != null,
                            accent = biz.def.secondaryColor,
                            paint = badgeTextPaint
                        )
                    }
                } else if (ExpansionPlotId.entries.any { it.gridX == gx && it.gridY == gy } && unlocked) {
                    val plot = ExpansionPlotId.entries.first { it.gridX == gx && it.gridY == gy }
                    if (plot in ownedExpansions) {
                        drawExpansionLandmark(center, zoom, animTime, plot, palette)
                    } else {
                        val pulse = 0.30f + 0.25f * sin(animTime * 2.0f + plot.ordinal)
                        drawIsoDiamond(
                            center,
                            TILE_HALF_W * 0.62f * zoom,
                            TILE_HALF_H * 0.62f * zoom,
                            plot.accent.copy(alpha = 0.14f),
                            plot.accent.copy(alpha = pulse)
                        )
                    }
                } else if ((gx to gy) in parkTiles && unlocked) {
                    if (gx == 1 && gy == 1) {
                        drawParkFountain(center, zoom, animTime, palette)
                    } else {
                        drawParkTrees(center, zoom, animTime, palette, seed = gx * 7 + gy, lowDetail = ecoMode)
                    }
                }
            }
        }

        // 7. Subtle District Name Plaques on the map edge
        districtLabelPaint.textSize = (10.5f * zoom.coerceIn(0.75f, 1.25f)) * density
        for (district in DistrictId.entries) {
            val unlocked = district in unlockedDistricts
            val anchor = toScreen(originX, originY, district.centerGx, district.centerGy - 1.35f, zoom)
            districtLabelPaint.color = if (unlocked) {
                android.graphics.Color.argb(235, 255, 255, 255)
            } else {
                android.graphics.Color.argb(180, 203, 213, 225)
            }
            val label = (if (isTr) district.nameTr else district.nameEn).uppercase()
            drawContext.canvas.nativeCanvas.drawText(label, anchor.x, anchor.y - 16f * zoom, districtLabelPaint)
        }

        // 8. Golden Coin Arc Burst Particles
        if (!ecoMode && coinBursts.isNotEmpty()) {
            for (c in coinBursts) {
                val age = ((nowMs - c.createdAtMs) / 750f).coerceIn(0f, 1f)
                if (age >= 1f) continue
                val base = toScreen(originX, originY, c.gx, c.gy, zoom)
                val dist = c.speed * age * zoom
                val px = base.x + cos(c.angle) * dist
                val py = base.y - 24f * zoom + sin(c.angle) * dist + age * age * 44f * zoom
                drawCircle(c.color.copy(alpha = 1f - age), radius = (3.8f * (1f - age * 0.45f)) * zoom, center = Offset(px, py))
            }
        }

        // 9. Floating coin popups & level-up burst rings
        for (popup in popups) {
            val age = ((nowMs - popup.createdAtMs) / 1250f).coerceIn(0f, 1f)
            val base = toScreen(originX, originY, popup.gridX, popup.gridY, zoom)
            val rise = (46f + age * 70f) * zoom
            val alpha = ((1f - age) * 1.4f).coerceIn(0f, 1f)

            if (popup.isLevelUp) {
                drawCircle(
                    color = popup.color.copy(alpha = alpha * 0.72f),
                    radius = (18f + age * 54f) * zoom,
                    center = Offset(base.x, base.y - 16f * zoom),
                    style = Stroke(width = 4f * zoom)
                )
            }
            popupTextPaint.textSize = (if (popup.isLevelUp) 17f else 15f) * zoom.coerceIn(0.85f, 1.4f) * density
            popupTextPaint.color = android.graphics.Color.argb(
                (alpha * 255).toInt(),
                (popup.color.red * 255).toInt(),
                (popup.color.green * 255).toInt(),
                (popup.color.blue * 255).toInt()
            )
            drawContext.canvas.nativeCanvas.drawText(popup.text, base.x, base.y - rise, popupTextPaint)
        }
    }
}

private fun gridToIso(gx: Float, gy: Float): Offset {
    return Offset((gx - gy) * TILE_HALF_W, (gx + gy) * TILE_HALF_H)
}

private fun toScreen(originX: Float, originY: Float, gx: Float, gy: Float, zoom: Float): Offset {
    val iso = gridToIso(gx, gy)
    return Offset(originX + iso.x * zoom, originY + iso.y * zoom)
}

private fun districtForCell(gx: Int, gy: Int): DistrictId? = when {
    gx in 0..2 && gy in 0..2 -> DistrictId.DOWNTOWN
    gx in 3..5 && gy in 0..2 -> DistrictId.BUSINESS
    gx in 0..2 && gy in 3..5 -> DistrictId.SHOPPING
    gx in 3..5 && gy in 3..5 -> DistrictId.INDUSTRIAL
    gx in 6..8 && gy in 0..2 -> DistrictId.LUXURY
    gx in 6..8 && gy in 3..5 -> DistrictId.FINANCIAL
    gx in 3..5 && gy in 6..8 -> DistrictId.FUTURE
    else -> null
}

private fun DrawScope.drawIsoDiamond(center: Offset, halfW: Float, halfH: Float, fill: Color, stroke: Color?) {
    val path = Path().apply {
        moveTo(center.x, center.y - halfH)
        lineTo(center.x + halfW, center.y)
        lineTo(center.x, center.y + halfH)
        lineTo(center.x - halfW, center.y)
        close()
    }
    drawPath(path, fill)
    if (stroke != null) drawPath(path, stroke, style = Stroke(1.3f))
}

private fun DrawScope.drawRoadEdge(center: Offset, zoom: Float, palette: SkylinePalette, isRightEdge: Boolean, isFrontEdge: Boolean) {
    val hw = TILE_HALF_W * zoom
    val hh = TILE_HALF_H * zoom
    val roadW = 5.8f * zoom
    if (isRightEdge) {
        val a = Offset(center.x, center.y - hh)
        val b = Offset(center.x + hw, center.y)
        drawLine(palette.roadColor, a, b, strokeWidth = roadW)
        drawLine(
            palette.roadMark.copy(alpha = 0.72f),
            Offset(a.x + (b.x - a.x) * 0.22f, a.y + (b.y - a.y) * 0.22f),
            Offset(a.x + (b.x - a.x) * 0.78f, a.y + (b.y - a.y) * 0.78f),
            strokeWidth = 1.2f * zoom
        )
    }
    if (isFrontEdge) {
        val a = Offset(center.x + hw, center.y)
        val b = Offset(center.x, center.y + hh)
        drawLine(palette.roadColor, a, b, strokeWidth = roadW)
        drawLine(
            palette.roadMark.copy(alpha = 0.72f),
            Offset(a.x + (b.x - a.x) * 0.22f, a.y + (b.y - a.y) * 0.22f),
            Offset(a.x + (b.x - a.x) * 0.78f, a.y + (b.y - a.y) * 0.78f),
            strokeWidth = 1.2f * zoom
        )
    }
}

private fun DrawScope.drawAnimatedCars(
    originX: Float,
    originY: Float,
    zoom: Float,
    animTime: Float,
    colors: List<Color>,
    palette: SkylinePalette,
    ecoMode: Boolean
) {
    val carCount = if (ecoMode) 3 else 7
    for (i in 0 until carCount) {
        val t = (animTime * (0.26f + i * 0.035f) + i * 0.31f) % 1f
        val (gx, gy) = when (i % 3) {
            0 -> Pair(t * 5.4f, 2.5f)
            1 -> Pair(2.5f, t * 5.4f)
            else -> Pair(5.4f - t * 5.4f, 2.54f)
        }
        val p = toScreen(originX, originY, gx, gy, zoom)
        val carColor = colors[i % colors.size]
        drawIsoBox(p.x, p.y, 6.2f * zoom, 3.1f * zoom, 4.2f * zoom, carColor, carColor.copy(alpha = 0.85f), Color(0xFF1E293B))
        if (palette.isNight || palette.windowGlowAlpha > 0.6f) {
            drawCircle(Color(0xFFFEF08A).copy(alpha = 0.72f), radius = 3.6f * zoom, center = Offset(p.x + 4f * zoom, p.y + 1.5f * zoom))
        }
    }
}

private fun DrawScope.drawAnimatedPedestrians(
    originX: Float,
    originY: Float,
    zoom: Float,
    animTime: Float,
    unlockedDistricts: Set<DistrictId>,
    ecoMode: Boolean
) {
    val shirts = listOf(Color(0xFFF43F5E), Color(0xFF38BDF8), Color(0xFFFBBF24), Color(0xFF10B981), Color(0xFFA855F7))
    val maxCount = (unlockedDistricts.size * 3).coerceAtMost(if (ecoMode) 6 else 16)
    for (i in 0 until maxCount) {
        val angle = animTime * 0.9f + i * 1.4f
        val baseX = 1.0f + (i % 3) * 0.55f + cos(angle) * 0.28f
        val baseY = 1.0f + ((i / 3) % 2) * 0.55f + sin(angle) * 0.28f
        val p = toScreen(originX, originY, baseX, baseY, zoom)
        val bob = abs(sin(animTime * 7f + i)) * 2.2f * zoom
        drawCircle(shirts[i % shirts.size], radius = 2.6f * zoom, center = Offset(p.x, p.y - 3f * zoom - bob))
        drawCircle(Color(0xFFFFDBAC), radius = 1.8f * zoom, center = Offset(p.x, p.y - 6.8f * zoom - bob))
    }
}

private fun DrawScope.drawParkTrees(center: Offset, zoom: Float, animTime: Float, palette: SkylinePalette, seed: Int, lowDetail: Boolean) {
    val sway = if (lowDetail) 0f else sin(animTime * 1.8f + seed) * 1.6f * zoom
    val offsets = listOf(Offset(-11f * zoom, -2f * zoom), Offset(10f * zoom, 3f * zoom), Offset(0f, -6f * zoom))
    for (off in offsets) {
        val bx = center.x + off.x
        val by = center.y + off.y
        drawCircle(Color(0x28081426), radius = 6.5f * zoom, center = Offset(bx + 2f * zoom, by + 2f * zoom))
        drawLine(Color(0xFF78350F), Offset(bx, by), Offset(bx + sway * 0.4f, by - 9f * zoom), strokeWidth = 2.5f * zoom)
        drawCircle(palette.treeTopDark, radius = 8f * zoom, center = Offset(bx + sway, by - 12f * zoom))
        drawCircle(palette.treeTopLight, radius = 5.5f * zoom, center = Offset(bx - 1.5f * zoom + sway, by - 14.5f * zoom))
    }
}

private fun DrawScope.drawParkFountain(center: Offset, zoom: Float, animTime: Float, palette: SkylinePalette) {
    drawOval(Color(0xFFE2E8F0), Offset(center.x - 22f * zoom, center.y - 11f * zoom), Size(44f * zoom, 22f * zoom))
    drawOval(palette.waterTop, Offset(center.x - 16f * zoom, center.y - 8f * zoom), Size(32f * zoom, 16f * zoom))
    val ripple = (animTime * 0.9f) % 1f
    drawOval(
        Color.White.copy(alpha = (1f - ripple) * 0.72f),
        Offset(center.x - (5f + ripple * 11f) * zoom, center.y - (2.5f + ripple * 5.5f) * zoom),
        Size((10f + ripple * 22f) * zoom, (5f + ripple * 11f) * zoom),
        style = Stroke(1.6f * zoom)
    )
    val jetH = (8f + 3f * sin(animTime * 6f)) * zoom
    drawLine(Color(0xFFE0F2FE), Offset(center.x, center.y - 1f * zoom), Offset(center.x, center.y - jetH), strokeWidth = 2.6f * zoom)
    drawCircle(Color.White, radius = 2.4f * zoom, center = Offset(center.x, center.y - jetH))
}

private fun DrawScope.drawExpansionLandmark(
    center: Offset,
    zoom: Float,
    animTime: Float,
    plot: ExpansionPlotId,
    palette: SkylinePalette
) {
    when (plot) {
        ExpansionPlotId.METRO_HUB -> {
            // Sleek transit station with glowing cyan rail arch
            drawIsoBox(center.x, center.y + 4f * zoom, 22f * zoom, 11f * zoom, 14f * zoom, Color(0xFF60A5FA), Color(0xFF2563EB), Color(0xFF1E3A8A))
            drawIsoBox(center.x, center.y - 10f * zoom, 18f * zoom, 9f * zoom, 4f * zoom, Color(0xFFE0F2FE), Color(0xFF93C5FD), Color(0xFF3B82F6))
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.7f + 0.3f * sin(animTime * 4f)), 3.2f * zoom, Offset(center.x, center.y - 15f * zoom))
        }
        ExpansionPlotId.SOLAR_PARK -> {
            // Clean green terrace with twin tilted photovoltaic arrays
            drawIsoDiamond(center, 26f * zoom, 13f * zoom, Color(0xFF34D399).copy(alpha = 0.65f), Color(0xFF059669))
            drawIsoBox(center.x - 8f * zoom, center.y + 2f * zoom, 9f * zoom, 5f * zoom, 6f * zoom, Color(0xFF0EA5E9), Color(0xFF0369A1), Color(0xFF0C4A6E))
            drawIsoBox(center.x + 8f * zoom, center.y - 2f * zoom, 9f * zoom, 5f * zoom, 6f * zoom, Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF075985))
            val shimmer = 0.55f + 0.4f * sin(animTime * 3f)
            drawCircle(Color(0xFFFEF08A).copy(alpha = shimmer), 2.4f * zoom, Offset(center.x + 8f * zoom, center.y - 9f * zoom))
        }
        ExpansionPlotId.HARBOR_PIER -> {
            // Cargo logistics pier + miniature gantry crane
            drawIsoBox(center.x, center.y + 4f * zoom, 22f * zoom, 11f * zoom, 7f * zoom, Color(0xFFCBD5E1), Color(0xFF94A3B8), Color(0xFF475569))
            drawIsoBox(center.x - 6f * zoom, center.y - 3f * zoom, 7f * zoom, 4f * zoom, 7f * zoom, Color(0xFFF97316), Color(0xFFEA580C), Color(0xFF9A3412))
            drawLine(Color(0xFF0EA5E9), Offset(center.x + 6f * zoom, center.y - 3f * zoom), Offset(center.x + 6f * zoom, center.y - 24f * zoom), strokeWidth = 2.6f * zoom)
            drawLine(Color(0xFF0EA5E9), Offset(center.x - 6f * zoom, center.y - 21f * zoom), Offset(center.x + 14f * zoom, center.y - 21f * zoom), strokeWidth = 2.2f * zoom)
            val sway = sin(animTime * 2f) * 2.5f * zoom
            drawLine(Color(0xFFE2E8F0), Offset(center.x - 2f * zoom, center.y - 21f * zoom), Offset(center.x - 2f * zoom + sway, center.y - 11f * zoom), strokeWidth = 1.2f * zoom)
        }
        ExpansionPlotId.OBSERVATORY -> {
            // Golden dome skyline observatory with beacon pulse
            drawIsoBox(center.x, center.y + 4f * zoom, 18f * zoom, 9f * zoom, 20f * zoom, Color(0xFFFDE68A), Color(0xFFE2E8F0), Color(0xFF94A3B8))
            drawCircle(Color(0xFFF59E0B), radius = 12f * zoom, center = Offset(center.x, center.y - 18f * zoom))
            drawCircle(Color(0xFFFEF08A).copy(alpha = 0.72f), radius = 5.5f * zoom, center = Offset(center.x - 3f * zoom, center.y - 22f * zoom))
            val pulse = (animTime * 1.4f) % 1f
            drawCircle(
                Color(0xFFFBBF24).copy(alpha = (1f - pulse) * 0.75f),
                radius = (8f + pulse * 14f) * zoom,
                center = Offset(center.x, center.y - 26f * zoom),
                style = Stroke(1.8f * zoom)
            )
            if (palette.isNight) {
                drawLine(Color(0xFFFDE047).copy(alpha = 0.35f), Offset(center.x, center.y - 24f * zoom), Offset(center.x + 28f * zoom, center.y - 48f * zoom), strokeWidth = 3f * zoom)
            }
        }
    }
}

private fun DrawScope.drawCloud(center: Offset, scale: Float, color: Color) {
    drawCircle(color, radius = 24f * scale, center = center)
    drawCircle(color, radius = 20f * scale, center = Offset(center.x + 22f * scale, center.y + 4f * scale))
    drawCircle(color, radius = 18f * scale, center = Offset(center.x - 20f * scale, center.y + 5f * scale))
}

private fun DrawScope.drawPlusBuildMarker(center: Offset, zoom: Float, color: Color) {
    drawCircle(Color(0xFF0E1B30).copy(alpha = 0.88f), radius = 12f * zoom, center = center)
    drawCircle(color, radius = 10f * zoom, center = center, style = Stroke(2f * zoom))
    drawLine(color, Offset(center.x - 4.5f * zoom, center.y), Offset(center.x + 4.5f * zoom, center.y), strokeWidth = 2.2f * zoom)
    drawLine(color, Offset(center.x, center.y - 4.5f * zoom), Offset(center.x, center.y + 4.5f * zoom), strokeWidth = 2.2f * zoom)
}

private fun DrawScope.drawLockMarker(center: Offset, zoom: Float, color: Color) {
    drawCircle(Color(0xFF0F172A).copy(alpha = 0.85f), radius = 10f * zoom, center = center)
    drawCircle(color.copy(alpha = 0.82f), radius = 10f * zoom, center = center, style = Stroke(1.6f * zoom))
    drawCircle(color, radius = 2.6f * zoom, center = Offset(center.x, center.y + 1f * zoom))
}

private fun DrawScope.drawLevelBadge(
    cx: Float,
    cy: Float,
    zoom: Float,
    level: Int,
    hasManager: Boolean,
    accent: Color,
    paint: android.graphics.Paint
) {
    val w = (if (level >= 100) 32f else 26f) * zoom
    val h = 14f * zoom
    drawRoundRect(
        Color(0xE00E1B30),
        Offset(cx - w / 2f, cy - h / 2f),
        Size(w, h),
        CornerRadius(7f * zoom, 7f * zoom)
    )
    drawRoundRect(
        accent,
        Offset(cx - w / 2f, cy - h / 2f),
        Size(w, h),
        CornerRadius(7f * zoom, 7f * zoom),
        style = Stroke(1.3f * zoom)
    )
    paint.textSize = 9.5f * zoom.coerceIn(0.75f, 1.3f) * density
    drawContext.canvas.nativeCanvas.drawText("L$level", cx, cy + 3.2f * zoom, paint)
    if (hasManager) {
        drawCircle(Color(0xFFFBBF24), radius = 4f * zoom, center = Offset(cx + w / 2f - 1f * zoom, cy - h / 2f + 1f * zoom))
    }
}
