package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.ForgeRed
import com.example.ui.theme.ForgeRedBright
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// ============================================================================
// CARTOON BODY DEMOS — NO-EQUIPMENT, STRETCHING & MOBILITY
// ============================================================================

internal fun DrawScope.drawJumpingJack(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val hop = sin(rep * PI.toFloat()).coerceIn(0f, 1f) * h * 0.065f
    val cx = w * 0.50f
    drawCartoonShadow(cx, w * (0.28f + rep * 0.14f), 0.42f - hop / h)

    val footSpread = w * (0.055f + rep * 0.16f)
    val hip = Offset(cx, fy - h * 0.40f - hop)
    val shoulder = Offset(cx, hip.y - h * 0.24f)
    val armAngle = (PI * 0.42 - rep * PI * 0.84).toFloat()
    val armLen = h * 0.25f
    val handL = Offset(shoulder.x - cos(armAngle) * armLen * 0.90f - w * 0.06f, shoulder.y + sin(armAngle) * armLen)
    val handR = Offset(shoulder.x + cos(armAngle) * armLen * 0.90f + w * 0.06f, shoulder.y + sin(armAngle) * armLen)
    val footL = Offset(cx - footSpread, fy - u * 0.5f - hop)
    val footR = Offset(cx + footSpread, fy - u * 0.5f - hop)

    drawCartoonCapsule(hip, footL, u * 1.15f, CartoonShorts, glow = rep > 0.35f)
    drawCartoonCapsule(hip, footR, u * 1.15f, CartoonShorts, glow = rep > 0.35f)
    drawCartoonSneaker(footL, facingRight = false, scale = 0.85f)
    drawCartoonSneaker(footR, facingRight = true, scale = 0.85f)
    drawCartoonTorso(hip, shoulder, u * 2.25f, frontView = true)
    drawCartoonCapsule(shoulder, handL, u * 0.95f, CartoonSkin, glow = rep > 0.35f)
    drawCartoonCapsule(shoulder, handR, u * 0.95f, CartoonSkin, glow = rep > 0.35f)
    drawCartoonHand(handL, u * 0.58f)
    drawCartoonHand(handR, u * 0.58f)
    drawCartoonHead(Offset(cx, shoulder.y - h * 0.12f), u * 1.60f, frontView = true, effort = rep)
    drawCartoonMotionArrow(Offset(cx - w * 0.24f, shoulder.y + h * 0.08f), Offset(cx - w * 0.20f, shoulder.y - h * 0.18f), curve = -u * 1.5f)
    drawCartoonMotionArrow(Offset(cx + w * 0.24f, shoulder.y + h * 0.08f), Offset(cx + w * 0.20f, shoulder.y - h * 0.18f), curve = u * 1.5f)
}

internal fun DrawScope.drawSitUp(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.50f, w * 0.62f)

    val foot = Offset(w * 0.78f, fy - u * 0.5f)
    val knee = Offset(w * 0.64f, fy - h * 0.26f)
    val hip = Offset(w * 0.46f, fy - u * 0.95f)
    val angle = (PI * 0.07 + rep * PI * 0.36).toFloat()
    val torsoLen = w * 0.25f
    val shoulder = Offset(hip.x - cos(angle) * torsoLen, hip.y - sin(angle) * torsoLen)
    val hd = Offset(shoulder.x - cos(angle) * w * 0.07f, shoulder.y - sin(angle) * w * 0.07f - h * 0.04f)
    val hand = Offset(shoulder.x + w * (0.06f + rep * 0.09f), shoulder.y - h * 0.04f)

    drawCartoonCapsule(knee, foot, u * 1.08f, CartoonSkinShade)
    drawCartoonCapsule(hip, knee, u * 1.25f, CartoonShorts)
    drawCartoonSneaker(foot, facingRight = true, scale = 0.85f)
    drawCartoonTorso(hip, shoulder, u * 2.15f, glow = rep > 0.35f)
    drawCartoonCapsule(shoulder, hand, u * 0.92f, CartoonSkin)
    drawCartoonHand(hand, u * 0.55f)
    drawCartoonHead(hd, u * 1.52f, facingRight = true, effort = rep)
    drawCartoonMotionArrow(Offset(w * 0.20f, fy - h * 0.24f), Offset(w * 0.34f, fy - h * 0.52f), curve = -u * 1.8f)
}

internal fun DrawScope.drawLegRaise(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.44f, w * 0.62f)

    val headPos = Offset(w * 0.19f, fy - h * 0.11f)
    val shoulder = Offset(w * 0.29f, fy - u * 1.05f)
    val hip = Offset(w * 0.48f, fy - u * 0.95f)
    val legAngle = (PI * 0.04 + rep * PI * 0.45).toFloat()
    val legLen = w * 0.31f
    val foot = Offset(hip.x + cos(legAngle) * legLen, hip.y - sin(legAngle) * legLen)
    val knee = Offset((hip.x + foot.x) * 0.5f, (hip.y + foot.y) * 0.5f)

    drawCartoonCapsule(shoulder, Offset(shoulder.x - w * 0.08f, fy - u * 0.55f), u * 0.85f, CartoonSkinShade)
    drawCartoonTorso(hip, shoulder, u * 2.05f, glow = rep > 0.25f)
    drawCartoonCapsule(knee, foot, u * 1.05f, CartoonSkin, glow = rep > 0.25f)
    drawCartoonCapsule(hip, knee, u * 1.25f, CartoonShorts, glow = rep > 0.25f)
    drawCartoonSneaker(foot, facingRight = false, scale = 0.82f)
    drawCartoonHead(headPos, u * 1.48f, facingRight = true, effort = rep)
    drawCartoonMotionArrow(Offset(w * 0.78f, fy - h * 0.16f), Offset(w * 0.60f, fy - h * 0.58f), curve = u * 1.8f)
}

internal fun DrawScope.drawHighKnees(p: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val phase = sin(p * 2f * PI.toFloat())
    val lLift = phase.coerceIn(0f, 1f)
    val rLift = (-phase).coerceIn(0f, 1f)
    val cx = w * 0.48f
    drawCartoonShadow(cx, w * 0.28f)

    val hip = Offset(cx, fy - h * 0.42f)
    val shoulder = Offset(cx + w * 0.02f, hip.y - h * 0.24f)

    val lKnee = Offset(cx + w * (0.04f + lLift * 0.16f), fy - h * (0.22f + lLift * 0.18f))
    val lFoot = Offset(lKnee.x - w * 0.02f, (lKnee.y + h * (0.20f - lLift * 0.05f)).coerceAtMost(fy - u * 0.45f))
    val rKnee = Offset(cx + w * (0.04f + rLift * 0.16f), fy - h * (0.22f + rLift * 0.18f))
    val rFoot = Offset(rKnee.x - w * 0.02f, (rKnee.y + h * (0.20f - rLift * 0.05f)).coerceAtMost(fy - u * 0.45f))

    // Back leg
    drawCartoonCapsule(hip, rKnee, u * 1.15f, CartoonShortsBack)
    drawCartoonCapsule(rKnee, rFoot, u * 0.98f, CartoonSkinShade)
    drawCartoonSneaker(rFoot, facingRight = true, scale = 0.85f, fill = CartoonShoeShade)
    // Back arm
    drawCartoonCapsule(shoulder, Offset(shoulder.x + w * (0.02f + lLift * 0.08f), shoulder.y + h * 0.14f), u * 0.88f, CartoonSkinShade)
    // Torso
    drawCartoonTorso(hip, shoulder, u * 2.15f)
    // Front leg
    drawCartoonCapsule(hip, lKnee, u * 1.25f, CartoonShorts, glow = lLift > 0.35f)
    drawCartoonCapsule(lKnee, lFoot, u * 1.05f, CartoonSkin)
    drawCartoonSneaker(lFoot, facingRight = true, scale = 0.88f)
    // Front arm
    val fHand = Offset(shoulder.x + w * (0.06f + rLift * 0.11f), shoulder.y + h * (0.12f - rLift * 0.06f))
    drawCartoonCapsule(shoulder, fHand, u * 0.94f, CartoonSkin)
    drawCartoonHand(fHand, u * 0.55f)
    drawCartoonHead(Offset(shoulder.x, shoulder.y - h * 0.12f), u * 1.56f, facingRight = true, effort = maxOf(lLift, rLift))
}

internal fun DrawScope.drawGluteBridge(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.48f, w * 0.62f)

    val shoulder = Offset(w * 0.27f, fy - u * 1.05f)
    val hip = Offset(w * 0.50f, fy - h * (0.08f + rep * 0.24f))
    val knee = Offset(w * 0.68f, fy - h * 0.29f)
    val foot = Offset(w * 0.78f, fy - u * 0.5f)

    drawCartoonCapsule(knee, foot, u * 1.05f, CartoonSkin)
    drawCartoonSneaker(foot, facingRight = true, scale = 0.85f)
    drawCartoonCapsule(hip, knee, u * 1.28f, CartoonShorts, glow = rep > 0.35f)
    drawCartoonTorso(hip, shoulder, u * 2.15f, glow = rep > 0.35f)
    drawCartoonHead(Offset(w * 0.18f, fy - h * 0.11f), u * 1.48f, facingRight = true, effort = rep)
    drawCartoonMotionArrow(Offset(w * 0.48f, fy - h * 0.16f), Offset(w * 0.48f, fy - h * 0.46f), curve = 0f)
}

internal fun DrawScope.drawWallSit(p: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val wallX = w * 0.26f
    val pulse = 0.5f + 0.5f * sin(p * 2f * PI.toFloat())

    drawCartoonWall(wallX)
    drawCartoonShadow(w * 0.44f, w * 0.34f)
    val hip = Offset(wallX + u * 1.2f, fy - h * 0.26f)
    val shoulder = Offset(wallX + u * 1.2f, fy - h * 0.54f)
    val knee = Offset(w * 0.56f, fy - h * 0.25f)
    val foot = Offset(w * 0.58f, fy - u * 0.5f)

    drawCartoonCapsule(knee, foot, u * 1.05f, CartoonSkin)
    drawCartoonSneaker(foot, facingRight = true, scale = 0.9f)
    drawCartoonCapsule(hip, knee, u * 1.30f, CartoonShorts, glow = pulse > 0.35f)
    drawCartoonTorso(hip, shoulder, u * 2.15f)
    drawCartoonCapsule(shoulder, Offset(knee.x - w * 0.08f, shoulder.y + h * 0.12f), u * 0.92f, CartoonSkin)
    drawCartoonHand(Offset(knee.x - w * 0.08f, shoulder.y + h * 0.12f), u * 0.54f)
    drawCartoonHead(Offset(shoulder.x + w * 0.02f, shoulder.y - h * 0.12f), u * 1.56f, facingRight = true, effort = 0.6f + pulse * 0.4f)
}

internal fun DrawScope.drawRussianTwist(p: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val twist = sin(p * 2f * PI.toFloat())
    drawCartoonShadow(w * 0.48f, w * 0.42f)

    val hip = Offset(w * 0.46f, fy - u * 1.0f)
    val shoulder = Offset(w * 0.34f, fy - h * 0.32f)
    val knee = Offset(w * 0.64f, fy - h * 0.28f)
    val foot = Offset(w * 0.78f, fy - h * 0.15f)
    val hand = Offset(w * (0.49f + twist * 0.14f), fy - h * (0.28f - abs(twist) * 0.04f))

    drawCartoonCapsule(hip, knee, u * 1.25f, CartoonShorts)
    drawCartoonCapsule(knee, foot, u * 1.05f, CartoonSkin)
    drawCartoonSneaker(foot, facingRight = true, scale = 0.85f)
    drawCartoonTorso(hip, shoulder, u * 2.15f, glow = abs(twist) > 0.35f)
    drawCartoonCapsule(shoulder, hand, u * 0.92f, CartoonSkin)
    drawCartoonHand(hand, u * 0.58f)
    // Medicine ball prop
    drawCircle(CartoonInk, u * 1.15f + 2f, hand)
    drawCircle(ForgeRed, u * 1.15f, hand)
    drawCircle(Color.White.copy(alpha = 0.25f), u * 0.35f, Offset(hand.x - u * 0.3f, hand.y - u * 0.3f))
    drawCartoonHead(Offset(shoulder.x - w * 0.03f, shoulder.y - h * 0.12f), u * 1.52f, facingRight = true, effort = abs(twist))
}

internal fun DrawScope.drawSuperman(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.48f, w * 0.56f)

    val arch = rep * h * 0.17f
    val hip = Offset(w * 0.48f, fy - u * 0.95f)
    val shoulder = Offset(w * 0.65f, fy - h * 0.08f - arch)
    val hand = Offset(w * 0.84f, shoulder.y - arch * 0.42f)
    val foot = Offset(w * 0.17f, fy - h * 0.06f - arch * 1.1f)
    val knee = Offset((hip.x + foot.x) * 0.5f, (hip.y + foot.y) * 0.5f)

    drawCartoonCapsule(knee, foot, u * 1.04f, CartoonSkin)
    drawCartoonSneaker(foot, facingRight = false, scale = 0.82f)
    drawCartoonCapsule(hip, knee, u * 1.24f, CartoonShorts, glow = rep > 0.35f)
    drawCartoonTorso(hip, shoulder, u * 2.10f, glow = rep > 0.35f)
    drawCartoonCapsule(shoulder, hand, u * 0.92f, CartoonSkin, glow = rep > 0.35f)
    drawCartoonHand(hand, u * 0.54f)
    drawCartoonHead(Offset(shoulder.x + w * 0.07f, shoulder.y - h * 0.09f), u * 1.48f, facingRight = true, effort = rep)
    drawCartoonMotionArrow(Offset(w * 0.18f, fy - h * 0.08f), Offset(w * 0.18f, fy - h * 0.34f), curve = 0f)
    drawCartoonMotionArrow(Offset(w * 0.82f, fy - h * 0.08f), Offset(w * 0.82f, fy - h * 0.34f), curve = 0f)
}

internal fun DrawScope.drawBicycleCrunch(p: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val drive = sin(p * 2f * PI.toFloat())
    drawCartoonShadow(w * 0.48f, w * 0.56f)

    val hip = Offset(w * 0.48f, fy - u * 0.95f)
    val shoulder = Offset(w * 0.30f, fy - h * (0.20f + abs(drive) * 0.07f))
    val knee1 = Offset(w * (0.56f - drive * 0.10f), fy - h * 0.28f)
    val foot1 = Offset(knee1.x + w * (0.18f - drive * 0.06f), fy - h * (0.20f + drive * 0.06f))
    val knee2 = Offset(w * (0.56f + drive * 0.10f), fy - h * 0.28f)
    val foot2 = Offset(knee2.x + w * (0.18f + drive * 0.06f), fy - h * (0.20f - drive * 0.06f))

    drawCartoonCapsule(hip, knee2, u * 1.15f, CartoonShortsBack)
    drawCartoonCapsule(knee2, foot2, u * 0.98f, CartoonSkinShade)
    drawCartoonSneaker(foot2, facingRight = true, scale = 0.8f, fill = CartoonShoeShade)
    drawCartoonTorso(hip, shoulder, u * 2.15f, glow = abs(drive) > 0.35f)
    drawCartoonCapsule(hip, knee1, u * 1.25f, CartoonShorts, glow = drive > 0.2f)
    drawCartoonCapsule(knee1, foot1, u * 1.05f, CartoonSkin)
    drawCartoonSneaker(foot1, facingRight = true, scale = 0.84f)
    drawCartoonCapsule(shoulder, Offset(shoulder.x + w * 0.14f, shoulder.y - h * 0.08f), u * 0.88f, CartoonSkin)
    drawCartoonHead(Offset(shoulder.x - w * 0.06f, shoulder.y - h * 0.10f), u * 1.48f, facingRight = true, effort = abs(drive))
}

// ============================================================================
// STRETCHING & MOBILITY CARTOON DEMOS
// ============================================================================

internal fun DrawScope.drawHamstringStretch(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.50f, w * 0.62f)

    val hip = Offset(w * 0.28f, fy - u * 0.95f)
    val foot = Offset(w * 0.78f, fy - u * 0.5f)
    val lean = 0.25f + rep * 0.45f
    val shoulder = Offset(hip.x + w * 0.28f * lean, hip.y - h * (0.34f - lean * 0.20f))
    val hand = Offset(shoulder.x + w * (0.12f + rep * 0.18f), fy - h * (0.16f - rep * 0.09f))

    drawCartoonCapsule(hip, foot, u * 1.25f, CartoonShorts, glow = rep > 0.25f)
    drawCartoonSneaker(foot, facingRight = false, scale = 0.86f)
    drawCartoonTorso(hip, shoulder, u * 2.15f)
    drawCartoonCapsule(shoulder, hand, u * 0.92f, CartoonSkin)
    drawCartoonHand(hand, u * 0.55f)
    drawCartoonHead(Offset(shoulder.x + w * 0.05f, shoulder.y - h * 0.11f), u * 1.52f, facingRight = true)
    drawCartoonMotionArrow(Offset(w * 0.48f, fy - h * 0.42f), Offset(w * 0.72f, fy - h * 0.20f), curve = -u * 1.2f)
}

internal fun DrawScope.drawHipFlexorStretch(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.46f, w * 0.58f)

    val shift = rep * w * 0.08f
    val bKnee = Offset(w * 0.28f, fy - u * 0.55f)
    val bFoot = Offset(w * 0.13f, fy - u * 0.45f)
    val hip = Offset(w * 0.44f + shift, fy - h * (0.32f - rep * 0.05f))
    val shoulder = Offset(hip.x - w * 0.01f, hip.y - h * 0.26f)
    val fKnee = Offset(w * 0.67f + shift * 0.4f, fy - h * 0.27f)
    val fFoot = Offset(w * 0.72f, fy - u * 0.5f)

    drawCartoonCapsule(bFoot, bKnee, u * 1.0f, CartoonSkinShade)
    drawCartoonCapsule(bKnee, hip, u * 1.22f, CartoonShorts, glow = rep > 0.3f)
    drawCartoonCapsule(hip, fKnee, u * 1.25f, CartoonShorts)
    drawCartoonCapsule(fKnee, fFoot, u * 1.05f, CartoonSkin)
    drawCartoonSneaker(fFoot, facingRight = true, scale = 0.86f)
    drawCartoonTorso(hip, shoulder, u * 2.15f)
    drawCartoonCapsule(shoulder, Offset(shoulder.x + w * 0.02f, shoulder.y - h * 0.18f), u * 0.9f, CartoonSkin, glow = rep > 0.3f)
    drawCartoonHand(Offset(shoulder.x + w * 0.02f, shoulder.y - h * 0.18f), u * 0.55f)
    drawCartoonHead(Offset(shoulder.x, shoulder.y - h * 0.11f), u * 1.52f, facingRight = true)
    drawCartoonMotionArrow(Offset(w * 0.38f, hip.y), Offset(w * 0.54f, hip.y), curve = 0f)
}

internal fun DrawScope.drawQuadStretch(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val cx = w * 0.48f
    drawCartoonShadow(cx, w * 0.28f)

    val footStand = Offset(cx, fy - u * 0.5f)
    val hip = Offset(cx, fy - h * 0.42f)
    val shoulder = Offset(cx + w * 0.01f, hip.y - h * 0.24f)
    val bentKnee = Offset(cx - w * 0.02f, fy - h * 0.20f)
    val pull = 0.04f + rep * 0.06f
    val bentFoot = Offset(cx - w * (0.14f - pull * 0.4f), hip.y + h * (0.04f - pull * 0.5f))

    drawCartoonCapsule(footStand, hip, u * 1.18f, CartoonShorts)
    drawCartoonSneaker(footStand, facingRight = true, scale = 0.88f)
    drawCartoonCapsule(hip, bentKnee, u * 1.25f, CartoonShorts, glow = rep > 0.25f)
    drawCartoonCapsule(bentKnee, bentFoot, u * 1.05f, CartoonSkin, glow = rep > 0.25f)
    drawCartoonSneaker(bentFoot, facingRight = false, scale = 0.78f)
    drawCartoonTorso(hip, shoulder, u * 2.15f)
    drawCartoonCapsule(shoulder, bentFoot, u * 0.88f, CartoonSkin)
    drawCartoonHand(bentFoot, u * 0.52f)
    drawCartoonHead(Offset(shoulder.x, shoulder.y - h * 0.12f), u * 1.54f, facingRight = true)
}

internal fun DrawScope.drawChildsPose(p: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val breath = 0.5f + 0.5f * sin(p * 2f * PI.toFloat())
    drawCartoonShadow(w * 0.48f, w * 0.64f)

    val foot = Offset(w * 0.16f, fy - u * 0.45f)
    val knee = Offset(w * 0.36f, fy - u * 0.55f)
    val hip = Offset(w * 0.26f, fy - h * (0.18f + breath * 0.02f))
    val shoulder = Offset(w * 0.58f, fy - h * (0.14f + breath * 0.03f))
    val hand = Offset(w * 0.84f, fy - u * 0.5f)

    drawCartoonCapsule(foot, knee, u * 1.02f, CartoonSkinShade)
    drawCartoonCapsule(knee, hip, u * 1.22f, CartoonShorts)
    drawCartoonTorso(hip, shoulder, u * 2.10f, glow = breath > 0.4f)
    drawCartoonCapsule(shoulder, hand, u * 0.90f, CartoonSkin)
    drawCartoonHand(hand, u * 0.52f)
    drawCartoonHead(Offset(shoulder.x + w * 0.08f, fy - h * 0.11f), u * 1.48f, facingRight = true)
}

internal fun DrawScope.drawCobraStretch(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.46f, w * 0.64f)

    val foot = Offset(w * 0.14f, fy - u * 0.45f)
    val hip = Offset(w * 0.46f, fy - u * 0.9f)
    val lift = h * (0.16f + rep * 0.23f)
    val shoulder = Offset(w * 0.68f, fy - lift)
    val hand = Offset(w * 0.68f, fy - u * 0.5f)

    drawCartoonCapsule(foot, hip, u * 1.22f, CartoonShorts)
    drawCartoonTorso(hip, shoulder, u * 2.15f, glow = rep > 0.25f)
    drawCartoonCapsule(shoulder, hand, u * 0.95f, CartoonSkin)
    drawCartoonHand(hand, u * 0.54f)
    drawCartoonHead(Offset(shoulder.x + w * 0.05f, shoulder.y - h * 0.12f), u * 1.50f, facingRight = true)
    drawCartoonMotionArrow(Offset(w * 0.78f, fy - h * 0.20f), Offset(w * 0.78f, fy - h * 0.50f), curve = 0f)
}

internal fun DrawScope.drawShoulderStretch(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val cx = w * 0.50f
    drawCartoonShadow(cx, w * 0.30f)

    val hip = Offset(cx, fy - h * 0.36f)
    val shoulderL = Offset(cx - w * 0.11f, fy - h * 0.58f)
    val shoulderR = Offset(cx + w * 0.11f, fy - h * 0.58f)
    val pull = rep * w * 0.06f
    val handL = Offset(cx + w * 0.14f + pull, shoulderL.y + h * 0.03f)
    val holdElbow = Offset(cx + w * 0.07f + pull * 0.5f, shoulderR.y + h * 0.09f)

    drawCartoonCapsule(Offset(cx - w * 0.07f, fy - u * 0.5f), Offset(cx - w * 0.06f, hip.y), u * 1.18f, CartoonShorts)
    drawCartoonCapsule(Offset(cx + w * 0.07f, fy - u * 0.5f), Offset(cx + w * 0.06f, hip.y), u * 1.18f, CartoonShorts)
    drawCartoonSneaker(Offset(cx - w * 0.07f, fy - u * 0.5f), facingRight = false, scale = 0.8f)
    drawCartoonSneaker(Offset(cx + w * 0.07f, fy - u * 0.5f), facingRight = true, scale = 0.8f)
    drawCartoonTorso(hip, Offset(cx, fy - h * 0.58f), u * 2.35f, frontView = true)
    drawCartoonCapsule(shoulderL, handL, u * 0.98f, CartoonSkin, glow = true)
    drawCartoonHand(handL, u * 0.55f)
    drawCartoonCapsule(shoulderR, holdElbow, u * 0.88f, CartoonSkin)
    drawCartoonHead(Offset(cx, fy - h * 0.72f), u * 1.62f, frontView = true)
}

internal fun DrawScope.drawCatCow(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.49f, w * 0.62f, 0.30f)

    // Kneeling facing left just like the matte silver anatomical reference
    val foot = Offset(w * 0.84f, fy - u * 0.45f)
    val knee = Offset(w * 0.62f, fy - u * 0.55f)
    val hip = Offset(w * 0.64f, fy - h * 0.38f)
    val shoulder = Offset(w * 0.31f, fy - h * 0.38f)
    val wrist = Offset(w * 0.30f, fy - u * 0.45f)
    val palm = Offset(w * 0.21f, fy - u * 0.35f)
    // Gentle spine arch (cat = high arch, cow = dipped)
    val midY = fy - h * (0.29f + rep * 0.16f)
    val midSpine = Offset(w * 0.48f, midY)

    // Back arm & shin slightly shaded behind
    drawCartoonCapsule(Offset(knee.x + w * 0.04f, knee.y - 2f), Offset(foot.x + w * 0.03f, foot.y - 4f), u * 0.92f, MannequinShade)
    drawCartoonCapsule(Offset(shoulder.x + w * 0.04f, shoulder.y), Offset(wrist.x + w * 0.04f, wrist.y), u * 0.84f, MannequinShade)

    // Front shin & flat foot
    drawCartoonCapsule(knee, foot, u * 1.05f, MannequinLit)
    drawCartoonSneaker(foot, facingRight = true, scale = 0.72f, fill = MannequinMid)
    // Thigh in dark charcoal compression shorts
    drawCartoonCapsule(hip, knee, u * 1.48f, MannequinShorts)
    // Torso (back half + front half) with bright orange lower-back & ab muscle strips!
    drawCartoonTorso(hip, midSpine, u * 2.05f, glow = true)
    drawCartoonTorso(midSpine, shoulder, u * 2.00f, glow = true)
    // Smooth dark charcoal shorts cap over hip/pelvis
    drawCircle(MannequinShorts, u * 1.38f, hip)
    // Front straight arm & flat palm on mat
    drawCartoonCapsule(shoulder, wrist, u * 0.98f, MannequinLit)
    drawCartoonCapsule(wrist, palm, u * 0.56f, MannequinLit)
    // Smooth mannequin head tilted along neutral/flexed spine
    drawCartoonHead(Offset(shoulder.x - w * 0.11f, shoulder.y - h * (0.11f - rep * 0.10f)), u * 1.56f, facingRight = false)
}

internal fun DrawScope.drawThoracicRotation(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.47f, w * 0.52f)

    val knee = Offset(w * 0.28f, fy - u * 0.55f)
    val hip = Offset(w * 0.28f, fy - h * 0.34f)
    val handBase = Offset(w * 0.66f, fy - u * 0.5f)
    val shoulder = Offset(w * 0.66f, fy - h * 0.34f)
    val angle = (PI * 0.45 - rep * PI * 0.90).toFloat()
    val armLen = h * 0.28f
    val rotHand = Offset(shoulder.x + cos(angle) * armLen * 0.5f, shoulder.y + sin(angle) * armLen)

    drawCartoonCapsule(knee, hip, u * 1.22f, CartoonShorts)
    drawCartoonTorso(hip, shoulder, u * 2.05f, glow = rep > 0.3f)
    drawCartoonCapsule(shoulder, handBase, u * 0.92f, CartoonSkinShade)
    drawCartoonHand(handBase, u * 0.52f)
    drawCartoonCapsule(shoulder, rotHand, u * 0.96f, CartoonSkin, glow = true)
    drawCartoonHand(rotHand, u * 0.56f)
    drawCartoonHead(Offset(shoulder.x + w * 0.09f, shoulder.y - h * 0.06f), u * 1.48f, facingRight = true)
}

internal fun DrawScope.drawArmCircles(p: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val cx = w * 0.50f
    drawCartoonShadow(cx, w * 0.32f)

    val hip = Offset(cx, fy - h * 0.40f)
    val shoulder = Offset(cx, fy - h * 0.60f)
    val radius = size.minDimension * 0.19f
    val angle = p * 2f * PI.toFloat()
    val handL = Offset(cx - w * 0.17f + cos(angle) * radius * 0.5f, shoulder.y + sin(angle) * radius)
    val handR = Offset(cx + w * 0.17f - cos(angle) * radius * 0.5f, shoulder.y + sin(angle) * radius)

    drawCircle(ForgeRed.copy(alpha = 0.28f), radius = radius, center = Offset(cx - w * 0.17f, shoulder.y), style = Stroke(width = 3f))
    drawCircle(ForgeRed.copy(alpha = 0.28f), radius = radius, center = Offset(cx + w * 0.17f, shoulder.y), style = Stroke(width = 3f))
    drawCartoonCapsule(Offset(cx - w * 0.06f, fy - u * 0.5f), hip, u * 1.18f, CartoonShorts)
    drawCartoonCapsule(Offset(cx + w * 0.06f, fy - u * 0.5f), hip, u * 1.18f, CartoonShorts)
    drawCartoonSneaker(Offset(cx - w * 0.06f, fy - u * 0.5f), facingRight = false, scale = 0.8f)
    drawCartoonSneaker(Offset(cx + w * 0.06f, fy - u * 0.5f), facingRight = true, scale = 0.8f)
    drawCartoonTorso(hip, shoulder, u * 2.25f, frontView = true)
    drawCartoonCapsule(shoulder, handL, u * 0.92f, CartoonSkin, glow = true)
    drawCartoonCapsule(shoulder, handR, u * 0.92f, CartoonSkin, glow = true)
    drawCartoonHand(handL, u * 0.54f)
    drawCartoonHand(handR, u * 0.54f)
    drawCartoonHead(Offset(cx, shoulder.y - h * 0.12f), u * 1.56f, frontView = true)
}

internal fun DrawScope.drawHip9090(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val cx = w * 0.50f
    drawCartoonShadow(cx, w * 0.52f)

    val swing = (rep - 0.5f) * 2f
    val hip = Offset(cx, fy - h * 0.11f)
    val shoulder = Offset(cx, fy - h * 0.44f)
    val lKnee = Offset(cx - w * 0.18f + swing * w * 0.04f, fy - h * (0.28f - swing * 0.09f))
    val rKnee = Offset(cx + w * 0.18f + swing * w * 0.04f, fy - h * (0.28f + swing * 0.09f))

    drawCartoonCapsule(lKnee, Offset(lKnee.x - w * 0.06f, fy - u * 0.5f), u * 1.0f, CartoonSkin)
    drawCartoonCapsule(rKnee, Offset(rKnee.x + w * 0.06f, fy - u * 0.5f), u * 1.0f, CartoonSkin)
    drawCartoonCapsule(hip, lKnee, u * 1.25f, CartoonShorts, glow = true)
    drawCartoonCapsule(hip, rKnee, u * 1.25f, CartoonShorts, glow = true)
    drawCartoonTorso(hip, shoulder, u * 2.25f, frontView = true)
    drawCartoonHead(Offset(cx, shoulder.y - h * 0.12f), u * 1.54f, frontView = true)
}

internal fun DrawScope.drawAnkleRock(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.44f, w * 0.46f)

    val heel = Offset(w * 0.52f, fy - u * 0.5f)
    val toe = Offset(w * 0.68f, fy - u * 0.5f)
    val knee = Offset(w * (0.50f + rep * 0.18f), fy - h * (0.30f - rep * 0.03f))
    val hip = Offset(w * (0.36f + rep * 0.07f), fy - h * 0.42f)
    val bKnee = Offset(w * 0.24f, fy - u * 0.55f)

    drawCartoonCapsule(bKnee, hip, u * 1.18f, CartoonShortsBack)
    drawCartoonCapsule(hip, knee, u * 1.25f, CartoonShorts)
    drawCartoonCapsule(knee, heel, u * 1.08f, CartoonSkin, glow = true)
    drawCartoonSneaker(heel, facingRight = true, scale = 0.96f)
    drawCartoonTorso(hip, Offset(hip.x + w * 0.04f, hip.y - h * 0.20f), u * 2.05f)
    drawCartoonHead(Offset(hip.x + w * 0.06f, hip.y - h * 0.30f), u * 1.48f, facingRight = true)
    drawCartoonMotionArrow(Offset(w * 0.48f, knee.y - u * 1.6f), Offset(w * 0.68f, knee.y - u * 1.6f), curve = 0f)
    drawLine(Color.Transparent, heel, toe, strokeWidth = 1f)
}

internal fun DrawScope.drawWorldsGreatestStretch(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.46f, w * 0.60f)

    val bFoot = Offset(w * 0.16f, fy - u * 0.5f)
    val hip = Offset(w * 0.44f, fy - h * 0.28f)
    val fKnee = Offset(w * 0.66f, fy - h * 0.26f)
    val fFoot = Offset(w * 0.70f, fy - u * 0.5f)
    val shoulder = Offset(w * 0.62f, fy - h * 0.40f)
    val baseHand = Offset(w * 0.62f, fy - u * 0.5f)
    val angle = (PI * 0.45 - rep * PI * 0.90).toFloat()
    val armLen = h * 0.28f
    val topHand = Offset(shoulder.x + cos(angle) * armLen * 0.55f, shoulder.y + sin(angle) * armLen)

    drawCartoonCapsule(bFoot, hip, u * 1.15f, CartoonShortsBack)
    drawCartoonSneaker(bFoot, facingRight = true, scale = 0.8f, fill = CartoonShoeShade)
    drawCartoonCapsule(hip, fKnee, u * 1.25f, CartoonShorts, glow = true)
    drawCartoonCapsule(fKnee, fFoot, u * 1.05f, CartoonSkin)
    drawCartoonSneaker(fFoot, facingRight = true, scale = 0.85f)
    drawCartoonTorso(hip, shoulder, u * 2.05f, glow = rep > 0.3f)
    drawCartoonCapsule(shoulder, baseHand, u * 0.88f, CartoonSkinShade)
    drawCartoonHand(baseHand, u * 0.5f)
    drawCartoonCapsule(shoulder, topHand, u * 0.96f, CartoonSkin, glow = true)
    drawCartoonHand(topHand, u * 0.56f)
    drawCartoonHead(Offset(shoulder.x + w * 0.09f, shoulder.y - h * 0.07f), u * 1.48f, facingRight = true)
}
