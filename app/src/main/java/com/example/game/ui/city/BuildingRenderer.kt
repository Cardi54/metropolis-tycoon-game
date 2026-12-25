package com.example.game.ui.city

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.example.game.model.BuildingStyle
import com.example.game.model.BusinessDef
import com.example.ui.theme.SkylinePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reusable procedural isometric building renderer with rich architectural detail
 * across 20 unique business types and 5 distinct visual evolution stages (0..4).
 */
fun DrawScope.drawIsoBox(
    centerX: Float,
    baseY: Float,
    halfW: Float,
    halfH: Float,
    height: Float,
    topColor: Color,
    leftColor: Color,
    rightColor: Color,
    outlineColor: Color? = null,
    strokeWidth: Float = 1.2f
) {
    val left = Path().apply {
        moveTo(centerX - halfW, baseY)
        lineTo(centerX, baseY + halfH)
        lineTo(centerX, baseY + halfH - height)
        lineTo(centerX - halfW, baseY - height)
        close()
    }
    drawPath(left, leftColor)

    val right = Path().apply {
        moveTo(centerX + halfW, baseY)
        lineTo(centerX, baseY + halfH)
        lineTo(centerX, baseY + halfH - height)
        lineTo(centerX + halfW, baseY - height)
        close()
    }
    drawPath(right, rightColor)

    val top = Path().apply {
        moveTo(centerX, baseY - halfH - height)
        lineTo(centerX + halfW, baseY - height)
        lineTo(centerX, baseY + halfH - height)
        lineTo(centerX - halfW, baseY - height)
        close()
    }
    drawPath(top, topColor)

    // Subtle sunlit top-left specular bevel edge for crisp architectural pop
    drawLine(
        color = Color.White.copy(alpha = 0.28f),
        start = Offset(centerX - halfW, baseY - height),
        end = Offset(centerX, baseY + halfH - height),
        strokeWidth = 1.3f
    )
    drawLine(
        color = Color.White.copy(alpha = 0.18f),
        start = Offset(centerX, baseY + halfH - height),
        end = Offset(centerX, baseY + halfH),
        strokeWidth = 1.0f
    )

    if (outlineColor != null) {
        drawPath(left, outlineColor, style = Stroke(strokeWidth))
        drawPath(right, outlineColor, style = Stroke(strokeWidth))
        drawPath(top, outlineColor, style = Stroke(strokeWidth))
    }
}

private fun DrawScope.drawIsoWindows(
    cx: Float,
    baseY: Float,
    halfW: Float,
    halfH: Float,
    height: Float,
    cols: Int,
    rows: Int,
    color: Color,
    isLeft: Boolean,
    shimmer: Float = 0f
) {
    val startX = if (isLeft) cx - halfW else cx
    val endX = if (isLeft) cx else cx + halfW
    val startY = if (isLeft) baseY else baseY + halfH
    val endY = if (isLeft) baseY + halfH else baseY

    for (r in 0 until rows) {
        val vf = (r + 0.30f) / (rows + 0.38f)
        val wyOff = -height * vf
        val wh = (height / (rows + 0.85f)) * 0.56f
        for (c in 0 until cols) {
            val u0 = (c + 0.20f) / cols
            val u1 = (c + 0.80f) / cols
            val x0 = startX + (endX - startX) * u0
            val y0 = startY + (endY - startY) * u0 + wyOff
            val x1 = startX + (endX - startX) * u1
            val y1 = startY + (endY - startY) * u1 + wyOff
            val p = Path().apply {
                moveTo(x0, y0)
                lineTo(x1, y1)
                lineTo(x1, y1 - wh)
                lineTo(x0, y0 - wh)
                close()
            }
            val paneAlpha = if (shimmer > 0f) {
                val wave = 0.84f + 0.16f * sin(shimmer + r * 0.7f + c * 1.1f)
                (color.alpha * wave).coerceIn(0.35f, 1f)
            } else color.alpha
            drawPath(p, color.copy(alpha = paneAlpha))
        }
    }
}

private fun DrawScope.drawStripedAwning(
    cx: Float,
    baseY: Float,
    hw: Float,
    hh: Float,
    yOff: Float,
    stripeColor: Color,
    stripes: Int = 5
) {
    for (i in 0 until stripes) {
        val u0 = i.toFloat() / stripes
        val u1 = (i + 1).toFloat() / stripes
        val xTop0 = cx - hw + hw * u0
        val yTop0 = (baseY - yOff) + hh * u0
        val xTop1 = cx - hw + hw * u1
        val yTop1 = (baseY - yOff) + hh * u1
        val outX = -hw * 0.18f
        val outY = hh * 0.42f
        val p = Path().apply {
            moveTo(xTop0, yTop0)
            lineTo(xTop1, yTop1)
            lineTo(xTop1 + outX, yTop1 + outY)
            lineTo(xTop0 + outX, yTop0 + outY)
            close()
        }
        drawPath(p, if (i % 2 == 0) stripeColor else Color(0xFFFFFBF5))
    }
}

private fun DrawScope.drawRoofGarden(
    cx: Float,
    roofY: Float,
    scale: Float,
    palette: SkylinePalette,
    animTime: Float
) {
    val sway = sin(animTime * 2f) * 1.0f * scale
    // Planter rim
    drawIsoBox(cx, roofY, 13f * scale, 6.5f * scale, 2.5f * scale, palette.treeTopLight.copy(alpha = 0.8f), Color(0xFF78350F), Color(0xFF451A03))
    // Two miniature shrubs/trees
    drawCircle(palette.treeTopDark, radius = 4.2f * scale, center = Offset(cx - 5f * scale + sway, roofY - 5.5f * scale))
    drawCircle(palette.treeTopLight, radius = 3.0f * scale, center = Offset(cx - 5.5f * scale + sway, roofY - 6.6f * scale))
    drawCircle(palette.treeTopDark, radius = 3.6f * scale, center = Offset(cx + 5f * scale - sway * 0.6f, roofY - 4.8f * scale))
    drawCircle(palette.treeTopLight, radius = 2.5f * scale, center = Offset(cx + 4.5f * scale - sway * 0.6f, roofY - 5.8f * scale))
}

private fun DrawScope.drawStoreDoor(cx: Float, baseY: Float, hw: Float, hh: Float, scale: Float, glowColor: Color) {
    val u0 = 0.36f
    val u1 = 0.66f
    val x0 = cx - hw + hw * u0
    val y0 = baseY + hh * u0
    val x1 = cx - hw + hw * u1
    val y1 = baseY + hh * u1
    val dh = 9f * scale
    val door = Path().apply {
        moveTo(x0, y0)
        lineTo(x1, y1)
        lineTo(x1, y1 - dh)
        lineTo(x0, y0 - dh)
        close()
    }
    drawPath(door, glowColor.copy(alpha = 0.9f))
    drawPath(door, Color(0x550E1B30), style = Stroke(1.0f))
}

private fun DrawScope.drawSolarArray(cx: Float, roofY: Float, scale: Float) {
    for (i in -1..1) {
        drawIsoBox(
            cx + i * 6.5f * scale, roofY - i * 1.2f * scale,
            3.8f * scale, 1.9f * scale, 1.6f * scale,
            Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF0F172A),
            outlineColor = Color(0xFF7DD3FC).copy(alpha = 0.7f), strokeWidth = 0.8f
        )
    }
}

fun DrawScope.drawBusinessBuilding(
    cx: Float,
    baseY: Float,
    scale: Float,
    def: BusinessDef,
    stage: Int,
    palette: SkylinePalette,
    animTime: Float,
    pulseScale: Float = 1f,
    lowDetail: Boolean = false
) {
    val s = scale * pulseScale
    val baseHalfW = 29f * s
    val baseHalfH = 14.5f * s

    // Grounded soft architectural shadow
    val shadow = Path().apply {
        moveTo(cx, baseY - baseHalfH * 0.9f)
        lineTo(cx + baseHalfW * 1.24f, baseY + 3f * s)
        lineTo(cx + 8f * s, baseY + baseHalfH * 1.22f)
        lineTo(cx - baseHalfW * 1.02f, baseY + 4f * s)
        close()
    }
    drawPath(shadow, Color(0x3A071222))

    // Concrete plaza foundation pad for crisp grounding
    drawIsoBox(
        cx, baseY + 2f * s,
        baseHalfW * 1.08f, baseHalfH * 1.08f, 3.2f * s,
        palette.sidewalkColor.copy(alpha = 0.95f),
        lerp(palette.sidewalkColor, Color.Black, 0.22f),
        lerp(palette.sidewalkColor, Color.Black, 0.36f)
    )

    val bY = baseY - 1.2f * s
    val leftFace = lerp(def.primaryColor, Color.Black, 0.06f + palette.ambientDarken * 0.45f)
    val rightFace = lerp(def.primaryColor, Color(0xFF1E293B), 0.24f + palette.ambientDarken * 0.38f)
    val topFace = lerp(def.roofColor, Color.White, if (palette.isNight) 0.06f else 0.18f)
    val winColor = lerp(
        palette.windowLitColor,
        def.secondaryColor,
        if (palette.windowGlowAlpha > 0.7f) 0.12f else 0.40f
    ).copy(alpha = (0.58f + palette.windowGlowAlpha * 0.42f).coerceIn(0.45f, 1f))
    val trimColor = def.secondaryColor
    val outline = Color(0x280E1B30)
    val shimmer = if (lowDetail) 0f else animTime * 2.2f
    val stageBoost = stage * 10.5f * s

    when (def.style) {
        BuildingStyle.COFFEE_SHOP, BuildingStyle.BAKERY -> {
            val hw = baseHalfW * 0.88f
            val hh = baseHalfH * 0.88f
            val h = 25f * s + stageBoost * 0.88f
            drawIsoBox(cx, bY, hw, hh, h, topFace, leftFace, rightFace, outline)
            // Warm glowing doorway & display windows
            drawStoreDoor(cx, bY, hw, hh, s, if (palette.isNight) Color(0xFFFDE047) else Color(0xFFFEF3C7))
            drawStripedAwning(cx, bY, hw, hh, yOff = h * 0.56f, stripeColor = trimColor, stripes = 5)
            drawIsoWindows(cx, bY, hw, hh, h * 0.88f, 2, 1 + (stage / 2), winColor, false, shimmer)
            // Rooftop parapet trim
            drawIsoBox(cx, bY - h, hw * 0.96f, hh * 0.96f, 2.2f * s, trimColor, lerp(trimColor, Color.Black, 0.15f), lerp(trimColor, Color.Black, 0.3f))
            if (stage >= 2) {
                drawIsoBox(cx, bY - h - 2f * s, hw * 0.6f, hh * 0.6f, 14f * s, topFace, leftFace, rightFace, outline)
                drawIsoWindows(cx, bY - h - 2f * s, hw * 0.6f, hh * 0.6f, 13f * s, 2, 1, winColor, true, shimmer)
            }
            if (stage >= 3 && !lowDetail) {
                drawRoofGarden(cx, bY - h - 16f * s, s * 0.72f, palette, animTime)
            } else {
                // Iconic coffee cup / croissant roof emblem + rising steam
                val emblemY = bY - h - (if (stage >= 2) 19f else 6f) * s
                drawCircle(trimColor, radius = 4.6f * s, center = Offset(cx + 4f * s, emblemY))
                drawCircle(Color.White, radius = 2.6f * s, center = Offset(cx + 4f * s, emblemY))
            }
            if (!lowDetail) {
                val puffFrac = (animTime * 0.85f) % 1f
                val puffY = bY - h - (if (stage >= 2) 20f else 8f) * s - puffFrac * 15f * s
                drawCircle(
                    Color.White.copy(alpha = (1f - puffFrac) * 0.52f),
                    radius = (2.8f + puffFrac * 2.5f) * s,
                    center = Offset(cx - 4f * s + sin(animTime * 3f) * 2f * s, puffY)
                )
            }
        }

        BuildingStyle.MINI_MARKET, BuildingStyle.SUPERMARKET -> {
            val isSuper = def.style == BuildingStyle.SUPERMARKET
            val hw = baseHalfW * (if (isSuper) 1.0f else 0.94f)
            val hh = baseHalfH * (if (isSuper) 1.0f else 0.94f)
            val h = (if (isSuper) 32f else 23f) * s + stageBoost * 0.86f
            drawIsoBox(cx, bY, hw, hh, h, topFace, leftFace, rightFace, outline)
            drawStoreDoor(cx, bY, hw, hh, s, Color(0xFFBAE6FD))
            // Bold brand ribbon fascia
            val band = Path().apply {
                moveTo(cx - hw, bY - h + 6.5f * s)
                lineTo(cx, bY + hh - h + 6.5f * s)
                lineTo(cx + hw, bY - h + 6.5f * s)
                lineTo(cx + hw, bY - h)
                lineTo(cx, bY + hh - h)
                lineTo(cx - hw, bY - h)
                close()
            }
            drawPath(band, trimColor)
            drawIsoWindows(cx, bY, hw, hh, h * 0.72f, if (isSuper) 4 else 3, 1 + (stage / 2), winColor, true, shimmer)
            drawIsoWindows(cx, bY, hw, hh, h * 0.72f, 2, 1 + (stage / 2), winColor, false, shimmer)
            if (stage >= 1) {
                drawSolarArray(cx, bY - h, s * 0.85f)
            }
            if (stage >= 3) {
                drawIsoBox(cx, bY - h, hw * 0.60f, hh * 0.60f, 16f * s, trimColor, leftFace, rightFace, outline)
                drawIsoWindows(cx, bY - h, hw * 0.60f, hh * 0.60f, 14f * s, 2, 1, winColor, true, shimmer)
            }
        }

        BuildingStyle.RESTAURANT, BuildingStyle.CINEMA -> {
            val hw = baseHalfW * 0.92f
            val hh = baseHalfH * 0.92f
            val h = 29f * s + stageBoost * 0.95f
            drawIsoBox(cx, bY, hw, hh, h, topFace, leftFace, rightFace, outline)
            drawStoreDoor(cx, bY, hw, hh, s, Color(0xFFFDE68A))
            drawStripedAwning(cx, bY, hw, hh, yOff = h * 0.45f, stripeColor = trimColor, stripes = 4)
            drawIsoWindows(cx, bY, hw, hh, h * 0.9f, 3, 2 + (stage / 2), winColor, true, shimmer)
            drawIsoWindows(cx, bY, hw, hh, h * 0.9f, 2, 2 + (stage / 2), winColor, false, shimmer)
            // Glowing marquee sign bar
            val glowAlpha = 0.7f + 0.3f * sin(animTime * 4f)
            drawIsoBox(
                cx, bY - h, hw * 0.72f, hh * 0.36f, 8.5f * s,
                Color(0xFFFDE047).copy(alpha = glowAlpha), trimColor, lerp(trimColor, Color.Black, 0.28f)
            )
            if (def.style == BuildingStyle.CINEMA && stage >= 2) {
                drawOval(
                    color = trimColor,
                    topLeft = Offset(cx - 12f * s, bY - h - 20f * s),
                    size = Size(24f * s, 14f * s)
                )
                drawOval(
                    color = Color(0xFFFCE7F3).copy(alpha = 0.55f),
                    topLeft = Offset(cx - 8f * s, bY - h - 18f * s),
                    size = Size(10f * s, 6f * s)
                )
            } else if (stage >= 2 && !lowDetail) {
                drawRoofGarden(cx - 4f * s, bY - h - 8.5f * s, s * 0.6f, palette, animTime)
            }
        }

        BuildingStyle.GAME_CENTER -> {
            val hw = baseHalfW * 0.92f
            val hh = baseHalfH * 0.92f
            val h = 32f * s + stageBoost
            drawIsoBox(cx, bY, hw, hh, h, Color(0xFF312E81), Color(0xFF4C1D95), Color(0xFF2E1065), trimColor, 1.4f)
            val pulse = 0.6f + 0.4f * sin(animTime * 4.5f)
            drawIsoWindows(cx, bY, hw, hh, h * 0.9f, 3, 2 + (stage / 2), Color(0xFF22D3EE).copy(alpha = pulse), true)
            drawIsoWindows(cx, bY, hw, hh, h * 0.9f, 2, 2 + (stage / 2), Color(0xFFF472B6).copy(alpha = pulse), false)
            // Floating rotating holo ring
            val orbY = bY - h - 10f * s + sin(animTime * 3.2f) * 2.2f * s
            drawCircle(Color(0xFF22D3EE).copy(alpha = 0.28f * pulse), 11f * s, Offset(cx, orbY))
            drawOval(Color(0xFFF472B6).copy(alpha = 0.85f), Offset(cx - 9f * s, orbY - 3.2f * s), Size(18f * s, 6.4f * s), style = Stroke(1.6f * s))
            drawCircle(Color(0xFF67E8F9), 4.5f * s, Offset(cx, orbY))
        }

        BuildingStyle.HOTEL, BuildingStyle.LUXURY_HOTEL -> {
            val isLux = def.style == BuildingStyle.LUXURY_HOTEL
            val h = (if (isLux) 60f else 44f) * s + stageBoost * 1.15f
            val hw = baseHalfW * 0.86f
            val hh = baseHalfH * 0.86f
            drawIsoBox(cx, bY, hw, hh, h, topFace, leftFace, rightFace, outline)
            val rows = (if (isLux) 6 else 4) + stage
            drawIsoWindows(cx, bY, hw, hh, h * 0.92f, 3, rows, winColor, true, shimmer)
            drawIsoWindows(cx, bY, hw, hh, h * 0.92f, 3, rows, winColor, false, shimmer)
            // Grand setback crown
            val crownH = 16f * s + stage * 4f * s
            drawIsoBox(cx, bY - h, hw * 0.68f, hh * 0.68f, crownH, if (isLux) Color(0xFFFBBF24) else trimColor, leftFace, rightFace, outline)
            if (isLux) {
                // Rooftop turquoise infinity pool
                val poolY = bY - h - crownH
                drawIsoBox(cx, poolY, hw * 0.48f, hh * 0.48f, 2.2f * s, Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0369A1))
                if (!lowDetail) {
                    drawLine(
                        Color.White.copy(alpha = 0.65f),
                        Offset(cx - 5f * s, poolY - 2f * s),
                        Offset(cx + 4f * s, poolY - 2f * s),
                        strokeWidth = 1.2f * s
                    )
                }
            } else if (stage >= 2 && !lowDetail) {
                drawRoofGarden(cx, bY - h - crownH, s * 0.65f, palette, animTime)
            }
        }

        BuildingStyle.SHOPPING_MALL -> {
            val h = 35f * s + stageBoost * 0.9f
            val hw = baseHalfW * 1.05f
            val hh = baseHalfH * 1.05f
            drawIsoBox(cx, bY, hw, hh, h, Color(0xFFE9D5FF), leftFace, rightFace, outline)
            drawStoreDoor(cx, bY, hw, hh, s * 1.2f, Color(0xFFF5D0FE))
            drawIsoWindows(cx, bY, hw, hh, h * 0.85f, 4, 2 + (stage / 2), winColor, true, shimmer)
            drawIsoWindows(cx, bY, hw, hh, h * 0.85f, 4, 2 + (stage / 2), winColor, false, shimmer)
            // Dramatic faceted glass sky-atrium dome
            drawIsoBox(cx, bY - h, hw * 0.56f, hh * 0.56f, 11f * s, Color(0xFF67E8F9).copy(alpha = 0.88f), Color(0xFF38BDF8), Color(0xFF0284C7), Color.White.copy(alpha = 0.5f), 1.0f)
            if (stage >= 3) {
                drawSolarArray(cx - 10f * s, bY - h, s * 0.6f)
            }
        }

        BuildingStyle.CAR_DEALERSHIP -> {
            val h = 25f * s + stageBoost * 0.8f
            val hw = baseHalfW * 1.02f
            val hh = baseHalfH * 1.02f
            // Sleek glass showroom cube
            drawIsoBox(cx, bY, hw, hh, h, Color(0xFF1E293B), Color(0xFFBAE6FD).copy(alpha = 0.92f), Color(0xFF7DD3FC).copy(alpha = 0.85f), trimColor, 1.5f)
            // Cantilevered architectural roof blade
            drawIsoBox(cx, bY - h, hw * 1.08f, hh * 1.08f, 4.5f * s, Color(0xFF0F172A), trimColor, Color(0xFF0369A1))
            // Rotating spotlight sheen
            drawIsoBox(cx - 3f * s, bY - 2f * s, 9.5f * s, 4.8f * s, 5f * s, Color(0xFFEF4444), Color(0xFFB91C1C), Color(0xFF7F1D1D))
            if (stage >= 2) {
                drawIsoBox(cx + 8f * s, bY - h - 4.5f * s, 8f * s, 4f * s, 4.5f * s, Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0C4A6E))
            }
        }

        BuildingStyle.FACTORY, BuildingStyle.CONSTRUCTION, BuildingStyle.LOGISTICS -> {
            val h = 31f * s + stageBoost * 0.9f
            val hw = baseHalfW * 1.0f
            val hh = baseHalfH * 1.0f
            drawIsoBox(cx, bY, hw, hh, h, topFace, leftFace, rightFace, outline)
            drawIsoWindows(cx, bY, hw, hh, h * 0.65f, 3, 1 + (stage / 2), winColor, true, shimmer)
            drawIsoWindows(cx, bY, hw, hh, h * 0.65f, 3, 1 + (stage / 2), trimColor.copy(alpha = 0.88f), false)
            when (def.style) {
                BuildingStyle.FACTORY -> {
                    for (dx in listOf(-9f, 7f)) {
                        drawIsoBox(cx + dx * s, bY - h, 4.6f * s, 2.3f * s, 22f * s, Color(0xFF64748B), Color(0xFF475569), Color(0xFF334155))
                        if (!lowDetail) {
                            val smokeFrac = ((animTime * 0.7f + dx * 0.08f) % 1f).coerceIn(0f, 1f)
                            val sy = bY - h - 24f * s - smokeFrac * 22f * s
                            drawCircle(
                                Color.White.copy(alpha = (1f - smokeFrac) * 0.45f),
                                (3.5f + smokeFrac * 5.2f) * s,
                                Offset(cx + (dx + smokeFrac * 6f) * s, sy)
                            )
                        }
                    }
                }
                BuildingStyle.CONSTRUCTION -> {
                    val craneBaseY = bY - h
                    val swing = if (lowDetail) 0f else sin(animTime * 1.1f) * 6f * s
                    drawLine(Color(0xFFFACC15), Offset(cx + 6f * s, craneBaseY), Offset(cx + 6f * s, craneBaseY - 40f * s), 3.2f * s)
                    drawLine(Color(0xFFFACC15), Offset(cx - 20f * s + swing * 0.4f, craneBaseY - 36f * s), Offset(cx + 24f * s + swing * 0.4f, craneBaseY - 36f * s), 3f * s)
                    val hookX = cx - 12f * s + swing
                    drawLine(Color(0xFF475569), Offset(hookX, craneBaseY - 36f * s), Offset(hookX, craneBaseY - 21f * s), 1.5f * s)
                    drawIsoBox(hookX, craneBaseY - 19f * s, 4f * s, 2f * s, 3f * s, Color(0xFFF97316), Color(0xFFEA580C), Color(0xFFC2410C))
                }
                else -> {
                    drawIsoBox(cx - 6f * s, bY - h, 9f * s, 4.5f * s, 7.5f * s, Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF0C4A6E))
                    drawIsoBox(cx + 6f * s, bY - h, 8f * s, 4f * s, 6.5f * s, Color(0xFFF97316), Color(0xFFEA580C), Color(0xFFC2410C))
                    if (!lowDetail && stage >= 1) {
                        val droneX = cx + cos(animTime * 1.8f) * 14f * s
                        val droneY = bY - h - 22f * s + sin(animTime * 3.2f) * 2.5f * s
                        drawCircle(Color(0xFF22D3EE), 2.4f * s, Offset(droneX, droneY))
                    }
                }
            }
        }

        BuildingStyle.TECH_COMPANY, BuildingStyle.FINANCIAL_CORP, BuildingStyle.SKYSCRAPER, BuildingStyle.GLOBAL_CORP -> {
            val baseH = when (def.style) {
                BuildingStyle.TECH_COMPANY -> 48f
                BuildingStyle.FINANCIAL_CORP -> 68f
                BuildingStyle.SKYSCRAPER -> 76f
                else -> 82f
            }
            val h = baseH * s + stageBoost * 1.28f
            val hw = baseHalfW * 0.86f
            val hh = baseHalfH * 0.86f
            drawIsoBox(cx, bY, hw, hh, h, topFace, leftFace, rightFace, outline)
            val rows = (baseH / 9f).toInt() + stage
            drawIsoWindows(cx, bY, hw, hh, h * 0.94f, 3, rows, winColor, true, shimmer)
            drawIsoWindows(cx, bY, hw, hh, h * 0.94f, 3, rows, winColor, false, shimmer)
            // Tiered glass crown
            drawIsoBox(cx, bY - h, hw * 0.68f, hh * 0.68f, 19f * s, trimColor, lerp(leftFace, trimColor, 0.35f), lerp(rightFace, trimColor, 0.35f), outline)
            if (def.style == BuildingStyle.SKYSCRAPER && stage >= 2) {
                // Helipad H ring on crown
                drawCircle(Color(0xFFFBBF24), 5.5f * s, Offset(cx, bY - h - 19f * s), style = Stroke(1.4f * s))
            }
            // Spire antenna with blinking aviation beacon
            val spireTop = bY - h - 42f * s
            drawLine(Color(0xFFCBD5E1), Offset(cx, bY - h - 19f * s), Offset(cx, spireTop), 2.2f * s)
            val beacon = 0.4f + 0.6f * ((sin(animTime * 4f) + 1f) / 2f)
            drawCircle(Color(0xFFF43F5E).copy(alpha = beacon * 0.4f), 6.5f * s, Offset(cx, spireTop))
            drawCircle(Color(0xFFF43F5E).copy(alpha = beacon), 3.0f * s, Offset(cx, spireTop))
        }

        BuildingStyle.AIRPORT -> {
            val hw = baseHalfW * 1.12f
            val hh = baseHalfH * 1.08f
            val h = 24f * s + stageBoost * 0.52f
            drawIsoBox(cx, bY, hw, hh, h, Color(0xFF14B8A6), Color(0xFFE0F2FE), Color(0xFFBAE6FD), outline)
            drawIsoWindows(cx, bY, hw, hh, h * 0.8f, 4, 2, winColor, true, shimmer)
            // Control tower
            val towerH = 40f * s + stage * 4.5f * s
            drawIsoBox(cx + 12f * s, bY - h, 6f * s, 3f * s, towerH, Color(0xFF0F766E), Color(0xFFF8FAFC), Color(0xFFCBD5E1))
            drawIsoBox(cx + 12f * s, bY - h - towerH, 10f * s, 5f * s, 9f * s, Color(0xFF22D3EE), Color(0xFF0284C7), Color(0xFF0369A1))
            if (!lowDetail) {
                // Orbiting miniature jet silhouette
                val angle = animTime * 0.9f
                val px = cx + cos(angle) * 28f * s
                val py = bY - h - 42f * s + sin(angle) * 10f * s
                drawCircle(Color.White, 2.8f * s, Offset(px, py))
                drawLine(Color.White.copy(alpha = 0.45f), Offset(px, py), Offset(px - cos(angle) * 12f * s, py - sin(angle) * 4f * s), 1.6f * s)
            }
        }

        BuildingStyle.METROPOLIS_HQ -> {
            val h = 90f * s + stageBoost * 1.45f
            val hw = baseHalfW * 0.94f
            val hh = baseHalfH * 0.94f
            drawIsoBox(cx, bY, hw, hh, h * 0.65f, Color(0xFF0E2340), Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFFF59E0B), 1.5f)
            drawIsoWindows(cx, bY, hw, hh, h * 0.62f, 4, 6 + stage, Color(0xFF34D399).copy(alpha = 0.88f), true, shimmer)
            drawIsoWindows(cx, bY, hw, hh, h * 0.62f, 4, 6 + stage, Color(0xFFFBBF24).copy(alpha = 0.88f), false, shimmer)
            // Mid emerald setback tier
            drawIsoBox(cx, bY - h * 0.65f, hw * 0.70f, hh * 0.70f, h * 0.35f, Color(0xFFFBBF24), Color(0xFF10B981), Color(0xFF047857), Color(0xFFFDE68A), 1.5f)
            // Golden pyramid crown
            val crownBase = bY - h
            val apex = Offset(cx, crownBase - 36f * s)
            val pLeft = Path().apply {
                moveTo(cx - hw * 0.48f, crownBase)
                lineTo(cx, crownBase + hh * 0.48f)
                lineTo(apex.x, apex.y)
                close()
            }
            val pRight = Path().apply {
                moveTo(cx + hw * 0.48f, crownBase)
                lineTo(cx, crownBase + hh * 0.48f)
                lineTo(apex.x, apex.y)
                close()
            }
            drawPath(pLeft, Color(0xFFFDE047))
            drawPath(pRight, Color(0xFFF59E0B))
            // Shimmering halo & orbiting sparks
            val pulse = 0.4f + 0.35f * sin(animTime * 3.5f)
            drawCircle(Color(0xFFFDE047).copy(alpha = pulse), 13f * s, apex)
            if (!lowDetail) {
                for (k in 0..2) {
                    val a = animTime * 2f + k * (2f * PI.toFloat() / 3f)
                    drawCircle(Color(0xFFFEF08A), 2.4f * s, Offset(apex.x + cos(a) * 14f * s, apex.y + 8f * s + sin(a) * 5f * s))
                }
            }
        }
    }

    // Evolution stage diamond pips below building
    if (stage >= 1) {
        val starY = bY + baseHalfH + 7.5f * s
        val totalWidth = stage * 7f * s
        for (i in 0 until stage.coerceAtMost(4)) {
            drawCircle(
                Color(0xFFFBBF24),
                radius = 2.6f * s,
                center = Offset(cx - totalWidth / 2f + i * 7f * s + 3.5f * s, starY)
            )
        }
    }
}

/**
 * Miniature live building preview Composable for Detail Sheet & Business List cards.
 */
@Composable
fun BuildingPreviewCanvas(
    def: BusinessDef,
    stage: Int,
    palette: SkylinePalette,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val bg = Brush.verticalGradient(
            listOf(palette.skyTop.copy(alpha = 0.92f), palette.skyBottom.copy(alpha = 0.96f))
        )
        drawRoundRect(bg, cornerRadius = CornerRadius(24f, 24f))
        val cx = size.width / 2f
        val baseY = size.height * 0.78f
        val scale = (size.minDimension / 120f).coerceIn(0.45f, 1.35f)
        val gw = 38f * scale
        val gh = 19f * scale
        val pad = Path().apply {
            moveTo(cx, baseY - gh)
            lineTo(cx + gw, baseY)
            lineTo(cx, baseY + gh)
            lineTo(cx - gw, baseY)
            close()
        }
        drawPath(pad, def.district.groundTop)
        drawPath(pad, palette.islandEdgeLight, style = Stroke(2f))
        drawBusinessBuilding(cx, baseY, scale, def, stage, palette, animTime = 1.6f, lowDetail = false)
    }
}
