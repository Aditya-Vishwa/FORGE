package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.sin

// ============================================================================
// CLEAN FLAT-VECTOR FACE, JAWLINE & NECK ILLUSTRATIONS
// Matches reference style: crisp brown hair, sculpted cheekbone/jawline contour,
// natural realistic eyes/brows/lips, hands, and dashed teal directional arrows!
// ============================================================================

private fun DrawScope.drawVectorNeckAndShoulders(cx: Float, chinY: Float, r: Float, neckTintSide: Float = 0f) {
    val sw = (r * 0.048f).coerceIn(1.6f, 3.0f)
    val neckW = r * 0.48f
    val shoulderY = chinY + r * 0.62f

    // Clean neck + upper shoulder silhouette
    val path = Path().apply {
        moveTo(cx - r * 1.38f, size.height * 1.05f)
        quadraticTo(cx - r * 1.25f, shoulderY + r * 0.04f, cx - neckW, shoulderY - r * 0.08f)
        quadraticTo(cx - neckW * 0.88f, chinY + r * 0.28f, cx - neckW * 0.90f, chinY - r * 0.28f)
        lineTo(cx + neckW * 0.90f, chinY - r * 0.28f)
        quadraticTo(cx + neckW * 0.88f, chinY + r * 0.28f, cx + neckW, shoulderY - r * 0.08f)
        quadraticTo(cx + r * 1.25f, shoulderY + r * 0.04f, cx + r * 1.38f, size.height * 1.05f)
        close()
    }
    drawPath(path, FaceGuideSkin)

    // Subtle under-chin shadow + neck tendon contour lines
    val shadow = Path().apply {
        moveTo(cx - neckW * 0.86f, chinY - r * 0.14f)
        quadraticTo(cx, chinY + r * 0.38f, cx + neckW * 0.86f, chinY - r * 0.14f)
        close()
    }
    drawPath(shadow, FaceGuideSkinShade.copy(alpha = 0.72f))

    if (neckTintSide != 0f) {
        val sx = cx + neckTintSide * neckW * 0.62f
        drawOval(
            color = FaceGuideTeal.copy(alpha = 0.24f),
            topLeft = Offset(sx - r * 0.20f, chinY + r * 0.06f),
            size = Size(r * 0.40f, r * 0.56f)
        )
    }

    drawPath(path, FaceGuideInk, style = Stroke(width = sw, join = StrokeJoin.Round, cap = StrokeCap.Round))
    // Collarbone contour ticks
    drawLine(FaceGuideContour, Offset(cx - r * 0.75f, shoulderY + r * 0.16f), Offset(cx - r * 0.22f, shoulderY + r * 0.26f), strokeWidth = sw * 0.8f, cap = StrokeCap.Round)
    drawLine(FaceGuideContour, Offset(cx + r * 0.75f, shoulderY + r * 0.16f), Offset(cx + r * 0.22f, shoulderY + r * 0.26f), strokeWidth = sw * 0.8f, cap = StrokeCap.Round)
}

private fun DrawScope.drawVectorHandAtTemple(side: Float, cx: Float, cy: Float, r: Float, liftY: Float = 0f) {
    val sw = (r * 0.044f).coerceIn(1.5f, 2.8f)
    val palmX = cx + side * r * 1.00f
    val palmY = cy + r * 0.26f - liftY
    val palm = Path().apply {
        moveTo(palmX - side * r * 0.10f, size.height * 1.06f)
        lineTo(palmX - side * r * 0.10f, palmY + r * 0.18f)
        // Outer index & middle fingers pointing cleanly along temple
        lineTo(cx + side * r * 0.76f, cy - r * 0.34f - liftY)
        quadraticTo(cx + side * r * 0.86f, cy - r * 0.42f - liftY, cx + side * r * 0.90f, cy - r * 0.24f - liftY)
        lineTo(cx + side * r * 1.02f, cy - r * 0.32f - liftY)
        quadraticTo(cx + side * r * 1.12f, cy - r * 0.36f - liftY, cx + side * r * 1.10f, cy - r * 0.12f - liftY)
        lineTo(cx + side * r * 1.18f, palmY + r * 0.25f)
        lineTo(cx + side * r * 1.24f, size.height * 1.06f)
        close()
    }
    drawPath(palm, FaceGuideSkin)
    drawPath(palm, FaceGuideInk, style = Stroke(width = sw, join = StrokeJoin.Round, cap = StrokeCap.Round))
    // Finger separation line
    drawLine(
        FaceGuideInk,
        Offset(cx + side * r * 0.90f, cy - r * 0.22f - liftY),
        Offset(cx + side * r * 0.96f, palmY + r * 0.20f),
        strokeWidth = sw * 0.78f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawVectorFrontFace(
    cx: Float,
    cy: Float,
    r: Float,
    tiltDeg: Float = 0f,
    turnX: Float = 0f,
    cheekPuffL: Float = 0f,
    cheekPuffR: Float = 0f,
    cheekSuck: Float = 0f,
    cheekLift: Float = 0f,
    browLift: Float = 0f,
    eyeSqueeze: Float = 0f,
    mouthMode: String = "neutral", // neutral, smile, big_smile, o, e, fish, kiss
    showTempleHands: Boolean = false,
    handLiftY: Float = 0f,
    palmPressSide: Float = 0f,
    neckTintSide: Float = 0f,
    jawHighlight: Boolean = false
) {
    val sw = (r * 0.048f).coerceIn(1.6f, 3.0f)
    val chinY = cy + r * 1.02f

    drawVectorNeckAndShoulders(cx, chinY, r, neckTintSide)

    rotate(degrees = tiltDeg, pivot = Offset(cx, cy + r * 0.95f)) {
        // Ears
        listOf(-1f, 1f).forEach { s ->
            val ear = Path().apply {
                moveTo(cx + s * r * 0.78f, cy - r * 0.14f)
                quadraticTo(cx + s * r * 0.96f, cy - r * 0.12f, cx + s * r * 0.92f, cy + r * 0.16f)
                quadraticTo(cx + s * r * 0.88f, cy + r * 0.36f, cx + s * r * 0.74f, cy + r * 0.34f)
                close()
            }
            drawPath(ear, FaceGuideSkinShade)
            drawPath(ear, FaceGuideInk, style = Stroke(width = sw, join = StrokeJoin.Round))
        }

        // Sculpted angular jawline & cheekbones (exact match to reference!)
        val jawWidthL = r * (0.76f + cheekPuffL * 0.24f - cheekSuck * 0.19f)
        val jawWidthR = r * (0.76f + cheekPuffR * 0.24f - cheekSuck * 0.19f)
        val facePath = Path().apply {
            moveTo(cx - r * 0.78f, cy - r * 0.45f)
            lineTo(cx + r * 0.78f, cy - r * 0.45f)
            // Right temple -> cheekbone -> sharp sculpted jaw angle -> chin
            quadraticTo(cx + jawWidthR * 1.04f, cy + r * 0.05f, cx + jawWidthR * 0.98f, cy + r * 0.46f)
            quadraticTo(cx + r * 0.70f, cy + r * 0.72f, cx + r * 0.28f, cy + r * 0.98f)
            quadraticTo(cx, cy + r * 1.06f, cx - r * 0.28f, cy + r * 0.98f)
            quadraticTo(cx - r * 0.70f, cy + r * 0.72f, cx - jawWidthL * 0.98f, cy + r * 0.46f)
            quadraticTo(cx - jawWidthL * 1.04f, cy + r * 0.05f, cx - r * 0.78f, cy - r * 0.45f)
            close()
        }
        drawPath(facePath, FaceGuideSkin)

        // Sculpted cheekbone / jaw hollow shading
        listOf(-1f, 1f).forEach { s ->
            val cheekHollow = Path().apply {
                moveTo(cx + s * r * 0.72f, cy + r * 0.10f)
                quadraticTo(cx + s * r * 0.48f, cy + r * 0.42f, cx + s * r * 0.60f, cy + r * 0.68f)
                lineTo(cx + s * r * 0.76f, cy + r * 0.46f)
                close()
            }
            drawPath(cheekHollow, FaceGuideSkinShade.copy(alpha = 0.62f + cheekSuck * 0.25f - cheekLift * 0.15f))
        }

        if (jawHighlight) {
            drawPath(
                Path().apply {
                    moveTo(cx - r * 0.72f, cy + r * 0.48f)
                    quadraticTo(cx - r * 0.32f, cy + r * 0.96f, cx, cy + r * 1.01f)
                    quadraticTo(cx + r * 0.32f, cy + r * 0.96f, cx + r * 0.72f, cy + r * 0.48f)
                },
                FaceGuideTeal.copy(alpha = 0.85f),
                style = Stroke(width = sw * 1.6f, cap = StrokeCap.Round)
            )
        }

        drawPath(facePath, FaceGuideInk, style = Stroke(width = sw, join = StrokeJoin.Round))

        // Styled brown masculine hair swoop (exact match to reference!)
        val hair = Path().apply {
            moveTo(cx - r * 0.76f, cy - r * 0.22f)
            lineTo(cx - r * 0.84f, cy - r * 0.56f)
            cubicTo(cx - r * 1.08f, cy - r * 0.66f, cx - r * 1.12f, cy - r * 0.92f, cx - r * 0.86f, cy - r * 0.92f)
            cubicTo(cx - r * 0.74f, cy - r * 1.24f, cx - r * 0.18f, cy - r * 1.32f, cx + r * 0.34f, cy - r * 1.22f)
            cubicTo(cx + r * 0.84f, cy - r * 1.12f, cx + r * 0.96f, cy - r * 0.68f, cx + r * 0.84f, cy - r * 0.22f)
            lineTo(cx + r * 0.74f, cy - r * 0.24f)
            lineTo(cx + r * 0.70f, cy - r * 0.66f)
            quadraticTo(cx + r * 0.12f, cy - r * 0.78f, cx - r * 0.68f, cy - r * 0.64f)
            lineTo(cx - r * 0.70f, cy - r * 0.24f)
            close()
        }
        drawPath(hair, FaceGuideHair)
        drawPath(hair, FaceGuideInk, style = Stroke(width = sw, join = StrokeJoin.Round))

        // Shifting inner features for rotation (`turnX`)
        val fx = cx + turnX * r * 0.30f
        val eyeOff = r * 0.34f
        val eyeY = cy - r * 0.08f

        // Sharp masculine eyebrows
        val browY = eyeY - r * (0.20f + browLift * 0.12f - eyeSqueeze * 0.05f)
        listOf(-1f, 1f).forEach { s ->
            val brow = Path().apply {
                moveTo(fx + s * (eyeOff + r * 0.22f), browY - r * 0.02f)
                quadraticTo(fx + s * eyeOff, browY - r * (0.09f + browLift * 0.06f), fx + s * (eyeOff - r * 0.20f), browY + r * 0.04f)
                lineTo(fx + s * (eyeOff - r * 0.20f), browY + r * 0.10f)
                quadraticTo(fx + s * eyeOff, browY - r * 0.01f, fx + s * (eyeOff + r * 0.22f), browY + r * 0.03f)
                close()
            }
            drawPath(brow, FaceGuideHairDark)
        }

        // Realistic almond eyes with iris & catchlight (or squeezed shut lines)
        listOf(-1f, 1f).forEach { s ->
            val ex = fx + s * eyeOff
            if (eyeSqueeze > 0.45f) {
                val sq = Path().apply {
                    moveTo(ex - r * 0.16f, eyeY + r * 0.02f)
                    quadraticTo(ex, eyeY + r * 0.10f, ex + r * 0.16f, eyeY + r * 0.02f)
                }
                drawPath(sq, FaceGuideInk, style = Stroke(width = sw * 1.1f, cap = StrokeCap.Round))
            } else {
                val eh = r * (0.14f - eyeSqueeze * 0.07f)
                val eyePath = Path().apply {
                    moveTo(ex - r * 0.18f, eyeY)
                    quadraticTo(ex, eyeY - eh, ex + r * 0.18f, eyeY)
                    quadraticTo(ex, eyeY + eh * 0.85f, ex - r * 0.18f, eyeY)
                    close()
                }
                drawPath(eyePath, Color.White)
                drawCircle(Color(0xFF495663), r * 0.072f, Offset(ex + turnX * r * 0.03f, eyeY))
                drawCircle(FaceGuideInk, r * 0.040f, Offset(ex + turnX * r * 0.03f, eyeY))
                drawCircle(Color.White, r * 0.018f, Offset(ex - r * 0.02f + turnX * r * 0.03f, eyeY - r * 0.02f))
                drawPath(eyePath, FaceGuideInk, style = Stroke(width = sw * 0.78f))
                // Crisp upper lash accent
                drawLine(FaceGuideInk, Offset(ex - r * 0.19f, eyeY), Offset(ex + r * 0.19f, eyeY - r * 0.01f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            }
        }

        // Cheek puff arcs
        if (cheekPuffL > 0.25f) {
            drawCircle(FaceGuideContour.copy(alpha = 0.22f + cheekPuffL * 0.2f), r * 0.26f, Offset(fx - r * 0.56f, cy + r * 0.30f))
        }
        if (cheekPuffR > 0.25f) {
            drawCircle(FaceGuideContour.copy(alpha = 0.22f + cheekPuffR * 0.2f), r * 0.26f, Offset(fx + r * 0.56f, cy + r * 0.30f))
        }

        // Refined straight nose bridge + nostril marks
        drawLine(FaceGuideContour, Offset(fx - r * 0.07f, eyeY + r * 0.08f), Offset(fx - r * 0.09f, cy + r * 0.28f), strokeWidth = sw * 0.65f, cap = StrokeCap.Round)
        drawLine(FaceGuideInk, Offset(fx - r * 0.10f, cy + r * 0.30f), Offset(fx - r * 0.03f, cy + r * 0.33f), strokeWidth = sw * 0.7f, cap = StrokeCap.Round)
        drawLine(FaceGuideInk, Offset(fx + r * 0.10f, cy + r * 0.30f), Offset(fx + r * 0.03f, cy + r * 0.33f), strokeWidth = sw * 0.7f, cap = StrokeCap.Round)

        // Contoured natural lips / mouth expressions
        val mY = cy + r * 0.56f
        when (mouthMode) {
            "o" -> {
                drawOval(FaceGuideInk, Offset(fx - r * 0.14f, mY - r * 0.15f), Size(r * 0.28f, r * 0.34f))
                drawOval(FaceGuideLip, Offset(fx - r * 0.16f, mY - r * 0.17f), Size(r * 0.32f, r * 0.38f), style = Stroke(sw * 1.1f))
                drawOval(FaceGuideInk, Offset(fx - r * 0.13f, mY - r * 0.14f), Size(r * 0.26f, r * 0.32f), style = Stroke(sw * 0.7f))
            }
            "e" -> {
                drawRoundRect(FaceGuideInk, Offset(fx - r * 0.32f, mY - r * 0.08f), Size(r * 0.64f, r * 0.19f), CornerRadius(r * 0.08f, r * 0.08f))
                drawRoundRect(Color.White, Offset(fx - r * 0.26f, mY - r * 0.04f), Size(r * 0.52f, r * 0.10f), CornerRadius(4f, 4f))
                drawLine(FaceGuideLip, Offset(fx - r * 0.30f, mY + r * 0.13f), Offset(fx + r * 0.30f, mY + r * 0.13f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            }
            "big_smile" -> {
                val smile = Path().apply {
                    moveTo(fx - r * 0.32f, mY - r * 0.04f)
                    quadraticTo(fx, mY + r * 0.22f, fx + r * 0.32f, mY - r * 0.04f)
                }
                drawPath(smile, Color.White, style = Stroke(width = sw * 2.2f, cap = StrokeCap.Round))
                drawPath(smile, FaceGuideInk, style = Stroke(width = sw * 0.9f, cap = StrokeCap.Round))
            }
            "fish", "kiss" -> {
                drawOval(FaceGuideLip, Offset(fx - r * 0.15f, mY - r * 0.09f), Size(r * 0.30f, r * 0.18f))
                drawOval(FaceGuideInk, Offset(fx - r * 0.15f, mY - r * 0.09f), Size(r * 0.30f, r * 0.18f), style = Stroke(sw * 0.8f))
                drawLine(FaceGuideInk, Offset(fx - r * 0.08f, mY), Offset(fx + r * 0.08f, mY), strokeWidth = sw * 0.7f, cap = StrokeCap.Round)
            }
            "smile" -> {
                drawLine(FaceGuideLip, Offset(fx - r * 0.22f, mY), Offset(fx + r * 0.22f, mY), strokeWidth = sw * 1.4f, cap = StrokeCap.Round)
                drawPath(
                    Path().apply {
                        moveTo(fx - r * 0.24f, mY - r * 0.02f)
                        quadraticTo(fx, mY + r * 0.11f, fx + r * 0.24f, mY - r * 0.02f)
                    },
                    FaceGuideInk,
                    style = Stroke(width = sw * 0.9f, cap = StrokeCap.Round)
                )
            }
            else -> {
                drawLine(FaceGuideLip, Offset(fx - r * 0.24f, mY + r * 0.03f), Offset(fx + r * 0.24f, mY + r * 0.03f), strokeWidth = sw * 1.6f, cap = StrokeCap.Round)
                drawLine(FaceGuideInk, Offset(fx - r * 0.26f, mY), Offset(fx + r * 0.26f, mY), strokeWidth = sw * 0.95f, cap = StrokeCap.Round)
            }
        }

        if (showTempleHands) {
            drawVectorHandAtTemple(-1f, cx, cy, r, handLiftY)
            drawVectorHandAtTemple(1f, cx, cy, r, handLiftY)
        }

        if (palmPressSide != 0f) {
            drawVectorHandAtTemple(palmPressSide, cx, cy + r * 0.18f, r, 0f)
            val ax = cx + palmPressSide * r * 1.18f
            drawCartoonMotionArrow(Offset(ax + palmPressSide * r * 0.34f, cy), Offset(ax - palmPressSide * r * 0.04f, cy), 0f, FaceGuideTeal, 0.34f, dashed = true)
        }
    }
}

private fun DrawScope.drawVectorSideProfile(
    cx: Float,
    cy: Float,
    r: Float,
    headTiltDeg: Float = 0f,
    retractX: Float = 0f,
    jawJutX: Float = 0f,
    kissLips: Boolean = false,
    showTongueRoof: Boolean = false,
    jawHighlight: Boolean = false,
    neckFrontTint: Boolean = false
) {
    val sw = (r * 0.048f).coerceIn(1.6f, 3.0f)
    val chinY = cy + r * 1.00f
    drawVectorNeckAndShoulders(cx - r * 0.12f, chinY, r * 0.96f, if (neckFrontTint) 1f else 0f)

    val neckPivot = Offset(cx - r * 0.18f - retractX * r * 0.16f, cy + r * 0.72f)
    val hx = cx - retractX * r * 0.22f
    rotate(degrees = headTiltDeg, pivot = neckPivot) {
        val jawShift = jawJutX * r * 0.22f
        val profile = Path().apply {
            moveTo(hx - r * 0.70f, cy + r * 0.28f)
            cubicTo(hx - r * 0.94f, cy - r * 0.58f, hx - r * 0.32f, cy - r * 1.06f, hx + r * 0.28f, cy - r * 0.96f)
            cubicTo(hx + r * 0.72f, cy - r * 0.84f, hx + r * 0.78f, cy - r * 0.42f, hx + r * 0.74f, cy - r * 0.06f)
            lineTo(hx + r * 1.06f, cy + r * 0.20f) // sculpted straight nose
            lineTo(hx + r * 0.78f, cy + r * 0.28f)
            lineTo(hx + r * (if (kissLips) 0.96f else 0.82f), cy + r * 0.43f)
            lineTo(hx + r * (if (kissLips) 0.92f else 0.80f) + jawShift, cy + r * 0.58f)
            quadraticTo(hx + r * 0.84f + jawShift, cy + r * 0.90f, hx + r * 0.46f + jawShift, cy + r * 0.92f)
            lineTo(hx - r * 0.20f, cy + r * 0.80f)
            close()
        }
        drawPath(profile, FaceGuideSkin)
        drawPath(
            Path().apply {
                moveTo(hx - r * 0.12f, cy + r * 0.48f)
                quadraticTo(hx + r * 0.14f, cy + r * 0.84f, hx + r * 0.58f + jawShift, cy + r * 0.88f)
            },
            if (jawHighlight) FaceGuideTeal else FaceGuideContour,
            style = Stroke(width = sw * (if (jawHighlight) 1.7f else 1.2f), cap = StrokeCap.Round)
        )
        drawPath(profile, FaceGuideInk, style = Stroke(width = sw, join = StrokeJoin.Round))

        // Styled brown hair
        val hair = Path().apply {
            moveTo(hx - r * 0.76f, cy + r * 0.22f)
            cubicTo(hx - r * 1.02f, cy - r * 0.68f, hx - r * 0.34f, cy - r * 1.18f, hx + r * 0.36f, cy - r * 1.04f)
            quadraticTo(hx + r * 0.84f, cy - r * 0.94f, hx + r * 0.78f, cy - r * 0.46f)
            quadraticTo(hx + r * 0.20f, cy - r * 0.62f, hx - r * 0.24f, cy - r * 0.24f)
            lineTo(hx - r * 0.48f, cy + r * 0.22f)
            close()
        }
        drawPath(hair, FaceGuideHair)
        drawPath(hair, FaceGuideInk, style = Stroke(width = sw, join = StrokeJoin.Round))

        // Ear
        drawCircle(FaceGuideSkinShade, r * 0.18f, Offset(hx - r * 0.26f, cy + r * 0.10f))
        drawCircle(FaceGuideInk, r * 0.18f, Offset(hx - r * 0.26f, cy + r * 0.10f), style = Stroke(sw * 0.85f))

        // Side eye & sharp brow
        drawLine(FaceGuideHairDark, Offset(hx + r * 0.32f, cy - r * 0.24f), Offset(hx + r * 0.66f, cy - r * 0.20f), strokeWidth = sw * 1.4f, cap = StrokeCap.Round)
        drawOval(Color.White, Offset(hx + r * 0.40f, cy - r * 0.12f), Size(r * 0.22f, r * 0.15f))
        drawCircle(FaceGuideInk, r * 0.055f, Offset(hx + r * 0.54f, cy - r * 0.04f))
        drawLine(FaceGuideInk, Offset(hx + r * 0.38f, cy - r * 0.11f), Offset(hx + r * 0.64f, cy - r * 0.10f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)

        if (showTongueRoof) {
            drawRoundRect(
                color = Color(0xFF421A1F),
                topLeft = Offset(hx + r * 0.18f, cy + r * 0.34f),
                size = Size(r * 0.48f, r * 0.24f),
                cornerRadius = CornerRadius(r * 0.10f, r * 0.10f)
            )
            val tongue = Path().apply {
                moveTo(hx + r * 0.20f, cy + r * 0.52f)
                quadraticTo(hx + r * 0.42f, cy + r * 0.28f, hx + r * 0.62f, cy + r * 0.40f)
                lineTo(hx + r * 0.60f, cy + r * 0.54f)
                close()
            }
            drawPath(tongue, FaceGuideTongue)
            drawCartoonMotionArrow(
                Offset(hx + r * 0.42f, cy + r * 0.68f),
                Offset(hx + r * 0.42f, cy + r * 0.34f),
                0f,
                FaceGuideTeal,
                0.28f,
                dashed = true
            )
        }
    }
}

// ============================================================================
// 15 FACE, JAWLINE & NECK ANIMATIONS (Clean Vector Guide Style + Dashed Teal Arrows)
// ============================================================================

internal fun DrawScope.drawCheekLift(rep: Float) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.28f
    drawVectorFrontFace(cx, cy, r, cheekLift = rep, mouthMode = if (rep > 0.35f) "big_smile" else "smile", jawHighlight = rep > 0.4f)
    drawCartoonMotionArrow(Offset(cx - r * 0.36f, cy + r * 0.52f), Offset(cx - r * 0.22f, cy - r * 0.46f), curve = r * 0.28f, color = FaceGuideTeal, dashed = true)
    drawCartoonMotionArrow(Offset(cx + r * 0.36f, cy + r * 0.52f), Offset(cx + r * 0.22f, cy - r * 0.46f), curve = -r * 0.28f, color = FaceGuideTeal, dashed = true)
}

internal fun DrawScope.drawCheekPuff(p: Float) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.28f
    val wave = sin(p * 2f * PI.toFloat())
    val puffL = (-wave).coerceIn(0f, 1f)
    val puffR = wave.coerceIn(0f, 1f)
    drawVectorFrontFace(cx, cy, r, cheekPuffL = puffL, cheekPuffR = puffR, mouthMode = "kiss")
    if (puffR > puffL) {
        drawCartoonMotionArrow(Offset(cx - r * 0.28f, cy + r * 0.28f), Offset(cx + r * 0.68f, cy + r * 0.28f), curve = r * 0.12f, color = FaceGuideTeal, dashed = true)
    } else {
        drawCartoonMotionArrow(Offset(cx + r * 0.28f, cy + r * 0.28f), Offset(cx - r * 0.68f, cy + r * 0.28f), curve = -r * 0.12f, color = FaceGuideTeal, dashed = true)
    }
}

internal fun DrawScope.drawBrowLift(rep: Float) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.28f
    drawVectorFrontFace(cx, cy, r, browLift = rep, showTempleHands = true, handLiftY = rep * r * 0.08f, mouthMode = "neutral")
    drawCartoonMotionArrow(Offset(cx - r * 0.24f, cy - r * 0.14f), Offset(cx - r * 0.16f, cy - r * 0.56f), curve = r * 0.14f, color = FaceGuideTeal, dashed = true)
    drawCartoonMotionArrow(Offset(cx + r * 0.24f, cy - r * 0.14f), Offset(cx + r * 0.16f, cy - r * 0.56f), curve = -r * 0.14f, color = FaceGuideTeal, dashed = true)
}

internal fun DrawScope.drawEyeSqueeze(rep: Float) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.28f
    drawVectorFrontFace(cx, cy, r, eyeSqueeze = rep, mouthMode = if (rep > 0.5f) "neutral" else "smile")
    drawCartoonMotionArrow(Offset(cx - r * 0.58f, cy - r * 0.08f), Offset(cx - r * 0.36f, cy - r * 0.08f), 0f, FaceGuideTeal, 0.30f, dashed = true)
    drawCartoonMotionArrow(Offset(cx + r * 0.58f, cy - r * 0.08f), Offset(cx + r * 0.36f, cy - r * 0.08f), 0f, FaceGuideTeal, 0.30f, dashed = true)
}

internal fun DrawScope.drawFishFace(rep: Float) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.28f
    drawVectorFrontFace(cx, cy, r, cheekSuck = rep, mouthMode = "fish", jawHighlight = rep > 0.35f)
    drawCartoonMotionArrow(Offset(cx - r * 1.15f, cy + r * 0.24f), Offset(cx - r * 0.66f, cy + r * 0.24f), 0f, FaceGuideTeal, 0.34f, dashed = true)
    drawCartoonMotionArrow(Offset(cx + r * 1.15f, cy + r * 0.24f), Offset(cx + r * 0.66f, cy + r * 0.24f), 0f, FaceGuideTeal, 0.34f, dashed = true)
}

internal fun DrawScope.drawChinLift(rep: Float) {
    val cx = size.width * 0.48f
    val cy = size.height * 0.46f
    val r = size.minDimension * 0.27f
    drawVectorSideProfile(cx, cy, r, headTiltDeg = -rep * 28f, kissLips = rep > 0.35f, jawHighlight = true, neckFrontTint = rep > 0.2f)
    drawCartoonMotionArrow(Offset(cx + r * 1.12f, cy + r * 0.36f), Offset(cx + r * 0.90f, cy - r * 0.48f), curve = r * 0.24f, color = FaceGuideTeal, dashed = true)
}

internal fun DrawScope.drawMewing(p: Float) {
    val cx = size.width * 0.48f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.28f
    val pulse = 0.5f + 0.5f * sin(p * 2f * PI.toFloat())
    drawVectorSideProfile(cx, cy, r, showTongueRoof = true, jawHighlight = true, neckFrontTint = pulse > 0.4f)
}

internal fun DrawScope.drawVowelStretch(p: Float) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.28f
    val isO = p < 0.5f
    drawVectorFrontFace(cx, cy, r, mouthMode = if (isO) "o" else "e", jawHighlight = true)
    if (isO) {
        drawCartoonMotionArrow(Offset(cx - r * 1.08f, cy + r * 0.35f), Offset(cx - r * 1.08f, cy + r * 0.85f), 0f, FaceGuideTeal, 0.38f, dashed = false)
        drawCartoonMotionArrow(Offset(cx + r * 1.08f, cy + r * 0.35f), Offset(cx + r * 1.08f, cy + r * 0.85f), 0f, FaceGuideTeal, 0.38f, dashed = false)
    } else {
        drawCartoonMotionArrow(Offset(cx - r * 0.45f, cy + r * 0.56f), Offset(cx - r * 0.96f, cy + r * 0.56f), 0f, FaceGuideTeal, 0.32f, dashed = true)
        drawCartoonMotionArrow(Offset(cx + r * 0.45f, cy + r * 0.56f), Offset(cx + r * 0.96f, cy + r * 0.56f), 0f, FaceGuideTeal, 0.32f, dashed = true)
    }
}

internal fun DrawScope.drawJawJut(rep: Float) {
    val cx = size.width * 0.46f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.27f
    drawVectorSideProfile(cx, cy, r, jawJutX = rep, jawHighlight = true, neckFrontTint = rep > 0.35f)
    drawCartoonMotionArrow(Offset(cx + r * 0.72f, cy + r * 0.84f), Offset(cx + r * 1.34f, cy + r * 0.84f), 0f, FaceGuideTeal, 0.34f, dashed = true)
}

internal fun DrawScope.drawTonguePress(rep: Float) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.28f
    drawVectorFrontFace(cx, cy, r, mouthMode = "neutral", jawHighlight = rep > 0.2f, neckTintSide = 0f)
    drawCartoonMotionArrow(Offset(cx, cy + r * 1.24f), Offset(cx, cy + r * 0.76f), 0f, FaceGuideTeal, 0.38f, dashed = true)
}

internal fun DrawScope.drawChinTuck(rep: Float) {
    val cx = size.width * 0.52f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.27f
    drawVectorSideProfile(cx, cy, r, retractX = rep, jawHighlight = true, neckFrontTint = rep > 0.3f)
    drawCartoonMotionArrow(Offset(cx + r * 1.18f, cy + r * 0.62f), Offset(cx + r * 0.58f, cy + r * 0.62f), 0f, FaceGuideTeal, 0.36f, dashed = true)
}

internal fun DrawScope.drawSideNeckTilt(p: Float) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.46f
    val r = size.minDimension * 0.27f
    val swing = sin(p * 2f * PI.toFloat())
    drawVectorFrontFace(cx, cy, r, tiltDeg = swing * 24f, neckTintSide = if (swing >= 0f) -1f else 1f)
    if (swing >= 0f) {
        drawCartoonMotionArrow(Offset(cx + r * 0.28f, cy - r * 1.24f), Offset(cx + r * 0.94f, cy - r * 0.86f), curve = -r * 0.14f, color = FaceGuideTeal, dashed = true)
    } else {
        drawCartoonMotionArrow(Offset(cx - r * 0.28f, cy - r * 1.24f), Offset(cx - r * 0.94f, cy - r * 0.86f), curve = r * 0.14f, color = FaceGuideTeal, dashed = true)
    }
}

internal fun DrawScope.drawNeckRotation(p: Float) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.28f
    val turn = sin(p * 2f * PI.toFloat())
    drawVectorFrontFace(cx, cy, r, turnX = turn, neckTintSide = if (turn >= 0f) -1f else 1f)
    if (turn >= 0f) {
        drawCartoonMotionArrow(Offset(cx - r * 0.22f, cy + r * 0.08f), Offset(cx + r * 0.78f, cy + r * 0.08f), curve = r * 0.18f, color = FaceGuideTeal, dashed = true)
    } else {
        drawCartoonMotionArrow(Offset(cx + r * 0.22f, cy + r * 0.08f), Offset(cx - r * 0.78f, cy + r * 0.08f), curve = -r * 0.18f, color = FaceGuideTeal, dashed = true)
    }
}

internal fun DrawScope.drawNeckFlexion(p: Float) {
    val cx = size.width * 0.48f
    val cy = size.height * 0.46f
    val r = size.minDimension * 0.27f
    val nod = sin(p * 2f * PI.toFloat())
    drawVectorSideProfile(cx, cy, r, headTiltDeg = nod * 26f, neckFrontTint = nod < -0.2f)
    if (nod >= 0f) {
        drawCartoonMotionArrow(Offset(cx + r * 1.12f, cy + r * 0.04f), Offset(cx + r * 1.04f, cy + r * 0.78f), curve = r * 0.22f, color = FaceGuideTeal, dashed = true)
    } else {
        drawCartoonMotionArrow(Offset(cx + r * 1.05f, cy + r * 0.50f), Offset(cx + r * 0.94f, cy - r * 0.46f), curve = r * 0.24f, color = FaceGuideTeal, dashed = true)
    }
}

internal fun DrawScope.drawIsometricNeck(p: Float) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.27f
    val side = if (p < 0.5f) 1f else -1f
    drawVectorFrontFace(cx, cy, r, palmPressSide = side, neckTintSide = side)
}
