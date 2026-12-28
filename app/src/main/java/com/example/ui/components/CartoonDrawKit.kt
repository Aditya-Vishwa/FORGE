package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.ForgeRed
import com.example.ui.theme.ForgeRedBright
import com.example.ui.theme.ForgeWhite
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// 3D-shaded matte porcelain mannequin palette (matching user's reference style)
internal val MannequinLit = Color(0xFFECEEF1)
internal val MannequinMid = Color(0xFFC8CDD4)
internal val MannequinShade = Color(0xFF8C929C)
internal val MannequinShorts = Color(0xFF3E4147)
internal val MannequinShortsDark = Color(0xFF282A2F)
internal val MannequinMuscleHot = Color(0xFFFF641E)
internal val MannequinMuscleCore = Color(0xFFFF3B12)
internal val MannequinProp = Color(0xFF3A3D45)
internal val MannequinPropLight = Color(0xFF666B77)

// Clean vector facial-guide palette (matching user's face reference style)
internal val FaceGuideBg = Color(0xFFFAFAFA)
internal val FaceGuideInk = Color(0xFF1F1F24)
internal val FaceGuideSkin = Color(0xFFF9E2D2)
internal val FaceGuideSkinShade = Color(0xFFE3B9A0)
internal val FaceGuideContour = Color(0xFFD5A184)
internal val FaceGuideHair = Color(0xFF6A3E27)
internal val FaceGuideHairDark = Color(0xFF4B2B1A)
internal val FaceGuideTeal = Color(0xFF18B2B6)
internal val FaceGuideLip = Color(0xFFD99A86)
internal val FaceGuideTongue = Color(0xFFD95867)

// Compatibility aliases so existing exercise functions keep clean readable names
internal val CartoonInk = Color(0xFF151619)
internal val CartoonSkin = MannequinLit
internal val CartoonSkinShade = MannequinMid
internal val CartoonSkinDeep = MannequinShade
internal val CartoonBlush = Color(0xFFE07A6A)
internal val CartoonHair = FaceGuideHair
internal val CartoonShirt = MannequinLit
internal val CartoonShorts = MannequinShorts
internal val CartoonShortsBack = MannequinShortsDark
internal val CartoonShoe = MannequinLit
internal val CartoonShoeShade = MannequinShade
internal val CartoonProp = MannequinProp
internal val CartoonPropLight = MannequinPropLight
internal val CartoonGlow = MannequinMuscleHot
internal val CartoonWallBottom = Color(0xFF000000)

internal fun DrawScope.cFloorY(): Float = size.height * 0.84f
internal fun DrawScope.cUnit(): Float = (size.minDimension * 0.056f).coerceIn(4.5f, 13f)

internal fun DrawScope.drawCartoonStage(closeUp: Boolean = false) {
    val w = size.width
    val h = size.height
    if (closeUp) {
        // Crisp clean white vector illustration backdrop for face/jaw/neck exercises
        drawRect(color = FaceGuideBg)
        // Subtle light vignette frame edge
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFF2F4F7)),
                center = Offset(w * 0.5f, h * 0.48f),
                radius = size.maxDimension * 0.72f
            )
        )
    } else {
        // Pure obsidian black stage matching the 3D anatomical mannequin reference
        drawRect(color = Color.Black)
        // Very subtle soft floor horizon reflection so grounded poses read clearly
        val fy = cFloorY()
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1C1D22), Color.Transparent),
                center = Offset(w * 0.5f, fy),
                radius = w * 0.45f
            ),
            topLeft = Offset(w * 0.06f, fy - h * 0.04f),
            size = Size(w * 0.88f, h * 0.14f)
        )
    }
}

internal fun DrawScope.drawCartoonShadow(centerX: Float, width: Float, alpha: Float = 0.35f) {
    val fy = cFloorY()
    val shH = (cUnit() * 0.9f).coerceAtLeast(4f)
    drawOval(
        color = Color(0xFF23252C).copy(alpha = alpha),
        topLeft = Offset(centerX - width * 0.5f, fy - shH * 0.35f),
        size = Size(width, shH)
    )
}

internal fun DrawScope.drawMuscleGlow(a: Offset, b: Offset, thickness: Float) {
    drawLine(
        color = MannequinMuscleHot.copy(alpha = 0.24f),
        start = a,
        end = b,
        strokeWidth = thickness * 1.45f,
        cap = StrokeCap.Round
    )
}

internal fun DrawScope.drawMuscleSpotGlow(center: Offset, radius: Float, alpha: Float = 0.36f) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(MannequinMuscleHot.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

/**
 * Smooth 3D-shaded matte porcelain limb (no thick comic black outline).
 * When [glow] is true, paints a crisp orange-red anatomical muscle band directly
 * onto the shaded limb surface, matching the reference style.
 */
internal fun DrawScope.drawCartoonCapsule(
    a: Offset,
    b: Offset,
    thickness: Float = cUnit() * 1.15f,
    fill: Color = MannequinLit,
    highlight: Color? = Color.White.copy(alpha = 0.45f),
    glow: Boolean = false
) {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len

    val isShorts = fill == MannequinShorts || fill == MannequinShortsDark
    val baseColor = when {
        fill == MannequinShorts -> MannequinShorts
        fill == MannequinShortsDark -> MannequinShortsDark
        fill == MannequinProp || fill == MannequinPropLight -> fill
        else -> MannequinMid
    }
    val litColor = when {
        isShorts -> Color(0xFF53575F)
        fill == MannequinProp -> Color(0xFF5A5E6A)
        fill == MannequinPropLight -> Color(0xFF838998)
        else -> Color(0xFFF3F5F7)
    }
    val shadeColor = when {
        isShorts -> Color(0xFF23252A)
        fill == MannequinProp || fill == MannequinPropLight -> Color(0xFF24262C)
        else -> MannequinShade
    }

    if (glow) {
        drawMuscleGlow(a, b, thickness * 0.9f)
    }

    val mid = Offset((a.x + b.x) * 0.5f, (a.y + b.y) * 0.5f)
    val limbBrush = Brush.linearGradient(
        colors = listOf(litColor, baseColor, shadeColor),
        start = Offset(mid.x + nx * thickness * 0.52f, mid.y + ny * thickness * 0.52f),
        end = Offset(mid.x - nx * thickness * 0.52f, mid.y - ny * thickness * 0.52f)
    )
    // Main smooth sculpted limb volume
    drawLine(brush = limbBrush, start = a, end = b, strokeWidth = thickness, cap = StrokeCap.Round)

    // Subtle specular crest on lit edge
    if (highlight != null && !isShorts) {
        val p1 = Offset(a.x + dx * 0.14f + nx * thickness * 0.18f, a.y + dy * 0.14f + ny * thickness * 0.18f)
        val p2 = Offset(b.x - dx * 0.14f + nx * thickness * 0.18f, b.y - dy * 0.14f + ny * thickness * 0.18f)
        drawLine(Color.White.copy(alpha = 0.24f), p1, p2, strokeWidth = (thickness * 0.16f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
    }

    // Targeted orange-red anatomical muscle overlay painted directly on the mannequin!
    if (glow && !isShorts) {
        val mStart = Offset(a.x + dx * 0.16f, a.y + dy * 0.16f)
        val mEnd = Offset(b.x - dx * 0.16f, b.y - dy * 0.16f)
        val muscleBrush = Brush.linearGradient(
            colors = listOf(MannequinMuscleHot, MannequinMuscleCore),
            start = Offset(mid.x + nx * thickness * 0.4f, mid.y + ny * thickness * 0.4f),
            end = Offset(mid.x - nx * thickness * 0.4f, mid.y - ny * thickness * 0.4f)
        )
        drawLine(muscleBrush, mStart, mEnd, strokeWidth = thickness * 0.62f, cap = StrokeCap.Round)
    } else if (glow && isShorts) {
        // Highlight quads / hamstrings / glutes right below the shorts hem
        val mStart = Offset(a.x + dx * 0.22f, a.y + dy * 0.22f)
        val mEnd = Offset(b.x - dx * 0.14f, b.y - dy * 0.14f)
        drawLine(
            MannequinMuscleHot.copy(alpha = 0.90f),
            mStart,
            mEnd,
            strokeWidth = thickness * 0.56f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Sculpted anatomical mannequin torso with smooth 3D shading, dark charcoal
 * compression shorts at the pelvis, and glowing orange-red core/back strips
 * when [glow] is enabled.
 */
internal fun DrawScope.drawCartoonTorso(
    hip: Offset,
    shoulder: Offset,
    width: Float = cUnit() * 2.15f,
    glow: Boolean = false,
    shirtColor: Color = MannequinLit,
    frontView: Boolean = false
) {
    val dx = shoulder.x - hip.x
    val dy = shoulder.y - hip.y
    val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len

    val topHalf = width * if (frontView) 0.68f else 0.54f
    val waistHalf = width * if (frontView) 0.46f else 0.40f
    val botHalf = width * if (frontView) 0.50f else 0.46f

    val waist = Offset(hip.x + dx * 0.34f, hip.y + dy * 0.34f)
    val mid = Offset((hip.x + shoulder.x) * 0.5f, (hip.y + shoulder.y) * 0.5f)

    val torsoPath = Path().apply {
        moveTo(shoulder.x + nx * topHalf, shoulder.y + ny * topHalf)
        quadraticTo(waist.x + nx * waistHalf, waist.y + ny * waistHalf, hip.x + nx * botHalf, hip.y + ny * botHalf)
        lineTo(hip.x - nx * botHalf, hip.y - ny * botHalf)
        quadraticTo(waist.x - nx * waistHalf, waist.y - ny * waistHalf, shoulder.x - nx * topHalf, shoulder.y - ny * topHalf)
        close()
    }
    val torsoBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFF3F5F7), MannequinMid, MannequinShade),
        start = Offset(mid.x + nx * topHalf, mid.y + ny * topHalf),
        end = Offset(mid.x - nx * topHalf, mid.y - ny * topHalf)
    )
    drawPath(torsoPath, torsoBrush)

    // Smooth sculpted shoulder & chest deltoid cap
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF5F6F8), MannequinMid, MannequinShade),
            center = Offset(shoulder.x + nx * topHalf * 0.35f, shoulder.y + ny * topHalf * 0.35f),
            radius = topHalf * 1.4f
        ),
        radius = topHalf,
        center = shoulder
    )

    // Glowing orange-red anatomical muscle patches (lower back + abs/obliques!)
    if (glow) {
        val mStart = Offset(hip.x + dx * 0.22f, hip.y + dy * 0.22f)
        val mEnd = Offset(shoulder.x - dx * 0.16f, shoulder.y - dy * 0.16f)
        if (frontView) {
            drawOval(
                color = MannequinMuscleHot.copy(alpha = 0.92f),
                topLeft = Offset(mid.x - waistHalf * 0.55f, mid.y - len * 0.22f),
                size = Size(waistHalf * 1.10f, len * 0.44f)
            )
        } else {
            // Back erector strip (top side)
            val backStrip = Path().apply {
                moveTo(mStart.x + nx * botHalf * 0.85f, mStart.y + ny * botHalf * 0.85f)
                quadraticTo(
                    waist.x + dx * 0.18f + nx * waistHalf * 0.55f,
                    waist.y + dy * 0.18f + ny * waistHalf * 0.55f,
                    mEnd.x + nx * topHalf * 0.72f,
                    mEnd.y + ny * topHalf * 0.72f
                )
                lineTo(mEnd.x + nx * topHalf * 0.38f, mEnd.y + ny * topHalf * 0.38f)
                quadraticTo(
                    waist.x + dx * 0.18f + nx * waistHalf * 0.20f,
                    waist.y + dy * 0.18f + ny * waistHalf * 0.20f,
                    mStart.x + nx * botHalf * 0.48f,
                    mStart.y + ny * botHalf * 0.48f
                )
                close()
            }
            // Abdominal / oblique strip (bottom side)
            val absStrip = Path().apply {
                moveTo(mStart.x - nx * botHalf * 0.85f, mStart.y - ny * botHalf * 0.85f)
                quadraticTo(
                    waist.x + dx * 0.18f - nx * waistHalf * 0.45f,
                    waist.y + dy * 0.18f - ny * waistHalf * 0.45f,
                    mEnd.x - nx * topHalf * 0.78f,
                    mEnd.y - ny * topHalf * 0.78f
                )
                lineTo(mEnd.x - nx * topHalf * 0.32f, mEnd.y - ny * topHalf * 0.32f)
                quadraticTo(
                    waist.x + dx * 0.18f - nx * waistHalf * 0.14f,
                    waist.y + dy * 0.18f - ny * waistHalf * 0.14f,
                    mStart.x - nx * botHalf * 0.42f,
                    mStart.y - ny * botHalf * 0.42f
                )
                close()
            }
            drawPath(backStrip, MannequinMuscleHot.copy(alpha = 0.94f))
            drawPath(absStrip, MannequinMuscleCore.copy(alpha = 0.95f))
        }
    }

    // Matte dark charcoal compression shorts at hip/pelvis
    val shortsBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF51555D), MannequinShorts, MannequinShortsDark),
        start = Offset(hip.x + nx * botHalf, hip.y + ny * botHalf),
        end = Offset(hip.x - nx * botHalf, hip.y - ny * botHalf)
    )
    drawCircle(brush = shortsBrush, radius = botHalf * 1.12f, center = hip)
    // Suppress unused param warning while keeping API identical
    if (shirtColor == Color.Transparent) return
}

/**
 * Clean sculpted mannequin foot (no cartoony chunky sneaker stripes).
 */
internal fun DrawScope.drawCartoonSneaker(
    ankle: Offset,
    facingRight: Boolean = true,
    scale: Float = 1f,
    fill: Color = MannequinMid
) {
    val dir = if (facingRight) 1f else -1f
    val u = cUnit() * scale
    val footW = u * 2.15f
    val footH = u * 0.85f
    val toeTip = Offset(ankle.x + dir * footW * 0.72f, ankle.y + footH * 0.25f)
    val heel = Offset(ankle.x - dir * footW * 0.28f, ankle.y + footH * 0.05f)
    val footBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFF0F2F5), fill, MannequinShade),
        start = Offset(ankle.x, ankle.y - footH * 0.5f),
        end = Offset(ankle.x, ankle.y + footH * 0.6f)
    )
    drawLine(brush = footBrush, start = heel, end = toeTip, strokeWidth = footH, cap = StrokeCap.Round)
}

internal fun DrawScope.drawCartoonHand(
    wrist: Offset,
    radius: Float = cUnit() * 0.55f,
    fill: Color = MannequinMid
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF2F4F7), fill, MannequinShade),
            center = Offset(wrist.x - radius * 0.25f, wrist.y - radius * 0.25f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = wrist
    )
}

/**
 * Smooth featureless 3D-shaded matte mannequin egg head (exact match to
 * the silver anatomical figure reference image).
 */
internal fun DrawScope.drawCartoonHead(
    center: Offset,
    r: Float = cUnit() * 1.65f,
    facingRight: Boolean = true,
    frontView: Boolean = false,
    effort: Float = 0f,
    lookY: Float = 0f
) {
    val dir = if (facingRight) 1f else -1f

    // Sculpted neck connecting smoothly to shoulders
    val neckEnd = Offset(center.x - (if (frontView) 0f else dir * r * 0.22f), center.y + r * 1.18f)
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFEBECEF), MannequinMid, MannequinShade),
            start = Offset(center.x - r * 0.35f, center.y),
            end = Offset(center.x + r * 0.35f, center.y + r * 0.8f)
        ),
        start = center,
        end = neckEnd,
        strokeWidth = r * 0.66f,
        cap = StrokeCap.Round
    )

    // Smooth oval mannequin head
    val ovalW = if (frontView) r * 1.72f else r * 1.88f
    val ovalH = r * 2.10f
    val headBrush = Brush.radialGradient(
        colors = listOf(Color(0xFFF7F8FA), MannequinLit, MannequinMid, MannequinShade),
        center = Offset(center.x + (if (frontView) -r * 0.25f else -dir * r * 0.22f), center.y - r * 0.38f),
        radius = r * 1.45f
    )
    drawOval(
        brush = headBrush,
        topLeft = Offset(center.x - ovalW * 0.5f, center.y - ovalH * 0.5f),
        size = Size(ovalW, ovalH)
    )

    // Subtle contoured brow/jaw shadow line for 3D depth without drawing cartoon eyes
    if (!frontView) {
        drawArc(
            color = MannequinShade.copy(alpha = 0.45f + effort * 0.08f),
            startAngle = if (facingRight) 15f else 115f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = Offset(center.x - ovalW * 0.45f, center.y - ovalH * 0.42f + lookY * 2f),
            size = Size(ovalW * 0.90f, ovalH * 0.84f),
            style = Stroke(width = (r * 0.07f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Clean directional motion arrow (solid for mannequin, dashed teal for face guides).
 */
internal fun DrawScope.drawCartoonMotionArrow(
    start: Offset,
    end: Offset,
    curve: Float = 0f,
    color: Color = MannequinMuscleHot,
    strokeMult: Float = 0.38f,
    dashed: Boolean = false
) {
    val mid = Offset((start.x + end.x) * 0.5f, (start.y + end.y) * 0.5f)
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val ctrl = Offset(mid.x + nx * curve, mid.y + ny * curve)
    val sw = (cUnit() * strokeMult).coerceIn(2f, 5f)

    val p = Path().apply {
        moveTo(start.x, start.y)
        quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
    }
    val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(sw * 2.2f, sw * 1.6f), 0f) else null
    drawPath(
        p,
        color.copy(alpha = if (dashed) 0.95f else 0.72f),
        style = Stroke(width = sw, cap = StrokeCap.Round, pathEffect = effect)
    )

    val angle = atan2(end.y - ctrl.y, end.x - ctrl.x)
    val headLen = sw * 2.5f
    val a1 = Offset(end.x - headLen * cos(angle - 0.55f), end.y - headLen * sin(angle - 0.55f))
    val a2 = Offset(end.x - headLen * cos(angle + 0.55f), end.y - headLen * sin(angle + 0.55f))
    val headPath = Path().apply {
        moveTo(a1.x, a1.y)
        lineTo(end.x, end.y)
        lineTo(a2.x, a2.y)
    }
    drawPath(headPath, color.copy(alpha = 0.95f), style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

internal fun DrawScope.drawCartoonBarbell(center: Offset, plateRadius: Float = cUnit() * 2.15f) {
    val halfW = size.width * 0.085f
    val barSw = (cUnit() * 0.50f).coerceAtLeast(3f)
    drawLine(MannequinPropLight, Offset(center.x - halfW, center.y), Offset(center.x + halfW, center.y), strokeWidth = barSw, cap = StrokeCap.Round)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF5A5E6A), Color(0xFF2B2D34)),
            center = Offset(center.x - plateRadius * 0.3f, center.y - plateRadius * 0.3f),
            radius = plateRadius * 1.3f
        ),
        radius = plateRadius,
        center = center
    )
    drawCircle(MannequinMuscleHot.copy(alpha = 0.65f), radius = plateRadius * 0.76f, center = center, style = Stroke(width = 2f))
    drawCircle(ForgeWhite, radius = plateRadius * 0.24f, center = center)
}

internal fun DrawScope.drawCartoonDumbbell(center: Offset, scale: Float = 1f) {
    val u = cUnit() * scale
    val plateW = u * 1.05f
    val plateH = u * 1.85f
    val gap = u * 0.60f
    drawLine(MannequinPropLight, Offset(center.x - gap, center.y), Offset(center.x + gap, center.y), strokeWidth = u * 0.48f, cap = StrokeCap.Round)
    listOf(-gap - plateW * 0.45f, gap - plateW * 0.55f).forEach { ox ->
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF5E626F), Color(0xFF292B31))),
            topLeft = Offset(center.x + ox, center.y - plateH * 0.5f),
            size = Size(plateW, plateH),
            cornerRadius = CornerRadius(5f, 5f)
        )
    }
}

internal fun DrawScope.drawCartoonBench(leftX: Float, rightX: Float, topY: Float) {
    val fy = cFloorY()
    val u = cUnit()
    drawLine(MannequinProp, Offset(leftX + (rightX - leftX) * 0.16f, topY + u * 0.5f), Offset(leftX + (rightX - leftX) * 0.16f, fy), strokeWidth = u * 0.7f, cap = StrokeCap.Round)
    drawLine(MannequinProp, Offset(rightX - (rightX - leftX) * 0.16f, topY + u * 0.5f), Offset(rightX - (rightX - leftX) * 0.16f, fy), strokeWidth = u * 0.7f, cap = StrokeCap.Round)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF474A54), Color(0xFF282A31))),
        topLeft = Offset(leftX, topY - u * 0.45f),
        size = Size(rightX - leftX, u * 1.1f),
        cornerRadius = CornerRadius(u * 0.45f, u * 0.45f)
    )
    drawLine(ForgeRed.copy(alpha = 0.5f), Offset(leftX + u * 0.4f, topY + u * 0.35f), Offset(rightX - u * 0.4f, topY + u * 0.35f), strokeWidth = 2f, cap = StrokeCap.Round)
}

internal fun DrawScope.drawCartoonWall(x: Float) {
    val fy = cFloorY()
    val wallW = cUnit() * 1.8f
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF1D1F24), Color(0xFF343742))),
        topLeft = Offset(x - wallW, size.height * 0.06f),
        size = Size(wallW, fy - size.height * 0.06f)
    )
}

internal fun DrawScope.drawCartoonCableMachine(x: Float, topY: Float) {
    val fy = cFloorY()
    val u = cUnit()
    drawLine(MannequinProp, Offset(x, topY), Offset(x, fy), strokeWidth = u * 0.85f, cap = StrokeCap.Round)
    drawCircle(MannequinPropLight, u * 0.78f, Offset(x, topY))
    drawCircle(ForgeRedBright, u * 0.34f, Offset(x, topY))
}
