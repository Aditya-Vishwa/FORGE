package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.ExerciseTemplate
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class ExerciseAnimType {
    PUSH_UP, SQUAT, BARBELL_SQUAT, PULL_UP, PLANK, LUNGE, BURPEE, DIP, MOUNTAIN_CLIMBER,
    BENCH_PRESS, DEADLIFT, OVERHEAD_PRESS, RDL, INCLINE_PRESS, BENT_ROW, FACE_PULL,
    BICEP_CURL, TRICEP_PUSHDOWN,
    JUMPING_JACK, SIT_UP, LEG_RAISE, HIGH_KNEES, GLUTE_BRIDGE, WALL_SIT, RUSSIAN_TWIST,
    SUPERMAN, BICYCLE_CRUNCH,
    HAMSTRING_STRETCH, HIP_FLEXOR_STRETCH, QUAD_STRETCH, CHILDS_POSE, COBRA_STRETCH,
    SHOULDER_STRETCH, CAT_COW, THORACIC_ROTATION, ARM_CIRCLES, HIP_90_90, ANKLE_ROCK,
    WORLDS_GREATEST_STRETCH,
    CHEEK_LIFT, CHEEK_PUFF, BROW_LIFT, EYE_SQUEEZE, FISH_FACE,
    CHIN_LIFT, MEWING, VOWEL_STRETCH, JAW_JUT, TONGUE_PRESS,
    CHIN_TUCK, SIDE_NECK_TILT, NECK_ROTATION, NECK_FLEXION, ISOMETRIC_NECK,
    GENERIC
}

private fun ExerciseAnimType.isCloseUpFace(): Boolean = when (this) {
    ExerciseAnimType.CHEEK_LIFT, ExerciseAnimType.CHEEK_PUFF, ExerciseAnimType.BROW_LIFT,
    ExerciseAnimType.EYE_SQUEEZE, ExerciseAnimType.FISH_FACE, ExerciseAnimType.CHIN_LIFT,
    ExerciseAnimType.MEWING, ExerciseAnimType.VOWEL_STRETCH, ExerciseAnimType.JAW_JUT,
    ExerciseAnimType.TONGUE_PRESS, ExerciseAnimType.CHIN_TUCK, ExerciseAnimType.SIDE_NECK_TILT,
    ExerciseAnimType.NECK_ROTATION, ExerciseAnimType.NECK_FLEXION, ExerciseAnimType.ISOMETRIC_NECK -> true
    else -> false
}

private fun resolveAnimType(name: String): ExerciseAnimType {
    val n = name.lowercase()
    return when {
        "cheekbone" in n || "cheek lift" in n -> ExerciseAnimType.CHEEK_LIFT
        "cheek puff" in n -> ExerciseAnimType.CHEEK_PUFF
        "brow lift" in n -> ExerciseAnimType.BROW_LIFT
        "eye squeeze" in n -> ExerciseAnimType.EYE_SQUEEZE
        "fish face" in n -> ExerciseAnimType.FISH_FACE
        "chin lift" in n || "sky kiss" in n -> ExerciseAnimType.CHIN_LIFT
        "mewing" in n -> ExerciseAnimType.MEWING
        "vowel" in n || "o-e" in n -> ExerciseAnimType.VOWEL_STRETCH
        "jaw jut" in n -> ExerciseAnimType.JAW_JUT
        "tongue" in n -> ExerciseAnimType.TONGUE_PRESS
        "chin tuck" in n -> ExerciseAnimType.CHIN_TUCK
        "side neck" in n -> ExerciseAnimType.SIDE_NECK_TILT
        "neck rotation" in n -> ExerciseAnimType.NECK_ROTATION
        "neck flexion" in n -> ExerciseAnimType.NECK_FLEXION
        "isometric neck" in n -> ExerciseAnimType.ISOMETRIC_NECK
        "world" in n && "greatest" in n -> ExerciseAnimType.WORLDS_GREATEST_STRETCH
        "jumping jack" in n -> ExerciseAnimType.JUMPING_JACK
        "reverse crunch" in n -> ExerciseAnimType.LEG_RAISE
        "hanging leg raise" in n -> ExerciseAnimType.LEG_RAISE
        "flutter kick" in n -> ExerciseAnimType.LEG_RAISE
        "toe touch" in n -> ExerciseAnimType.SIT_UP
        "sit-up" in n || "sit up" in n -> ExerciseAnimType.SIT_UP
        "bicycle" in n -> ExerciseAnimType.BICYCLE_CRUNCH
        "crunch" in n -> ExerciseAnimType.SIT_UP
        "leg raise" in n -> ExerciseAnimType.LEG_RAISE
        "high knee" in n -> ExerciseAnimType.HIGH_KNEES
        "glute bridge" in n -> ExerciseAnimType.GLUTE_BRIDGE
        "wall sit" in n -> ExerciseAnimType.WALL_SIT
        "russian twist" in n -> ExerciseAnimType.RUSSIAN_TWIST
        "superman" in n -> ExerciseAnimType.SUPERMAN
        "dead bug" in n -> ExerciseAnimType.LEG_RAISE
        "hollow" in n -> ExerciseAnimType.LEG_RAISE
        "side plank" in n -> ExerciseAnimType.PLANK
        "hamstring" in n -> ExerciseAnimType.HAMSTRING_STRETCH
        "hip flexor" in n -> ExerciseAnimType.HIP_FLEXOR_STRETCH
        "quad" in n && "stretch" in n -> ExerciseAnimType.QUAD_STRETCH
        "child" in n && "pose" in n -> ExerciseAnimType.CHILDS_POSE
        "cobra" in n -> ExerciseAnimType.COBRA_STRETCH
        "shoulder" in n && "stretch" in n -> ExerciseAnimType.SHOULDER_STRETCH
        "chest opener" in n -> ExerciseAnimType.SHOULDER_STRETCH
        "cat-cow" in n || "cat cow" in n -> ExerciseAnimType.CAT_COW
        "thoracic" in n -> ExerciseAnimType.THORACIC_ROTATION
        "arm circle" in n -> ExerciseAnimType.ARM_CIRCLES
        "90/90" in n -> ExerciseAnimType.HIP_90_90
        "ankle" in n -> ExerciseAnimType.ANKLE_ROCK
        "deep squat" in n -> ExerciseAnimType.SQUAT
        "push-up" in n || "push up" in n -> ExerciseAnimType.PUSH_UP
        "burpee" in n -> ExerciseAnimType.BURPEE
        "mountain climber" in n -> ExerciseAnimType.MOUNTAIN_CLIMBER
        "plank" in n -> ExerciseAnimType.PLANK
        "lunge" in n -> ExerciseAnimType.LUNGE
        "dip" in n -> ExerciseAnimType.DIP
        "pull-up" in n || "lat pulldown" in n -> ExerciseAnimType.PULL_UP
        "incline" in n -> ExerciseAnimType.INCLINE_PRESS
        "bench" in n -> ExerciseAnimType.BENCH_PRESS
        "romanian" in n || "rdl" in n -> ExerciseAnimType.RDL
        "deadlift" in n -> ExerciseAnimType.DEADLIFT
        "overhead" in n && "press" in n -> ExerciseAnimType.OVERHEAD_PRESS
        "row" in n -> ExerciseAnimType.BENT_ROW
        "face pull" in n -> ExerciseAnimType.FACE_PULL
        "curl" in n -> ExerciseAnimType.BICEP_CURL
        "pushdown" in n || "tricep" in n -> ExerciseAnimType.TRICEP_PUSHDOWN
        "barbell" in n && "squat" in n -> ExerciseAnimType.BARBELL_SQUAT
        "squat" in n -> ExerciseAnimType.SQUAT
        else -> ExerciseAnimType.GENERIC
    }
}

fun getExerciseFormCues(name: String): List<String> = when (resolveAnimType(name)) {
    ExerciseAnimType.PUSH_UP -> listOf(
        "Keep a rigid straight line from head through glutes to heels.",
        "Tuck elbows roughly 45° — avoid flaring straight out.",
        "Lower chest close to the floor, pause, then drive up to lockout."
    )
    ExerciseAnimType.SQUAT, ExerciseAnimType.BARBELL_SQUAT -> listOf(
        "Brace core first, then break simultaneously at hips and knees.",
        "Track knees over mid-foot while keeping chest proud.",
        "Reach parallel or below, then drive forcefully through whole foot."
    )
    ExerciseAnimType.PULL_UP -> listOf(
        "Start from a controlled dead hang with shoulders packed down.",
        "Drive elbows toward your ribs rather than shrugging.",
        "Clear the bar with your chin, then lower under full control."
    )
    ExerciseAnimType.PLANK -> listOf(
        "Stack shoulders directly above elbows and forearms.",
        "Squeeze glutes and quads; pull belly button slightly inward.",
        "Breathe steadily — do not let hips sag or pike upward."
    )
    ExerciseAnimType.LUNGE -> listOf(
        "Step long enough so both knees reach ~90° at the bottom.",
        "Keep torso tall and front shin mostly vertical.",
        "Push through the front heel to return to full standing."
    )
    ExerciseAnimType.BURPEE -> listOf(
        "Drop hands firmly under shoulders and kick feet back into plank.",
        "Maintain a flat core during the push-up bottom phase.",
        "Snap feet wide to hands and explode vertically with soft landing."
    )
    ExerciseAnimType.DIP -> listOf(
        "Lock elbows at the top with shoulders pressed down.",
        "Lean torso slightly forward to target chest, upright for triceps.",
        "Lower until elbows hit ~90°, then drive back up smoothly."
    )
    ExerciseAnimType.MOUNTAIN_CLIMBER -> listOf(
        "Hold a crisp high plank with hips level and hands stacked.",
        "Drive one knee rapidly toward the chest without bouncing hips.",
        "Keep rhythmic breathing throughout the entire set."
    )
    ExerciseAnimType.BENCH_PRESS -> listOf(
        "Plant feet flat, retract shoulder blades, slight natural arch.",
        "Lower bar with control to lower sternum/mid-chest.",
        "Press slightly back toward shoulders while keeping wrists stacked."
    )
    ExerciseAnimType.DEADLIFT -> listOf(
        "Bar stays close over mid-foot with lats engaged.",
        "Push the floor away with legs — keep spine neutral.",
        "Finish tall by locking glutes without hyperextending lower back."
    )
    ExerciseAnimType.RDL -> listOf(
        "Keep a soft fixed bend in the knees throughout the rep.",
        "Push hips strictly backward while bar glides down thighs/shins.",
        "Reverse as soon as hamstrings reach full stretch."
    )
    ExerciseAnimType.OVERHEAD_PRESS -> listOf(
        "Squeeze glutes and abs so ribs do not flare forward.",
        "Press vertically past the face, gently tucking head through at top.",
        "Lower smoothly to front rack just above collarbones."
    )
    ExerciseAnimType.INCLINE_PRESS -> listOf(
        "Keep upper back pinned against the 30° bench.",
        "Lower dumbbells outside upper chest for a deep stretch.",
        "Press along a smooth arc without clanking weights together."
    )
    ExerciseAnimType.BENT_ROW -> listOf(
        "Hinge hips back to a stable ~45° torso angle.",
        "Pull elbows back toward hips, squeezing shoulder blades together.",
        "Control the eccentric back to full arm hang without rounding."
    )
    ExerciseAnimType.FACE_PULL -> listOf(
        "Set pulley near upper chest or eye height.",
        "Pull rope toward forehead while flaring thumbs backward.",
        "Hold peak contraction for 1 second before returning slowly."
    )
    ExerciseAnimType.BICEP_CURL -> listOf(
        "Pin elbows gently at your sides — avoid swinging torso.",
        "Curl smoothly up while supinating wrists slightly.",
        "Lower slowly to full arm extension on every rep."
    )
    ExerciseAnimType.TRICEP_PUSHDOWN -> listOf(
        "Keep elbows anchored beside your ribs throughout.",
        "Extend forearms fully downward and split rope slightly at bottom.",
        "Control the cable up until forearms break parallel."
    )
    ExerciseAnimType.JUMPING_JACK -> listOf(
        "Land softly on the balls of your feet with knees slightly bent.",
        "Sweep arms fully overhead as legs jump wide apart.",
        "Maintain steady rhythm and keep core lightly braced."
    )
    ExerciseAnimType.SIT_UP -> listOf(
        "Keep knees bent and feet anchored flat on the floor.",
        "Curl torso upward with abs — avoid yanking your neck.",
        "Lower back slowly vertebra by vertebra with control."
    )
    ExerciseAnimType.LEG_RAISE -> listOf(
        "Press your lower back gently into the floor throughout.",
        "Keep legs straight and lift smoothly to 90°.",
        "Lower heels near the floor without arching your spine."
    )
    ExerciseAnimType.HIGH_KNEES -> listOf(
        "Drive knees above hip height rapidly with tall posture.",
        "Pump opposite arms briskly to keep balance and cadence.",
        "Land quietly on your forefeet — never stomp your heels."
    )
    ExerciseAnimType.GLUTE_BRIDGE -> listOf(
        "Place heels under knees about hip-width apart.",
        "Drive through heels and squeeze glutes hard at the top.",
        "Avoid overarching your lower back — pause 1 second at top."
    )
    ExerciseAnimType.WALL_SIT -> listOf(
        "Slide down until thighs are parallel and knees sit at 90°.",
        "Keep entire back and shoulders pressed flush against the wall.",
        "Breathe evenly and distribute weight across both heels."
    )
    ExerciseAnimType.RUSSIAN_TWIST -> listOf(
        "Lean torso back ~45° with chest proud and spine long.",
        "Rotate shoulders side to side — not just swinging hands.",
        "Keep lower body still and control every twist."
    )
    ExerciseAnimType.BICYCLE_CRUNCH -> listOf(
        "Keep lower back flat against the mat on every rep.",
        "Bring opposite elbow smoothly toward the driving knee.",
        "Extend the free leg fully without rushing the tempo."
    )
    ExerciseAnimType.SUPERMAN -> listOf(
        "Lift chest, arms, and thighs off the floor simultaneously.",
        "Keep neck neutral — look slightly downward at the mat.",
        "Hold the peak squeeze for 1–2 seconds before lowering."
    )
    ExerciseAnimType.HAMSTRING_STRETCH -> listOf(
        "Hinge forward from the hips with a flat, neutral back.",
        "Relax toes gently upward to feel a deep posterior stretch.",
        "Exhale slowly and sink slightly deeper without bouncing."
    )
    ExerciseAnimType.HIP_FLEXOR_STRETCH -> listOf(
        "Tuck your tailbone slightly under before shifting forward.",
        "Keep torso tall — feel the stretch along the back hip front.",
        "Hold calmly and switch sides for equal duration."
    )
    ExerciseAnimType.QUAD_STRETCH -> listOf(
        "Keep knees close together and stand tall with core braced.",
        "Gently draw your heel toward your glute without arching.",
        "Hold steady and switch legs for balanced mobility."
    )
    ExerciseAnimType.CHILDS_POSE -> listOf(
        "Sit hips back toward your heels while reaching hands far ahead.",
        "Let chest and forehead settle gently toward the floor.",
        "Take slow, deep belly breaths into your lower ribs."
    )
    ExerciseAnimType.COBRA_STRETCH -> listOf(
        "Keep hips heavy on the mat and press gently through palms.",
        "Draw shoulders down away from ears to open the chest.",
        "Stop before any pinching sensation in your lower back."
    )
    ExerciseAnimType.SHOULDER_STRETCH -> listOf(
        "Keep the stretched shoulder relaxed down away from your ear.",
        "Pull smoothly across your chest until you feel a mild stretch.",
        "Breathe deeply — switch arms after the hold timer."
    )
    ExerciseAnimType.CAT_COW -> listOf(
        "Exhale as you round your spine high and tuck your chin (Cat).",
        "Inhale as you drop your belly and lift your chest/gaze (Cow).",
        "Move slowly through every segment of your spine."
    )
    ExerciseAnimType.THORACIC_ROTATION -> listOf(
        "Keep hips square over your knees during the rotation.",
        "Follow your reaching hand with your eyes to rotate the upper back.",
        "Pause briefly at the top before threading down cleanly."
    )
    ExerciseAnimType.ARM_CIRCLES -> listOf(
        "Keep torso tall and shoulders away from your ears.",
        "Start with small controlled circles and expand gradually.",
        "Perform equal reps forward and backward."
    )
    ExerciseAnimType.HIP_90_90 -> listOf(
        "Keep both knees bent roughly 90° as you windshield-wiper legs.",
        "Sit tall without collapsing forward through your chest.",
        "Move deliberately through both internal and external hip rotation."
    )
    ExerciseAnimType.ANKLE_ROCK -> listOf(
        "Keep your front heel glued completely flat to the floor.",
        "Drive your knee forward straight over your second/third toe.",
        "Pause 2 seconds at peak knee travel before rocking back."
    )
    ExerciseAnimType.WORLDS_GREATEST_STRETCH -> listOf(
        "Step into a long lunge with the back leg straight and active.",
        "Drop inside elbow near the front ankle, then rotate skyward.",
        "Open chest fully at the top while keeping hips steady."
    )
    ExerciseAnimType.CHEEK_LIFT -> listOf(
        "Smile gently and lift your cheekbones straight up toward your eyes.",
        "Keep eyes relaxed — avoid scrunching your crow's feet hard.",
        "Hold the lift smoothly, breathe through your nose, then relax."
    )
    ExerciseAnimType.CHEEK_PUFF -> listOf(
        "Close lips softly and fill your cheeks with air.",
        "Transfer the air slowly from left cheek to right cheek.",
        "Keep shoulders relaxed and jaw unclenched."
    )
    ExerciseAnimType.BROW_LIFT -> listOf(
        "Rest fingertips lightly above your eyebrows for gentle resistance.",
        "Lift brows softly against your fingers without wrinkling hard.",
        "Hold 2 seconds, relax completely, and repeat smoothly."
    )
    ExerciseAnimType.EYE_SQUEEZE -> listOf(
        "Close eyes softly and engage lower eyelids slightly.",
        "Pause 2 seconds without straining your forehead or jaw.",
        "Open eyes wide and blink calmly between reps."
    )
    ExerciseAnimType.FISH_FACE -> listOf(
        "Gently suck cheeks inward while pursing lips like a fish.",
        "Hold light tension — do not bite the inside of your cheeks.",
        "Relax completely after each hold to release jaw tension."
    )
    ExerciseAnimType.CHIN_LIFT -> listOf(
        "Sit tall and tilt your head smoothly up toward the ceiling.",
        "Pucker lips softly upward until you feel a light front-neck stretch.",
        "Avoid crunching the back of your neck; lower gently."
    )
    ExerciseAnimType.MEWING -> listOf(
        "Rest the entire tongue softly against the roof of your mouth.",
        "Keep teeth barely apart or lightly touching with lips closed.",
        "Breathe exclusively through your nose with relaxed shoulders."
    )
    ExerciseAnimType.VOWEL_STRETCH -> listOf(
        "Open mouth smoothly into a tall, relaxed 'O' shape.",
        "Transition into a wide, controlled 'E' smile feeling your jawline.",
        "Move slowly — stop if your jaw joint clicks or feels sore."
    )
    ExerciseAnimType.JAW_JUT -> listOf(
        "Glide your lower jaw gently forward just a few millimeters.",
        "Hold lightly for 2 seconds while keeping neck tall.",
        "Return smoothly to neutral; never force past comfort."
    )
    ExerciseAnimType.TONGUE_PRESS -> listOf(
        "Press the flat of your tongue firmly up against the hard palate.",
        "Feel the area under your chin tighten gently without clenching teeth.",
        "Hold 3 seconds, release completely, and repeat."
    )
    ExerciseAnimType.CHIN_TUCK -> listOf(
        "Look straight ahead and glide your chin horizontally backward.",
        "Think of making a light 'double chin' without tilting your nose down.",
        "Hold 3 seconds to strengthen deep neck stabilizers."
    )
    ExerciseAnimType.SIDE_NECK_TILT -> listOf(
        "Drop both shoulders low and bring one ear gently toward the shoulder.",
        "Never yank with your hand — let light gravity create the stretch.",
        "Breathe slowly and switch sides for equal holds."
    )
    ExerciseAnimType.NECK_ROTATION -> listOf(
        "Keep chin level and slowly turn your head over one shoulder.",
        "Pause briefly at a comfortable end range, then glide to the other side.",
        "Move calmly with zero jerky or fast swinging."
    )
    ExerciseAnimType.NECK_FLEXION -> listOf(
        "Gently lower your chin toward your chest to lengthen the back neck.",
        "Slowly return tall and look slightly upward without pinching.",
        "Stop immediately if you feel dizziness or sharp pain."
    )
    ExerciseAnimType.ISOMETRIC_NECK -> listOf(
        "Place your palm gently against the side of your head.",
        "Push head lightly into your hand (~30% effort) with zero movement.",
        "Keep breathing steadily and switch sides evenly."
    )
    ExerciseAnimType.GENERIC -> listOf(
        "Use a controlled lowering phase (2–3 seconds).",
        "Keep core braced and spine neutral throughout the rep.",
        "Prioritize full range of motion before adding extra load."
    )
}

private fun phaseLabel(type: ExerciseAnimType, p: Float): String = when (type) {
    ExerciseAnimType.PLANK, ExerciseAnimType.WALL_SIT, ExerciseAnimType.MEWING ->
        if (p < 0.5f) "BRACE & BREATHE" else "HOLD POSTURE"
    ExerciseAnimType.HAMSTRING_STRETCH, ExerciseAnimType.HIP_FLEXOR_STRETCH,
    ExerciseAnimType.QUAD_STRETCH, ExerciseAnimType.CHILDS_POSE,
    ExerciseAnimType.COBRA_STRETCH, ExerciseAnimType.SHOULDER_STRETCH,
    ExerciseAnimType.SIDE_NECK_TILT ->
        if (p < 0.5f) "INHALE & RELAX" else "DEEPEN HOLD"
    ExerciseAnimType.CHEEK_PUFF -> if (p < 0.5f) "PUFF LEFT" else "PUFF RIGHT"
    ExerciseAnimType.VOWEL_STRETCH -> if (p < 0.5f) "SHAPE 'O'" else "SHAPE 'E'"
    ExerciseAnimType.NECK_ROTATION -> if (p < 0.5f) "TURN RIGHT" else "TURN LEFT"
    ExerciseAnimType.NECK_FLEXION -> if (p < 0.5f) "CHIN DOWN" else "LOOK UP"
    ExerciseAnimType.ISOMETRIC_NECK -> if (p < 0.5f) "PRESS RIGHT" else "PRESS LEFT"
    ExerciseAnimType.CHIN_TUCK -> if (p < 0.5f) "GLIDE BACK" else "RELAX"
    ExerciseAnimType.CHEEK_LIFT, ExerciseAnimType.BROW_LIFT, ExerciseAnimType.EYE_SQUEEZE,
    ExerciseAnimType.FISH_FACE, ExerciseAnimType.CHIN_LIFT, ExerciseAnimType.JAW_JUT,
    ExerciseAnimType.TONGUE_PRESS -> if (p < 0.5f) "ENGAGE & HOLD" else "RELEASE"
    ExerciseAnimType.CAT_COW -> if (p < 0.5f) "CAT (ARCH)" else "COW (DROP)"
    ExerciseAnimType.THORACIC_ROTATION, ExerciseAnimType.WORLDS_GREATEST_STRETCH ->
        if (p < 0.5f) "ROTATE OPEN" else "RETURN"
    ExerciseAnimType.HIGH_KNEES, ExerciseAnimType.BICYCLE_CRUNCH, ExerciseAnimType.RUSSIAN_TWIST, ExerciseAnimType.HIP_90_90 ->
        if (p < 0.5f) "LEFT SIDE" else "RIGHT SIDE"
    ExerciseAnimType.JUMPING_JACK -> if (p < 0.5f) "JUMP WIDE" else "SNAP IN"
    ExerciseAnimType.SIT_UP, ExerciseAnimType.LEG_RAISE, ExerciseAnimType.GLUTE_BRIDGE, ExerciseAnimType.SUPERMAN ->
        if (p < 0.48f) "LIFT & SQUEEZE" else "CONTROL DOWN"
    ExerciseAnimType.BURPEE -> when {
        p < 0.22f -> "SQUAT DOWN"
        p < 0.45f -> "PLANK / DROP"
        p < 0.65f -> "PUSH-UP"
        p < 0.82f -> "SNAP IN"
        else -> "JUMP UP"
    }
    ExerciseAnimType.MOUNTAIN_CLIMBER -> if (p < 0.5f) "LEFT DRIVE" else "RIGHT DRIVE"
    ExerciseAnimType.PULL_UP, ExerciseAnimType.BENT_ROW, ExerciseAnimType.FACE_PULL, ExerciseAnimType.BICEP_CURL, ExerciseAnimType.DEADLIFT ->
        if (p < 0.48f) "PULL" else if (p < 0.58f) "SQUEEZE" else "CONTROL"
    ExerciseAnimType.OVERHEAD_PRESS -> if (p < 0.48f) "DRIVE UP" else if (p < 0.58f) "LOCKOUT" else "LOWER"
    else -> if (p < 0.46f) "LOWER" else if (p < 0.56f) "PAUSE" else "DRIVE UP"
}

@Composable
fun ExerciseAnimationPreview(
    exerciseName: String,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    slowMo: Boolean = false,
    onPhaseChanged: ((String) -> Unit)? = null
) {
    val animType = remember(exerciseName) { resolveAnimType(exerciseName) }
    val durationMs = remember(animType, slowMo) {
        val base = when (animType) {
            ExerciseAnimType.BURPEE -> 2800
            ExerciseAnimType.MOUNTAIN_CLIMBER, ExerciseAnimType.HIGH_KNEES -> 900
            ExerciseAnimType.JUMPING_JACK -> 1050
            ExerciseAnimType.PLANK, ExerciseAnimType.WALL_SIT, ExerciseAnimType.CHILDS_POSE,
            ExerciseAnimType.MEWING -> 2500
            ExerciseAnimType.CHEEK_PUFF, ExerciseAnimType.VOWEL_STRETCH, ExerciseAnimType.NECK_ROTATION,
            ExerciseAnimType.SIDE_NECK_TILT, ExerciseAnimType.NECK_FLEXION, ExerciseAnimType.ISOMETRIC_NECK,
            ExerciseAnimType.HAMSTRING_STRETCH, ExerciseAnimType.HIP_FLEXOR_STRETCH,
            ExerciseAnimType.QUAD_STRETCH, ExerciseAnimType.COBRA_STRETCH,
            ExerciseAnimType.SHOULDER_STRETCH, ExerciseAnimType.CAT_COW,
            ExerciseAnimType.THORACIC_ROTATION, ExerciseAnimType.WORLDS_GREATEST_STRETCH -> 2600
            else -> 1950
        }
        if (slowMo) base * 2 else base
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ex_anim")
    val rawCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ex_cycle"
    )
    val frozenPhase = remember { mutableFloatStateOf(0.5f) }
    LaunchedEffect(isPlaying, rawCycle) {
        if (isPlaying) {
            frozenPhase.floatValue = rawCycle
            onPhaseChanged?.invoke(phaseLabel(animType, rawCycle))
        }
    }
    val p = if (isPlaying) rawCycle else frozenPhase.floatValue
    val rep = ((1f - cos(p * 2f * PI.toFloat())) * 0.5f).coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(CartoonWallBottom)
    ) {
        drawCartoonStage(closeUp = animType.isCloseUpFace())
        when (animType) {
            ExerciseAnimType.PUSH_UP -> drawPushUp(rep)
            ExerciseAnimType.SQUAT -> drawSquat(rep, withBar = false)
            ExerciseAnimType.BARBELL_SQUAT -> drawSquat(rep, withBar = true)
            ExerciseAnimType.PULL_UP -> drawPullUp(rep)
            ExerciseAnimType.PLANK -> drawPlank(p)
            ExerciseAnimType.LUNGE -> drawLunge(rep)
            ExerciseAnimType.BURPEE -> drawBurpee(p)
            ExerciseAnimType.DIP -> drawDip(rep)
            ExerciseAnimType.MOUNTAIN_CLIMBER -> drawMountainClimber(p)
            ExerciseAnimType.BENCH_PRESS -> drawBenchPress(rep)
            ExerciseAnimType.DEADLIFT -> drawDeadlift(rep, isRdl = false)
            ExerciseAnimType.RDL -> drawDeadlift(rep, isRdl = true)
            ExerciseAnimType.OVERHEAD_PRESS -> drawOverheadPress(rep)
            ExerciseAnimType.INCLINE_PRESS -> drawInclinePress(rep)
            ExerciseAnimType.BENT_ROW -> drawBentRow(rep)
            ExerciseAnimType.FACE_PULL -> drawFacePull(rep)
            ExerciseAnimType.BICEP_CURL -> drawBicepCurl(rep)
            ExerciseAnimType.TRICEP_PUSHDOWN -> drawTricepPushdown(rep)
            ExerciseAnimType.JUMPING_JACK -> drawJumpingJack(rep)
            ExerciseAnimType.SIT_UP -> drawSitUp(rep)
            ExerciseAnimType.LEG_RAISE -> drawLegRaise(rep)
            ExerciseAnimType.HIGH_KNEES -> drawHighKnees(p)
            ExerciseAnimType.GLUTE_BRIDGE -> drawGluteBridge(rep)
            ExerciseAnimType.WALL_SIT -> drawWallSit(p)
            ExerciseAnimType.RUSSIAN_TWIST -> drawRussianTwist(p)
            ExerciseAnimType.SUPERMAN -> drawSuperman(rep)
            ExerciseAnimType.BICYCLE_CRUNCH -> drawBicycleCrunch(p)
            ExerciseAnimType.HAMSTRING_STRETCH -> drawHamstringStretch(rep)
            ExerciseAnimType.HIP_FLEXOR_STRETCH -> drawHipFlexorStretch(rep)
            ExerciseAnimType.QUAD_STRETCH -> drawQuadStretch(rep)
            ExerciseAnimType.CHILDS_POSE -> drawChildsPose(p)
            ExerciseAnimType.COBRA_STRETCH -> drawCobraStretch(rep)
            ExerciseAnimType.SHOULDER_STRETCH -> drawShoulderStretch(rep)
            ExerciseAnimType.CAT_COW -> drawCatCow(rep)
            ExerciseAnimType.THORACIC_ROTATION -> drawThoracicRotation(rep)
            ExerciseAnimType.ARM_CIRCLES -> drawArmCircles(p)
            ExerciseAnimType.HIP_90_90 -> drawHip9090(rep)
            ExerciseAnimType.ANKLE_ROCK -> drawAnkleRock(rep)
            ExerciseAnimType.WORLDS_GREATEST_STRETCH -> drawWorldsGreatestStretch(rep)
            ExerciseAnimType.CHEEK_LIFT -> drawCheekLift(rep)
            ExerciseAnimType.CHEEK_PUFF -> drawCheekPuff(p)
            ExerciseAnimType.BROW_LIFT -> drawBrowLift(rep)
            ExerciseAnimType.EYE_SQUEEZE -> drawEyeSqueeze(rep)
            ExerciseAnimType.FISH_FACE -> drawFishFace(rep)
            ExerciseAnimType.CHIN_LIFT -> drawChinLift(rep)
            ExerciseAnimType.MEWING -> drawMewing(p)
            ExerciseAnimType.VOWEL_STRETCH -> drawVowelStretch(p)
            ExerciseAnimType.JAW_JUT -> drawJawJut(rep)
            ExerciseAnimType.TONGUE_PRESS -> drawTonguePress(rep)
            ExerciseAnimType.CHIN_TUCK -> drawChinTuck(rep)
            ExerciseAnimType.SIDE_NECK_TILT -> drawSideNeckTilt(p)
            ExerciseAnimType.NECK_ROTATION -> drawNeckRotation(p)
            ExerciseAnimType.NECK_FLEXION -> drawNeckFlexion(p)
            ExerciseAnimType.ISOMETRIC_NECK -> drawIsometricNeck(p)
            ExerciseAnimType.GENERIC -> drawGenericPulse(p)
        }
    }
}

@Composable
fun ExerciseFormDialog(
    exercise: ExerciseTemplate,
    onDismiss: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(true) }
    var slowMo by remember { mutableStateOf(false) }
    var currentPhase by remember { mutableStateOf("READY") }
    val cues = remember(exercise.name) { getExerciseFormCues(exercise.name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = {
            Column {
                Text(
                    text = exercise.name.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ForgeWhite
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ForgeBadgePill(exercise.muscleGroup, ForgeRed)
                    ForgeBadgePill(currentPhase, ForgeWhite)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    ExerciseAnimationPreview(
                        exerciseName = exercise.name,
                        isPlaying = isPlaying,
                        slowMo = slowMo,
                        onPhaseChanged = { currentPhase = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("exercise_demo_canvas")
                    )
                    Surface(
                        color = Color.Transparent,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, ForgeDarkRed),
                        modifier = Modifier.fillMaxSize()
                    ) {}
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForgeOutlinedButton(
                        text = if (isPlaying) "Pause" else "Play",
                        icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        borderColor = ForgeBorderStrong,
                        modifier = Modifier.weight(1f),
                        onClick = { isPlaying = !isPlaying }
                    )
                    ForgeOutlinedButton(
                        text = if (slowMo) "0.5× ON" else "0.5× Slow",
                        icon = Icons.Default.SlowMotionVideo,
                        borderColor = if (slowMo) ForgeRed else ForgeBorderStrong,
                        contentColor = if (slowMo) ForgeRedBright else ForgeWhite,
                        modifier = Modifier.weight(1f),
                        onClick = { slowMo = !slowMo }
                    )
                }

                Text("FORM CUES", style = MaterialTheme.typography.labelSmall, color = ForgeRedBright)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    cues.forEachIndexed { idx, cue ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "${idx + 1}.",
                                style = MaterialTheme.typography.labelMedium,
                                color = ForgeRed,
                                modifier = Modifier.width(20.dp)
                            )
                            Text(
                                text = cue,
                                style = MaterialTheme.typography.bodySmall,
                                color = ForgeWhite
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("GOT IT", color = ForgeRed, style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

@Composable
fun ExerciseThumbnailCard(
    exerciseName: String,
    width: Dp = 90.dp,
    height: Dp = 70.dp,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = width, height = height)
            .clickable(onClick = onClick)
            .testTag("exercise_thumb_${exerciseName.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(8.dp),
        color = CartoonWallBottom,
        border = BorderStroke(1.dp, ForgeDarkRed)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ExerciseAnimationPreview(
                exerciseName = exerciseName,
                isPlaying = true,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = ForgeBlack.copy(alpha = 0.72f),
                shape = RoundedCornerShape(topStart = 6.dp),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Text(
                    text = "DEMO",
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgeRedBright,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
    }
}

// ============================================================================
// CARTOON STRENGTH & CALISTHENICS ATHLETE DEMOS
// ============================================================================

private fun DrawScope.drawPushUp(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.46f, w * 0.64f)

    val foot = Offset(w * 0.16f, fy - u * 0.55f)
    val hand = Offset(w * 0.71f, fy - u * 0.5f)
    val shoulderY = fy - h * (0.41f - rep * 0.22f)
    val shoulder = Offset(w * 0.69f, shoulderY)
    val hipY = foot.y + (shoulder.y - foot.y) * 0.50f
    val hip = Offset(w * 0.43f, hipY)
    val elbow = Offset(w * 0.60f - rep * w * 0.04f, (shoulder.y + hand.y) * 0.5f - rep * h * 0.04f)
    val hd = Offset(shoulder.x + w * 0.11f, shoulder.y - h * 0.06f)

    drawCartoonSneaker(foot, facingRight = false, scale = 0.85f)
    drawCartoonCapsule(foot, hip, u * 1.18f, CartoonShorts)
    drawCartoonTorso(hip, shoulder, u * 2.15f, glow = rep > 0.35f)
    drawCartoonCapsule(shoulder, elbow, u * 0.96f, CartoonSkin, glow = rep > 0.35f)
    drawCartoonCapsule(elbow, hand, u * 0.88f, CartoonSkin)
    drawCartoonHand(hand, u * 0.56f)
    drawCartoonHead(hd, u * 1.50f, facingRight = true, effort = rep)
    drawCartoonMotionArrow(Offset(w * 0.84f, fy - h * 0.44f), Offset(w * 0.84f, fy - h * 0.18f), curve = 0f)
}

private fun DrawScope.drawSquat(rep: Float, withBar: Boolean) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.49f, w * 0.34f)

    val ankle = Offset(w * 0.48f, fy - u * 0.5f)
    val knee = Offset(w * (0.50f + rep * 0.11f), fy - h * (0.24f - rep * 0.02f))
    val hip = Offset(w * (0.46f - rep * 0.14f), fy - h * (0.46f - rep * 0.21f))
    val shoulder = Offset(w * (0.48f + rep * 0.04f), fy - h * (0.68f - rep * 0.19f))
    val hd = Offset(shoulder.x + w * 0.02f, shoulder.y - h * 0.12f)

    drawCartoonCapsule(ankle, knee, u * 1.08f, CartoonSkin)
    drawCartoonSneaker(ankle, facingRight = true, scale = 0.9f)
    drawCartoonCapsule(knee, hip, u * 1.32f, CartoonShorts, glow = rep > 0.3f)
    drawCartoonTorso(hip, shoulder, u * 2.2f)
    if (withBar) {
        val barPos = Offset(shoulder.x - w * 0.03f, shoulder.y - h * 0.02f)
        drawCartoonCapsule(shoulder, Offset(barPos.x + w * 0.06f, barPos.y + h * 0.09f), u * 0.88f, CartoonSkin)
        drawCartoonBarbell(barPos, plateRadius = u * 1.9f)
    } else {
        val hand = Offset(shoulder.x + w * (0.12f + rep * 0.10f), shoulder.y + h * (0.10f - rep * 0.07f))
        drawCartoonCapsule(shoulder, hand, u * 0.92f, CartoonSkin)
        drawCartoonHand(hand, u * 0.54f)
    }
    drawCartoonHead(hd, u * 1.56f, facingRight = true, effort = rep)
    drawCartoonMotionArrow(Offset(w * 0.22f, fy - h * 0.56f), Offset(w * 0.22f, fy - h * 0.30f), curve = 0f)
}

private fun DrawScope.drawPullUp(rep: Float) {
    val w = size.width
    val h = size.height
    val u = cUnit()
    val barY = h * 0.16f
    drawCartoonShadow(w * 0.50f, w * 0.26f, 0.26f)
    drawCartoonCapsule(Offset(w * 0.14f, barY), Offset(w * 0.86f, barY), u * 0.82f, CartoonProp, highlight = CartoonPropLight.copy(alpha = 0.45f))

    val lift = rep * h * 0.22f
    val shoulderY = h * 0.43f - lift
    val shoulderL = Offset(w * 0.41f, shoulderY)
    val shoulderR = Offset(w * 0.59f, shoulderY)
    val gripL = Offset(w * 0.33f, barY)
    val gripR = Offset(w * 0.67f, barY)
    val elbowL = Offset(w * (0.35f - rep * 0.08f), (gripL.y + shoulderL.y) * 0.52f + rep * h * 0.07f)
    val elbowR = Offset(w * (0.65f + rep * 0.08f), (gripR.y + shoulderR.y) * 0.52f + rep * h * 0.07f)
    val hip = Offset(w * 0.50f, shoulderY + h * 0.24f)
    val knee = Offset(w * 0.50f, hip.y + h * 0.15f)
    val foot = Offset(w * 0.52f, (knee.y + h * 0.13f).coerceAtMost(h * 0.90f))

    drawCartoonCapsule(shoulderL, elbowL, u * 0.98f, CartoonSkin, glow = rep > 0.3f)
    drawCartoonCapsule(elbowL, gripL, u * 0.90f, CartoonSkin)
    drawCartoonCapsule(shoulderR, elbowR, u * 0.98f, CartoonSkin, glow = rep > 0.3f)
    drawCartoonCapsule(elbowR, gripR, u * 0.90f, CartoonSkin)
    drawCartoonHand(gripL, u * 0.56f)
    drawCartoonHand(gripR, u * 0.56f)
    drawCartoonCapsule(Offset(w * 0.46f, hip.y), Offset(w * 0.46f, knee.y), u * 1.15f, CartoonShorts)
    drawCartoonCapsule(Offset(w * 0.54f, hip.y), Offset(w * 0.54f, knee.y), u * 1.15f, CartoonShorts)
    drawCartoonCapsule(Offset(w * 0.46f, knee.y), Offset(w * 0.46f, foot.y), u * 0.95f, CartoonSkin)
    drawCartoonCapsule(Offset(w * 0.54f, knee.y), Offset(w * 0.54f, foot.y), u * 0.95f, CartoonSkin)
    drawCartoonSneaker(Offset(w * 0.46f, foot.y), facingRight = false, scale = 0.72f)
    drawCartoonSneaker(Offset(w * 0.54f, foot.y), facingRight = true, scale = 0.72f)
    drawCartoonTorso(hip, Offset(w * 0.50f, shoulderY), u * 2.4f, glow = rep > 0.3f, frontView = true)
    drawCartoonHead(Offset(w * 0.50f, shoulderY - h * 0.12f), u * 1.56f, frontView = true, effort = rep)
}

private fun DrawScope.drawPlank(p: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val pulse = 0.5f + 0.5f * sin(p * 2f * PI.toFloat())
    drawCartoonShadow(w * 0.46f, w * 0.68f)

    val foot = Offset(w * 0.14f, fy - u * 0.5f)
    val hip = Offset(w * 0.44f, fy - h * (0.28f + pulse * 0.014f))
    val shoulder = Offset(w * 0.71f, fy - h * 0.30f)
    val elbow = Offset(w * 0.71f, fy - u * 0.52f)
    val hand = Offset(w * 0.82f, fy - u * 0.52f)

    drawCartoonSneaker(foot, facingRight = false, scale = 0.85f)
    drawCartoonCapsule(foot, hip, u * 1.18f, CartoonShorts)
    drawCartoonTorso(hip, shoulder, u * 2.15f, glow = pulse > 0.2f)
    drawCartoonCapsule(shoulder, elbow, u * 0.96f, CartoonSkin)
    drawCartoonCapsule(elbow, hand, u * 0.88f, CartoonSkin)
    drawCartoonHand(hand, u * 0.52f)
    drawCartoonHead(Offset(shoulder.x + w * 0.11f, shoulder.y - h * 0.05f), u * 1.48f, facingRight = true, effort = 0.65f)
}

private fun DrawScope.drawLunge(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.47f, w * 0.52f)

    val drop = rep * h * 0.17f
    val hip = Offset(w * 0.48f, fy - h * 0.46f + drop)
    val shoulder = Offset(w * 0.49f, hip.y - h * 0.24f)
    val fKnee = Offset(w * (0.58f + rep * 0.09f), fy - h * 0.23f + drop * 0.2f)
    val fFoot = Offset(w * 0.70f, fy - u * 0.5f)
    val bKnee = Offset(w * (0.40f - rep * 0.07f), fy - h * 0.22f + drop * 0.88f)
    val bFoot = Offset(w * 0.22f, fy - u * 0.5f)

    // Back leg
    drawCartoonCapsule(hip, bKnee, u * 1.15f, CartoonShortsBack)
    drawCartoonCapsule(bKnee, bFoot, u * 0.98f, CartoonSkinShade)
    drawCartoonSneaker(bFoot, facingRight = true, scale = 0.82f, fill = CartoonShoeShade)
    // Torso
    drawCartoonTorso(hip, shoulder, u * 2.15f)
    // Front leg
    drawCartoonCapsule(hip, fKnee, u * 1.30f, CartoonShorts, glow = rep > 0.3f)
    drawCartoonCapsule(fKnee, fFoot, u * 1.06f, CartoonSkin)
    drawCartoonSneaker(fFoot, facingRight = true, scale = 0.88f)
    drawCartoonHead(Offset(shoulder.x, shoulder.y - h * 0.12f), u * 1.54f, facingRight = true, effort = rep)
    drawCartoonMotionArrow(Offset(w * 0.48f, fy - h * 0.70f), Offset(w * 0.48f, fy - h * 0.48f), curve = 0f)
}

private fun DrawScope.drawBurpee(p: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    when {
        p < 0.25f -> drawSquat(p / 0.25f, withBar = false)
        p < 0.72f -> {
            val sub = ((p - 0.25f) / 0.47f)
            val pushRep = ((1f - cos(sub * 2f * PI.toFloat())) * 0.5f).coerceIn(0f, 1f)
            drawPushUp(pushRep)
        }
        else -> {
            val sub = (p - 0.72f) / 0.28f
            val jump = sin(sub * PI.toFloat()).coerceIn(0f, 1f) * h * 0.18f
            drawCartoonShadow(w * 0.50f, w * 0.28f, 0.38f - jump / h)
            val foot = Offset(w * 0.50f, fy - u * 0.5f - jump)
            val knee = Offset(w * 0.51f, foot.y - h * 0.19f)
            val hip = Offset(w * 0.49f, knee.y - h * 0.19f)
            val shoulder = Offset(w * 0.50f, hip.y - h * 0.22f)
            drawCartoonCapsule(foot, knee, u * 1.05f, CartoonSkin)
            drawCartoonSneaker(foot, facingRight = true, scale = 0.85f)
            drawCartoonCapsule(knee, hip, u * 1.25f, CartoonShorts, glow = true)
            drawCartoonTorso(hip, shoulder, u * 2.2f, frontView = true, glow = true)
            drawCartoonCapsule(shoulder, Offset(shoulder.x - w * 0.10f, shoulder.y - h * 0.17f), u * 0.92f, CartoonSkin)
            drawCartoonCapsule(shoulder, Offset(shoulder.x + w * 0.10f, shoulder.y - h * 0.17f), u * 0.92f, CartoonSkin)
            drawCartoonHand(Offset(shoulder.x - w * 0.10f, shoulder.y - h * 0.17f), u * 0.52f)
            drawCartoonHand(Offset(shoulder.x + w * 0.10f, shoulder.y - h * 0.17f), u * 0.52f)
            drawCartoonHead(Offset(shoulder.x, shoulder.y - h * 0.11f), u * 1.50f, frontView = true, effort = 1f)
        }
    }
}

private fun DrawScope.drawDip(rep: Float) {
    val w = size.width
    val h = size.height
    val u = cUnit()
    val barY = h * 0.50f
    drawCartoonShadow(w * 0.50f, w * 0.42f, 0.35f)
    drawCartoonCapsule(Offset(w * 0.26f, barY), Offset(w * 0.26f, cFloorY()), u * 0.72f, CartoonProp, highlight = null)
    drawCartoonCapsule(Offset(w * 0.74f, barY), Offset(w * 0.74f, cFloorY()), u * 0.72f, CartoonProp, highlight = null)
    drawCartoonCapsule(Offset(w * 0.22f, barY), Offset(w * 0.78f, barY), u * 0.82f, CartoonPropLight)

    val hand = Offset(w * 0.50f, barY - u * 0.2f)
    val drop = rep * h * 0.16f
    val shoulder = Offset(w * 0.54f, h * 0.28f + drop)
    val elbow = Offset(w * (0.43f - rep * 0.05f), (hand.y + shoulder.y) * 0.5f - rep * h * 0.04f)
    val hip = Offset(w * 0.48f, shoulder.y + h * 0.25f)
    val knee = Offset(w * 0.44f, hip.y + h * 0.15f)
    val foot = Offset(w * 0.36f, knee.y + h * 0.11f)

    drawCartoonCapsule(knee, foot, u * 1.0f, CartoonSkin)
    drawCartoonSneaker(foot, facingRight = true, scale = 0.8f)
    drawCartoonCapsule(hip, knee, u * 1.22f, CartoonShorts)
    drawCartoonTorso(hip, shoulder, u * 2.15f, glow = rep > 0.3f)
    drawCartoonCapsule(shoulder, elbow, u * 0.96f, CartoonSkin, glow = rep > 0.3f)
    drawCartoonCapsule(elbow, hand, u * 0.88f, CartoonSkin)
    drawCartoonHand(hand, u * 0.56f)
    drawCartoonHead(Offset(shoulder.x + w * 0.03f, shoulder.y - h * 0.12f), u * 1.52f, facingRight = true, effort = rep)
}

private fun DrawScope.drawMountainClimber(p: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val drive = sin(p * 2f * PI.toFloat())
    drawCartoonShadow(w * 0.46f, w * 0.62f)

    val hand = Offset(w * 0.72f, fy - u * 0.5f)
    val shoulder = Offset(w * 0.70f, fy - h * 0.39f)
    val hip = Offset(w * 0.42f, fy - h * 0.34f)
    val foot1 = Offset(w * (0.16f + (0.5f + 0.5f * drive) * 0.34f), fy - u * 0.5f - (0.5f + 0.5f * drive) * h * 0.05f)
    val knee1 = Offset((hip.x + foot1.x) * 0.55f, hip.y + (0.5f + 0.5f * drive) * h * 0.09f)
    val foot2 = Offset(w * (0.16f + (0.5f - 0.5f * drive) * 0.34f), fy - u * 0.5f)
    val knee2 = Offset((hip.x + foot2.x) * 0.55f, hip.y + (0.5f - 0.5f * drive) * h * 0.09f)

    drawCartoonCapsule(hip, knee2, u * 1.15f, CartoonShortsBack)
    drawCartoonCapsule(knee2, foot2, u * 0.96f, CartoonSkinShade)
    drawCartoonTorso(hip, shoulder, u * 2.10f, glow = true)
    drawCartoonCapsule(hip, knee1, u * 1.25f, CartoonShorts, glow = drive > 0.1f)
    drawCartoonCapsule(knee1, foot1, u * 1.02f, CartoonSkin)
    drawCartoonSneaker(foot1, facingRight = true, scale = 0.8f)
    drawCartoonCapsule(shoulder, hand, u * 0.94f, CartoonSkin)
    drawCartoonHand(hand, u * 0.52f)
    drawCartoonHead(Offset(shoulder.x + w * 0.10f, shoulder.y - h * 0.06f), u * 1.48f, facingRight = true, effort = 0.8f)
}

private fun DrawScope.drawBenchPress(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val benchY = fy - h * 0.24f
    drawCartoonBench(w * 0.20f, w * 0.74f, benchY)

    val shoulder = Offset(w * 0.60f, benchY - u * 1.1f)
    val hip = Offset(w * 0.36f, benchY - u * 0.9f)
    val knee = Offset(w * 0.20f, benchY - u * 0.4f)
    val foot = Offset(w * 0.16f, fy - u * 0.5f)
    val barY = shoulder.y - h * (0.36f - rep * 0.25f)
    val bar = Offset(w * 0.58f, barY)
    val elbow = Offset(w * (0.60f - rep * 0.06f), (shoulder.y + bar.y) * 0.52f)

    drawCartoonCapsule(knee, foot, u * 1.0f, CartoonSkin)
    drawCartoonSneaker(foot, facingRight = false, scale = 0.85f)
    drawCartoonCapsule(hip, knee, u * 1.22f, CartoonShorts)
    drawCartoonTorso(hip, shoulder, u * 2.15f, glow = rep > 0.3f)
    drawCartoonCapsule(shoulder, elbow, u * 0.96f, CartoonSkin, glow = rep > 0.3f)
    drawCartoonCapsule(elbow, bar, u * 0.88f, CartoonSkin)
    drawCartoonHand(bar, u * 0.52f)
    drawCartoonBarbell(bar, plateRadius = u * 1.9f)
    drawCartoonHead(Offset(shoulder.x + w * 0.11f, benchY - u * 1.3f), u * 1.48f, facingRight = true, effort = rep)
}

private fun DrawScope.drawDeadlift(rep: Float, isRdl: Boolean) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.50f, w * 0.40f)

    val ankle = Offset(w * 0.50f, fy - u * 0.5f)
    val kneeBend = if (isRdl) 0.04f else 0.11f * (1f - rep)
    val knee = Offset(w * (0.50f + kneeBend), fy - h * 0.24f)
    val hip = Offset(w * (0.34f + rep * 0.15f), fy - h * (0.38f + rep * 0.09f))
    val shoulder = Offset(w * (0.58f - rep * 0.09f), fy - h * (0.48f + rep * 0.22f))
    val bar = Offset(w * 0.56f, fy - u * 2.0f - rep * h * 0.27f)

    drawCartoonCapsule(ankle, knee, u * 1.06f, CartoonSkin)
    drawCartoonSneaker(ankle, facingRight = true, scale = 0.88f)
    drawCartoonCapsule(knee, hip, u * 1.30f, CartoonShorts, glow = isRdl && rep < 0.6f)
    drawCartoonTorso(hip, shoulder, u * 2.2f, glow = rep > 0.25f)
    drawCartoonCapsule(shoulder, bar, u * 0.90f, CartoonSkin)
    drawCartoonBarbell(bar, plateRadius = u * 1.95f)
    drawCartoonHead(Offset(shoulder.x + (1f - rep) * w * 0.06f, shoulder.y - h * 0.11f), u * 1.52f, facingRight = true, effort = rep)
}

private fun DrawScope.drawOverheadPress(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.50f, w * 0.28f)

    val foot = Offset(w * 0.50f, fy - u * 0.5f)
    val hip = Offset(w * 0.50f, fy - h * 0.42f)
    val shoulder = Offset(w * 0.50f, fy - h * 0.63f)
    val bar = Offset(w * 0.52f, fy - h * (0.65f + rep * 0.20f))
    val elbow = Offset(w * 0.57f, (shoulder.y + bar.y) * 0.52f)

    drawCartoonCapsule(foot, hip, u * 1.22f, CartoonShorts)
    drawCartoonSneaker(foot, facingRight = true, scale = 0.88f)
    drawCartoonTorso(hip, shoulder, u * 2.2f)
    drawCartoonCapsule(shoulder, elbow, u * 0.96f, CartoonSkin, glow = rep > 0.25f)
    drawCartoonCapsule(elbow, bar, u * 0.90f, CartoonSkin, glow = rep > 0.25f)
    drawCartoonHead(Offset(shoulder.x - w * 0.01f, shoulder.y - h * 0.11f), u * 1.54f, facingRight = true, effort = rep)
    drawCartoonBarbell(bar, plateRadius = u * 1.6f)
}

private fun DrawScope.drawInclinePress(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val seat = Offset(w * 0.36f, fy - h * 0.22f)
    val top = Offset(w * 0.62f, fy - h * 0.56f)
    drawCartoonCapsule(Offset(w * 0.36f, seat.y), Offset(w * 0.36f, fy), u * 0.78f, CartoonProp, highlight = null)
    drawCartoonCapsule(seat, top, u * 1.55f, Color(0xFF343744), highlight = null)

    val hip = Offset(seat.x - w * 0.02f, seat.y - u * 0.8f)
    val shoulder = Offset(top.x - w * 0.06f, top.y - u * 0.5f)
    val foot = Offset(w * 0.16f, fy - u * 0.5f)
    val knee = Offset(w * 0.22f, fy - h * 0.20f)
    val db = Offset(shoulder.x + w * 0.02f, shoulder.y - h * (0.14f + rep * 0.21f))

    drawCartoonCapsule(knee, foot, u * 1.0f, CartoonSkin)
    drawCartoonSneaker(foot, facingRight = false, scale = 0.84f)
    drawCartoonCapsule(hip, knee, u * 1.22f, CartoonShorts)
    drawCartoonTorso(hip, shoulder, u * 2.15f, glow = rep > 0.3f)
    drawCartoonCapsule(shoulder, db, u * 0.94f, CartoonSkin, glow = rep > 0.3f)
    drawCartoonDumbbell(db, scale = 0.95f)
    drawCartoonHead(Offset(top.x + w * 0.02f, top.y - h * 0.10f), u * 1.48f, facingRight = true, effort = rep)
}

private fun DrawScope.drawBentRow(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.48f, w * 0.38f)

    val foot = Offset(w * 0.42f, fy - u * 0.5f)
    val knee = Offset(w * 0.46f, fy - h * 0.24f)
    val hip = Offset(w * 0.36f, fy - h * 0.45f)
    val shoulder = Offset(w * 0.62f, fy - h * 0.59f)
    val bar = Offset(w * (0.62f - rep * 0.10f), fy - h * (0.28f + rep * 0.20f))
    val elbow = Offset(w * (0.58f - rep * 0.11f), (shoulder.y + bar.y) * 0.50f - rep * h * 0.09f)

    drawCartoonCapsule(foot, knee, u * 1.05f, CartoonSkin)
    drawCartoonSneaker(foot, facingRight = true, scale = 0.86f)
    drawCartoonCapsule(knee, hip, u * 1.26f, CartoonShorts)
    drawCartoonTorso(hip, shoulder, u * 2.2f, glow = rep > 0.3f)
    drawCartoonCapsule(shoulder, elbow, u * 0.96f, CartoonSkin, glow = rep > 0.3f)
    drawCartoonCapsule(elbow, bar, u * 0.88f, CartoonSkin)
    drawCartoonBarbell(bar, plateRadius = u * 1.8f)
    drawCartoonHead(Offset(shoulder.x + w * 0.08f, shoulder.y - h * 0.07f), u * 1.50f, facingRight = true, effort = rep)
}

private fun DrawScope.drawFacePull(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val pulley = Offset(w * 0.85f, fy - h * 0.66f)
    drawCartoonCableMachine(pulley.x, pulley.y)
    drawCartoonShadow(w * 0.38f, w * 0.28f)

    val foot = Offset(w * 0.38f, fy - u * 0.5f)
    val hip = Offset(w * 0.36f, fy - h * 0.42f)
    val shoulder = Offset(w * 0.38f, fy - h * 0.63f)
    val hd = Offset(shoulder.x, shoulder.y - h * 0.12f)
    val hand = Offset(w * (0.64f - rep * 0.20f), hd.y + h * 0.03f)
    val elbow = Offset(w * (0.50f - rep * 0.16f), shoulder.y - rep * h * 0.05f)

    drawLine(ForgeRed, pulley, hand, strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawCartoonCapsule(foot, hip, u * 1.20f, CartoonShorts)
    drawCartoonSneaker(foot, facingRight = true, scale = 0.85f)
    drawCartoonTorso(hip, shoulder, u * 2.15f)
    drawCartoonCapsule(shoulder, elbow, u * 0.96f, CartoonSkin, glow = rep > 0.25f)
    drawCartoonCapsule(elbow, hand, u * 0.88f, CartoonSkin, glow = rep > 0.25f)
    drawCartoonHand(hand, u * 0.55f)
    drawCartoonHead(hd, u * 1.54f, facingRight = true, effort = rep)
}

private fun DrawScope.drawBicepCurl(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    drawCartoonShadow(w * 0.48f, w * 0.28f)

    val foot = Offset(w * 0.48f, fy - u * 0.5f)
    val hip = Offset(w * 0.48f, fy - h * 0.42f)
    val shoulder = Offset(w * 0.48f, fy - h * 0.63f)
    val elbow = Offset(w * 0.50f, fy - h * 0.46f)
    val angle = (PI * 0.55 - rep * PI * 0.85).toFloat()
    val armLen = h * 0.20f
    val hand = Offset(elbow.x + cos(angle) * armLen * 0.85f, elbow.y + sin(angle) * armLen)

    drawCartoonCapsule(foot, hip, u * 1.22f, CartoonShorts)
    drawCartoonSneaker(foot, facingRight = true, scale = 0.88f)
    drawCartoonTorso(hip, shoulder, u * 2.2f)
    drawCartoonCapsule(shoulder, elbow, u * 1.05f, CartoonSkin, glow = rep > 0.25f)
    drawCartoonCapsule(elbow, hand, u * 0.94f, CartoonSkin, glow = rep > 0.25f)
    drawCartoonDumbbell(hand, scale = 0.9f)
    drawCartoonHead(Offset(shoulder.x, shoulder.y - h * 0.12f), u * 1.56f, facingRight = true, effort = rep)
}

private fun DrawScope.drawTricepPushdown(rep: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val pulley = Offset(w * 0.78f, h * 0.16f)
    drawCartoonCableMachine(pulley.x, pulley.y)
    drawCartoonShadow(w * 0.42f, w * 0.28f)

    val foot = Offset(w * 0.42f, fy - u * 0.5f)
    val hip = Offset(w * 0.42f, fy - h * 0.42f)
    val shoulder = Offset(w * 0.44f, fy - h * 0.63f)
    val elbow = Offset(w * 0.48f, fy - h * 0.46f)
    val angle = (-PI * 0.32 + rep * PI * 0.75).toFloat()
    val armLen = h * 0.20f
    val hand = Offset(elbow.x + cos(angle) * armLen, elbow.y + sin(angle) * armLen)

    drawLine(ForgeRed, pulley, hand, strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawCartoonCapsule(foot, hip, u * 1.22f, CartoonShorts)
    drawCartoonSneaker(foot, facingRight = true, scale = 0.88f)
    drawCartoonTorso(hip, shoulder, u * 2.2f)
    drawCartoonCapsule(shoulder, elbow, u * 1.02f, CartoonSkin)
    drawCartoonCapsule(elbow, hand, u * 0.95f, CartoonSkin, glow = rep > 0.25f)
    drawCartoonHand(hand, u * 0.56f)
    drawCartoonHead(Offset(shoulder.x, shoulder.y - h * 0.12f), u * 1.54f, facingRight = true, effort = rep)
}

private fun DrawScope.drawGenericPulse(p: Float) {
    val w = size.width
    val h = size.height
    val fy = cFloorY()
    val u = cUnit()
    val cx = w * 0.50f
    val pulse = 0.5f + 0.5f * sin(p * 2f * PI.toFloat())
    drawCartoonShadow(cx, w * 0.30f)
    drawCircle(
        ForgeRed.copy(alpha = 0.22f + pulse * 0.28f),
        radius = size.minDimension * (0.26f + pulse * 0.10f),
        center = Offset(cx, h * 0.48f),
        style = Stroke(width = 4f)
    )
    val hip = Offset(cx, fy - h * 0.40f)
    val shoulder = Offset(cx, fy - h * 0.62f)
    drawCartoonCapsule(Offset(cx - w * 0.06f, fy - u * 0.5f), hip, u * 1.18f, CartoonShorts)
    drawCartoonCapsule(Offset(cx + w * 0.06f, fy - u * 0.5f), hip, u * 1.18f, CartoonShorts)
    drawCartoonSneaker(Offset(cx - w * 0.06f, fy - u * 0.5f), facingRight = false, scale = 0.82f)
    drawCartoonSneaker(Offset(cx + w * 0.06f, fy - u * 0.5f), facingRight = true, scale = 0.82f)
    drawCartoonTorso(hip, shoulder, u * 2.25f, frontView = true, glow = pulse > 0.4f)
    drawCartoonCapsule(shoulder, Offset(cx - w * 0.16f, shoulder.y + h * 0.14f), u * 0.92f, CartoonSkin)
    drawCartoonCapsule(shoulder, Offset(cx + w * 0.16f, shoulder.y + h * 0.14f), u * 0.92f, CartoonSkin)
    drawCartoonHead(Offset(cx, shoulder.y - h * 0.12f), u * 1.56f, frontView = true)
}
