package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.exFloorY(): Float = size.height * 0.84f
internal fun DrawScope.exStrokeW(): Float = (size.minDimension * 0.055f).coerceIn(4f, 12f)

internal fun DrawScope.exFloor() {
    val y = exFloorY()
    drawLine(Color(0xFF3A3A3A), Offset(size.width * 0.08f, y), Offset(size.width * 0.92f, y), strokeWidth = 3f, cap = StrokeCap.Round)
}

internal fun DrawScope.exLimb(a: Offset, b: Offset, color: Color = ForgeWhite, mult: Float = 1f) {
    drawLine(color, a, b, strokeWidth = exStrokeW() * mult, cap = StrokeCap.Round)
}

internal fun DrawScope.exJoint(p: Offset, color: Color = ForgeRed, mult: Float = 0.65f) {
    drawCircle(color, radius = exStrokeW() * mult, center = p)
}

internal fun DrawScope.exHead(p: Offset, r: Float = exStrokeW() * 1.45f) {
    drawCircle(ForgeBlack, radius = r, center = p)
    drawCircle(ForgeWhite, radius = r, center = p, style = Stroke(width = exStrokeW() * 0.45f))
}

internal fun DrawScope.drawJumpingJack(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val hop = sin(rep * PI.toFloat()).coerceIn(0f, 1f) * h * 0.06f
    val cx = w * 0.50f
    val footSpread = w * (0.04f + rep * 0.16f)
    val hip = Offset(cx, fy - h * 0.42f - hop)
    val shoulder = Offset(cx, hip.y - h * 0.24f)
    val armAngle = (PI * 0.42 - rep * PI * 0.84).toFloat()
    val armLen = h * 0.24f
    val handL = Offset(shoulder.x - cos(armAngle) * armLen * 0.95f - w * 0.05f, shoulder.y + sin(armAngle) * armLen)
    val handR = Offset(shoulder.x + cos(armAngle) * armLen * 0.95f + w * 0.05f, shoulder.y + sin(armAngle) * armLen)
    val footL = Offset(cx - footSpread, fy - exStrokeW() * 0.3f - hop)
    val footR = Offset(cx + footSpread, fy - exStrokeW() * 0.3f - hop)

    exLimb(hip, footL, ForgeRed)
    exLimb(hip, footR, ForgeRed)
    exLimb(hip, shoulder, ForgeWhite, 1.15f)
    exLimb(shoulder, handL, ForgeRed)
    exLimb(shoulder, handR, ForgeRed)
    exJoint(shoulder, ForgeRed, 0.55f)
    exHead(Offset(cx, shoulder.y - h * 0.10f))
}

internal fun DrawScope.drawSitUp(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val foot = Offset(w * 0.78f, fy - exStrokeW() * 0.3f)
    val knee = Offset(w * 0.64f, fy - h * 0.26f)
    val hip = Offset(w * 0.46f, fy - exStrokeW() * 0.55f)
    // Torso angle rises from flat (~8°) to upright (~75°)
    val angle = (PI * 0.05 + rep * PI * 0.36).toFloat()
    val torsoLen = w * 0.28f
    val shoulder = Offset(hip.x - cos(angle) * torsoLen, hip.y - sin(angle) * torsoLen)
    val hd = Offset(shoulder.x - cos(angle) * w * 0.07f, shoulder.y - sin(angle) * w * 0.07f - h * 0.02f)
    val hand = Offset(shoulder.x + w * (0.04f + rep * 0.09f), shoulder.y - h * 0.04f)

    exLimb(foot, knee, ForgeWhite)
    exLimb(knee, hip, ForgeWhite)
    exLimb(hip, shoulder, ForgeRed, 1.2f)
    exLimb(shoulder, hand, ForgeWhite, 0.85f)
    exJoint(hip, ForgeRed)
    exHead(hd)
}

internal fun DrawScope.drawLegRaise(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val headPos = Offset(w * 0.18f, fy - h * 0.07f)
    val shoulder = Offset(w * 0.27f, fy - exStrokeW() * 0.6f)
    val hip = Offset(w * 0.48f, fy - exStrokeW() * 0.6f)
    val legAngle = (PI * 0.03 + rep * PI * 0.46).toFloat()
    val legLen = w * 0.34f
    val foot = Offset(hip.x + cos(legAngle) * legLen, hip.y - sin(legAngle) * legLen)

    // Core glow highlight
    drawLine(ForgeRed.copy(alpha = 0.20f + rep * 0.25f), shoulder, hip, strokeWidth = exStrokeW() * 2.2f, cap = StrokeCap.Round)
    exLimb(shoulder, hip, ForgeRed, 1.15f)
    exLimb(hip, foot, ForgeRed, 1.15f)
    exLimb(shoulder, Offset(shoulder.x - w * 0.09f, fy - exStrokeW() * 0.4f), ForgeWhite, 0.8f)
    exJoint(hip, ForgeWhite, 0.55f)
    exHead(headPos)
}

internal fun DrawScope.drawHighKnees(p: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val phase = sin(p * 2f * PI.toFloat())
    val lLift = (phase).coerceIn(0f, 1f)
    val rLift = (-phase).coerceIn(0f, 1f)
    val cx = w * 0.48f
    val hip = Offset(cx, fy - h * 0.44f)
    val shoulder = Offset(cx + w * 0.02f, hip.y - h * 0.24f)

    val lKnee = Offset(cx + w * (0.02f + lLift * 0.16f), fy - h * (0.24f + lLift * 0.18f))
    val lFoot = Offset(lKnee.x - w * 0.02f, lKnee.y + h * (0.22f - lLift * 0.06f))
    val rKnee = Offset(cx + w * (0.02f + rLift * 0.16f), fy - h * (0.24f + rLift * 0.18f))
    val rFoot = Offset(rKnee.x - w * 0.02f, rKnee.y + h * (0.22f - rLift * 0.06f))

    exLimb(hip, rKnee, ForgeGrey)
    exLimb(rKnee, rFoot, ForgeGrey)
    exLimb(hip, lKnee, ForgeRed, 1.15f)
    exLimb(lKnee, lFoot, ForgeWhite)
    exLimb(hip, shoulder, ForgeWhite, 1.15f)
    exLimb(shoulder, Offset(shoulder.x + w * (0.06f + rLift * 0.10f), shoulder.y + h * (0.12f - rLift * 0.06f)), ForgeRed, 0.85f)
    exHead(Offset(shoulder.x, shoulder.y - h * 0.10f))
}

internal fun DrawScope.drawGluteBridge(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val shoulder = Offset(w * 0.26f, fy - exStrokeW() * 0.6f)
    val hip = Offset(w * 0.50f, fy - h * (0.06f + rep * 0.24f))
    val knee = Offset(w * 0.68f, fy - h * 0.29f)
    val foot = Offset(w * 0.78f, fy - exStrokeW() * 0.35f)

    exLimb(shoulder, hip, ForgeRed, 1.2f)
    exLimb(hip, knee, ForgeRed, 1.2f)
    exLimb(knee, foot, ForgeWhite)
    exJoint(hip, ForgeWhite, 0.55f)
    exHead(Offset(w * 0.17f, fy - h * 0.07f))
}

internal fun DrawScope.drawWallSit(p: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val wallX = w * 0.24f
    val pulse = 0.5f + 0.5f * sin(p * 2f * PI.toFloat())
    // Wall
    drawLine(Color(0xFF4A4A4A), Offset(wallX, h * 0.12f), Offset(wallX, fy), strokeWidth = exStrokeW() * 0.8f, cap = StrokeCap.Round)
    val hip = Offset(wallX + exStrokeW() * 0.7f, fy - h * 0.26f)
    val shoulder = Offset(wallX + exStrokeW() * 0.7f, fy - h * 0.56f)
    val knee = Offset(w * 0.56f, fy - h * 0.25f)
    val foot = Offset(w * 0.58f, fy - exStrokeW() * 0.3f)

    drawLine(ForgeRed.copy(alpha = 0.22f + pulse * 0.24f), hip, knee, strokeWidth = exStrokeW() * 2.4f, cap = StrokeCap.Round)
    exLimb(shoulder, hip, ForgeWhite, 1.15f)
    exLimb(hip, knee, ForgeRed, 1.2f)
    exLimb(knee, foot, ForgeWhite)
    exJoint(knee, ForgeRed)
    exHead(Offset(shoulder.x + w * 0.02f, shoulder.y - h * 0.10f))
}

internal fun DrawScope.drawRussianTwist(p: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val twist = sin(p * 2f * PI.toFloat())
    val hip = Offset(w * 0.46f, fy - exStrokeW() * 0.6f)
    val shoulder = Offset(w * 0.33f, fy - h * 0.32f)
    val knee = Offset(w * 0.64f, fy - h * 0.27f)
    val foot = Offset(w * 0.79f, fy - h * 0.15f)
    val hand = Offset(w * (0.48f + twist * 0.13f), fy - h * (0.28f - kotlin.math.abs(twist) * 0.04f))

    exLimb(hip, shoulder, ForgeRed, 1.15f)
    exLimb(hip, knee, ForgeWhite)
    exLimb(knee, foot, ForgeWhite)
    exLimb(shoulder, hand, ForgeWhite, 0.9f)
    drawCircle(ForgeRedBright, radius = exStrokeW() * 1.15f, center = hand)
    exHead(Offset(shoulder.x - w * 0.04f, shoulder.y - h * 0.10f))
}

internal fun DrawScope.drawSuperman(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val arch = rep * h * 0.16f
    val hip = Offset(w * 0.48f, fy - exStrokeW() * 0.6f)
    val shoulder = Offset(w * 0.66f, fy - h * 0.06f - arch)
    val hand = Offset(w * 0.84f, shoulder.y - arch * 0.45f)
    val foot = Offset(w * 0.16f, fy - h * 0.05f - arch * 1.1f)

    exLimb(foot, hip, ForgeWhite)
    exLimb(hip, shoulder, ForgeRed, 1.2f)
    exLimb(shoulder, hand, ForgeRed)
    exJoint(hip, ForgeRed)
    exHead(Offset(shoulder.x + w * 0.07f, shoulder.y - h * 0.07f))
}

internal fun DrawScope.drawBicycleCrunch(p: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val drive = sin(p * 2f * PI.toFloat())
    val hip = Offset(w * 0.48f, fy - exStrokeW() * 0.6f)
    val shoulder = Offset(w * 0.30f, fy - h * (0.20f + kotlin.math.abs(drive) * 0.06f))
    val knee1 = Offset(w * (0.56f - drive * 0.10f), fy - h * 0.28f)
    val foot1 = Offset(knee1.x + w * (0.18f - drive * 0.06f), fy - h * (0.20f + drive * 0.06f))
    val knee2 = Offset(w * (0.56f + drive * 0.10f), fy - h * 0.28f)
    val foot2 = Offset(knee2.x + w * (0.18f + drive * 0.06f), fy - h * (0.20f - drive * 0.06f))

    exLimb(hip, knee2, ForgeGrey)
    exLimb(knee2, foot2, ForgeGrey)
    exLimb(hip, knee1, ForgeRed, 1.15f)
    exLimb(knee1, foot1, ForgeWhite)
    exLimb(hip, shoulder, ForgeRed, 1.2f)
    exLimb(shoulder, Offset(shoulder.x + w * 0.13f, shoulder.y - h * 0.08f), ForgeWhite, 0.8f)
    exHead(Offset(shoulder.x - w * 0.06f, shoulder.y - h * 0.08f))
}

// ============================================================================
// STRETCHING & MOBILITY DEMOS
// ============================================================================

internal fun DrawScope.drawHamstringStretch(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val hip = Offset(w * 0.28f, fy - exStrokeW() * 0.6f)
    val foot = Offset(w * 0.78f, fy - exStrokeW() * 0.35f)
    // Gentle forward hinge into hamstring stretch
    val lean = 0.25f + rep * 0.45f
    val shoulder = Offset(hip.x + w * 0.28f * lean, hip.y - h * (0.34f - lean * 0.22f))
    val hand = Offset(shoulder.x + w * (0.12f + rep * 0.16f), fy - h * (0.16f - rep * 0.09f))

    exLimb(hip, foot, ForgeRed, 1.2f)
    exLimb(hip, shoulder, ForgeWhite, 1.15f)
    exLimb(shoulder, hand, ForgeWhite, 0.9f)
    exJoint(hip, ForgeRed)
    exHead(Offset(shoulder.x + w * 0.05f, shoulder.y - h * 0.09f))
}

internal fun DrawScope.drawHipFlexorStretch(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val shift = rep * w * 0.08f
    val bKnee = Offset(w * 0.28f, fy - exStrokeW() * 0.45f)
    val bFoot = Offset(w * 0.13f, fy - exStrokeW() * 0.4f)
    val hip = Offset(w * 0.44f + shift, fy - h * (0.33f - rep * 0.05f))
    val shoulder = Offset(hip.x - w * 0.01f, hip.y - h * 0.27f)
    val fKnee = Offset(w * 0.68f + shift * 0.4f, fy - h * 0.27f)
    val fFoot = Offset(w * 0.72f, fy - exStrokeW() * 0.35f)

    exLimb(bFoot, bKnee, ForgeWhite)
    exLimb(bKnee, hip, ForgeRed, 1.25f)
    exLimb(hip, fKnee, ForgeWhite)
    exLimb(fKnee, fFoot, ForgeWhite)
    exLimb(hip, shoulder, ForgeWhite, 1.15f)
    exLimb(shoulder, Offset(shoulder.x + w * 0.02f, shoulder.y - h * 0.19f), ForgeRed, 0.85f)
    exJoint(hip, ForgeRed)
    exHead(Offset(shoulder.x, shoulder.y - h * 0.09f))
}

internal fun DrawScope.drawQuadStretch(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val cx = w * 0.48f
    val footStand = Offset(cx, fy - exStrokeW() * 0.3f)
    val hip = Offset(cx, fy - h * 0.44f)
    val shoulder = Offset(cx + w * 0.01f, hip.y - h * 0.24f)
    val bentKnee = Offset(cx - w * 0.02f, fy - h * 0.20f)
    val pull = 0.04f + rep * 0.06f
    val bentFoot = Offset(cx - w * (0.14f - pull * 0.4f), hip.y + h * (0.04f - pull * 0.5f))

    exLimb(footStand, hip, ForgeWhite)
    exLimb(hip, bentKnee, ForgeRed, 1.2f)
    exLimb(bentKnee, bentFoot, ForgeRed, 1.15f)
    exLimb(hip, shoulder, ForgeWhite, 1.15f)
    exLimb(shoulder, bentFoot, ForgeWhite, 0.8f)
    exJoint(bentKnee, ForgeRed)
    exHead(Offset(shoulder.x, shoulder.y - h * 0.10f))
}

internal fun DrawScope.drawChildsPose(p: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val breath = 0.5f + 0.5f * sin(p * 2f * PI.toFloat())
    val foot = Offset(w * 0.16f, fy - exStrokeW() * 0.4f)
    val knee = Offset(w * 0.36f, fy - exStrokeW() * 0.4f)
    val hip = Offset(w * 0.26f, fy - h * (0.18f + breath * 0.02f))
    val shoulder = Offset(w * 0.58f, fy - h * (0.14f + breath * 0.03f))
    val hand = Offset(w * 0.84f, fy - exStrokeW() * 0.45f)

    exLimb(foot, knee, ForgeWhite)
    exLimb(knee, hip, ForgeWhite)
    exLimb(hip, shoulder, ForgeRed, 1.2f)
    exLimb(shoulder, hand, ForgeWhite, 0.9f)
    exHead(Offset(shoulder.x + w * 0.08f, fy - h * 0.10f))
}

internal fun DrawScope.drawCobraStretch(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val foot = Offset(w * 0.14f, fy - exStrokeW() * 0.4f)
    val hip = Offset(w * 0.46f, fy - exStrokeW() * 0.5f)
    val lift = h * (0.14f + rep * 0.24f)
    val shoulder = Offset(w * 0.68f, fy - lift)
    val hand = Offset(w * 0.68f, fy - exStrokeW() * 0.4f)

    exLimb(foot, hip, ForgeWhite)
    exLimb(hip, shoulder, ForgeRed, 1.25f)
    exLimb(shoulder, hand, ForgeWhite)
    exJoint(hip, ForgeRed)
    exHead(Offset(shoulder.x + w * 0.04f, shoulder.y - h * 0.10f))
}

internal fun DrawScope.drawShoulderStretch(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val cx = w * 0.50f
    val hip = Offset(cx, fy - h * 0.36f)
    val shoulderL = Offset(cx - w * 0.10f, fy - h * 0.60f)
    val shoulderR = Offset(cx + w * 0.10f, fy - h * 0.60f)
    val pull = rep * w * 0.07f
    val handL = Offset(cx + w * 0.14f + pull, shoulderL.y + h * 0.03f)
    val holdElbow = Offset(cx + w * 0.08f + pull * 0.5f, shoulderR.y + h * 0.08f)

    exLimb(hip, Offset(cx, fy - h * 0.60f), ForgeWhite, 1.2f)
    exLimb(shoulderL, shoulderR, ForgeWhite, 1.1f)
    exLimb(shoulderL, handL, ForgeRed, 1.2f)
    exLimb(shoulderR, holdElbow, ForgeWhite, 0.85f)
    exJoint(shoulderL, ForgeRed)
    exHead(Offset(cx, fy - h * 0.72f))
}

internal fun DrawScope.drawCatCow(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val knee = Offset(w * 0.30f, fy - exStrokeW() * 0.4f)
    val hip = Offset(w * 0.30f, fy - h * 0.34f)
    val hand = Offset(w * 0.68f, fy - exStrokeW() * 0.4f)
    val shoulder = Offset(w * 0.68f, fy - h * 0.34f)
    // Mid-spine arches UP (cat, rep=1) or dips DOWN (cow, rep=0)
    val midY = fy - h * (0.26f + rep * 0.22f)
    val midSpine = Offset(w * 0.49f, midY)

    exLimb(knee, hip, ForgeWhite)
    exLimb(hand, shoulder, ForgeWhite)
    exLimb(hip, midSpine, ForgeRed, 1.2f)
    exLimb(midSpine, shoulder, ForgeRed, 1.2f)
    exJoint(midSpine, ForgeWhite, 0.55f)
    exHead(Offset(shoulder.x + w * 0.09f, shoulder.y - h * (0.08f - rep * 0.14f)))
}

internal fun DrawScope.drawThoracicRotation(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val knee = Offset(w * 0.28f, fy - exStrokeW() * 0.4f)
    val hip = Offset(w * 0.28f, fy - h * 0.34f)
    val handBase = Offset(w * 0.66f, fy - exStrokeW() * 0.4f)
    val shoulder = Offset(w * 0.66f, fy - h * 0.34f)
    val angle = (PI * 0.45 - rep * PI * 0.90).toFloat()
    val armLen = h * 0.28f
    val rotHand = Offset(shoulder.x + cos(angle) * armLen * 0.5f, shoulder.y + sin(angle) * armLen)

    exLimb(knee, hip, ForgeWhite)
    exLimb(hip, shoulder, ForgeRed, 1.15f)
    exLimb(shoulder, handBase, ForgeWhite)
    exLimb(shoulder, rotHand, ForgeRed, 1.15f)
    exJoint(shoulder, ForgeWhite, 0.55f)
    exHead(Offset(shoulder.x + w * 0.09f, shoulder.y - h * 0.04f))
}

internal fun DrawScope.drawArmCircles(p: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val cx = w * 0.50f
    val hip = Offset(cx, fy - h * 0.40f)
    val shoulder = Offset(cx, fy - h * 0.62f)
    val radius = size.minDimension * 0.20f
    val angle = p * 2f * PI.toFloat()
    val handL = Offset(cx - w * 0.16f + cos(angle) * radius * 0.5f, shoulder.y + sin(angle) * radius)
    val handR = Offset(cx + w * 0.16f - cos(angle) * radius * 0.5f, shoulder.y + sin(angle) * radius)

    drawCircle(ForgeRed.copy(alpha = 0.25f), radius = radius, center = Offset(cx - w * 0.16f, shoulder.y), style = Stroke(width = 2.5f))
    drawCircle(ForgeRed.copy(alpha = 0.25f), radius = radius, center = Offset(cx + w * 0.16f, shoulder.y), style = Stroke(width = 2.5f))
    exLimb(Offset(cx - w * 0.06f, fy - exStrokeW() * 0.3f), hip, ForgeWhite)
    exLimb(Offset(cx + w * 0.06f, fy - exStrokeW() * 0.3f), hip, ForgeWhite)
    exLimb(hip, shoulder, ForgeWhite, 1.15f)
    exLimb(shoulder, handL, ForgeRed)
    exLimb(shoulder, handR, ForgeRed)
    exHead(Offset(cx, shoulder.y - h * 0.10f))
}

internal fun DrawScope.drawHip9090(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val cx = w * 0.50f
    val swing = (rep - 0.5f) * 2f // -1 -> +1
    val hip = Offset(cx, fy - h * 0.10f)
    val shoulder = Offset(cx, fy - h * 0.44f)
    val lKnee = Offset(cx - w * 0.18f + swing * w * 0.04f, fy - h * (0.28f - swing * 0.10f))
    val rKnee = Offset(cx + w * 0.18f + swing * w * 0.04f, fy - h * (0.28f + swing * 0.10f))

    exLimb(hip, lKnee, ForgeRed, 1.2f)
    exLimb(hip, rKnee, ForgeRed, 1.2f)
    exLimb(lKnee, Offset(lKnee.x - w * 0.06f, fy - exStrokeW() * 0.35f), ForgeWhite)
    exLimb(rKnee, Offset(rKnee.x + w * 0.06f, fy - exStrokeW() * 0.35f), ForgeWhite)
    exLimb(hip, shoulder, ForgeWhite, 1.15f)
    exJoint(hip, ForgeRed)
    exHead(Offset(cx, shoulder.y - h * 0.10f))
}

internal fun DrawScope.drawAnkleRock(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val heel = Offset(w * 0.52f, fy - exStrokeW() * 0.35f)
    val toe = Offset(w * 0.68f, fy - exStrokeW() * 0.35f)
    val knee = Offset(w * (0.50f + rep * 0.18f), fy - h * (0.31f - rep * 0.03f))
    val hip = Offset(w * (0.36f + rep * 0.07f), fy - h * 0.42f)
    val bKnee = Offset(w * 0.24f, fy - exStrokeW() * 0.45f)

    exLimb(bKnee, hip, ForgeWhite)
    exLimb(hip, knee, ForgeWhite)
    exLimb(knee, heel, ForgeRed, 1.25f)
    exLimb(heel, toe, ForgeRed, 1.2f)
    exJoint(heel, ForgeWhite, 0.55f)
    exJoint(knee, ForgeRed, 0.55f)
    exHead(Offset(hip.x + w * 0.06f, hip.y - h * 0.26f))
    exLimb(hip, Offset(hip.x + w * 0.04f, hip.y - h * 0.18f), ForgeWhite, 1.1f)
}

internal fun DrawScope.drawWorldsGreatestStretch(rep: Float) {
    exFloor()
    val w = size.width
    val h = size.height
    val fy = exFloorY()
    val bFoot = Offset(w * 0.16f, fy - exStrokeW() * 0.35f)
    val hip = Offset(w * 0.44f, fy - h * 0.28f)
    val fKnee = Offset(w * 0.66f, fy - h * 0.26f)
    val fFoot = Offset(w * 0.70f, fy - exStrokeW() * 0.35f)
    val shoulder = Offset(w * 0.62f, fy - h * 0.40f)
    val baseHand = Offset(w * 0.62f, fy - exStrokeW() * 0.4f)
    val angle = (PI * 0.45 - rep * PI * 0.90).toFloat()
    val armLen = h * 0.28f
    val topHand = Offset(shoulder.x + cos(angle) * armLen * 0.55f, shoulder.y + sin(angle) * armLen)

    exLimb(bFoot, hip, ForgeWhite)
    exLimb(hip, fKnee, ForgeRed, 1.2f)
    exLimb(fKnee, fFoot, ForgeWhite)
    exLimb(hip, shoulder, ForgeRed, 1.15f)
    exLimb(shoulder, baseHand, ForgeWhite)
    exLimb(shoulder, topHand, ForgeRed, 1.15f)
    exHead(Offset(shoulder.x + w * 0.09f, shoulder.y - h * 0.05f))
}
