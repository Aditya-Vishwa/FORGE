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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
    GENERIC
}

private fun resolveAnimType(name: String): ExerciseAnimType {
    val n = name.lowercase()
    return when {
        "world" in n && "greatest" in n -> ExerciseAnimType.WORLDS_GREATEST_STRETCH
        "jumping jack" in n -> ExerciseAnimType.JUMPING_JACK
        "sit-up" in n || "sit up" in n -> ExerciseAnimType.SIT_UP
        "leg raise" in n -> ExerciseAnimType.LEG_RAISE
        "high knee" in n -> ExerciseAnimType.HIGH_KNEES
        "glute bridge" in n -> ExerciseAnimType.GLUTE_BRIDGE
        "wall sit" in n -> ExerciseAnimType.WALL_SIT
        "russian twist" in n -> ExerciseAnimType.RUSSIAN_TWIST
        "bicycle" in n -> ExerciseAnimType.BICYCLE_CRUNCH
        "superman" in n -> ExerciseAnimType.SUPERMAN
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
    ExerciseAnimType.GENERIC -> listOf(
        "Use a controlled lowering phase (2–3 seconds).",
        "Keep core braced and spine neutral throughout the rep.",
        "Prioritize full range of motion before adding extra load."
    )
}

private fun phaseLabel(type: ExerciseAnimType, p: Float): String = when (type) {
    ExerciseAnimType.PLANK, ExerciseAnimType.WALL_SIT -> if (p < 0.5f) "BRACE & BREATHE" else "HOLD TENSION"
    ExerciseAnimType.HAMSTRING_STRETCH, ExerciseAnimType.HIP_FLEXOR_STRETCH,
    ExerciseAnimType.QUAD_STRETCH, ExerciseAnimType.CHILDS_POSE,
    ExerciseAnimType.COBRA_STRETCH, ExerciseAnimType.SHOULDER_STRETCH ->
        if (p < 0.5f) "INHALE & RELAX" else "DEEPEN HOLD"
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
            ExerciseAnimType.PLANK, ExerciseAnimType.WALL_SIT, ExerciseAnimType.CHILDS_POSE -> 2400
            ExerciseAnimType.HAMSTRING_STRETCH, ExerciseAnimType.HIP_FLEXOR_STRETCH,
            ExerciseAnimType.QUAD_STRETCH, ExerciseAnimType.COBRA_STRETCH,
            ExerciseAnimType.SHOULDER_STRETCH, ExerciseAnimType.CAT_COW,
            ExerciseAnimType.THORACIC_ROTATION, ExerciseAnimType.WORLDS_GREATEST_STRETCH -> 2600
            else -> 1900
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
    // Smooth cosine ease 0 -> 1 -> 0 for rep-based exercises
    val rep = ((1f - cos(p * 2f * PI.toFloat())) * 0.5f).coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(Color(0xFF0A0A0A))
    ) {
        drawTacticalBackdrop()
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
                        .height(210.dp)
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
                    // Subtle border frame
                    Surface(
                        color = Color.Transparent,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, ForgeDarkRed),
                        modifier = Modifier.fillMaxSize()
                    ) {}
                }

                // Playback controls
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

                // Form cues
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
    width: Dp = 88.dp,
    height: Dp = 68.dp,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = width, height = height)
            .clickable(onClick = onClick)
            .testTag("exercise_thumb_${exerciseName.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF0A0A0A),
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
// BIOMECHANICAL DRAW HELPERS (Pure black + crisp white + Forge red highlight)
// ============================================================================

private fun DrawScope.drawTacticalBackdrop() {
    val grid = Color(0xFF171717)
    for (i in 1..4) {
        val y = size.height * i / 5f
        drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    }
    for (i in 1..5) {
        val x = size.width * i / 6f
        drawLine(grid, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
    }
}

private fun DrawScope.floorY(): Float = size.height * 0.84f

private fun DrawScope.strokeW(): Float = (size.minDimension * 0.055f).coerceIn(4f, 12f)

private fun DrawScope.drawFloor() {
    val y = floorY()
    drawLine(Color(0xFF3A3A3A), Offset(size.width * 0.08f, y), Offset(size.width * 0.92f, y), strokeWidth = 3f, cap = StrokeCap.Round)
}

private fun DrawScope.limb(a: Offset, b: Offset, color: Color = ForgeWhite, mult: Float = 1f) {
    drawLine(color, a, b, strokeWidth = strokeW() * mult, cap = StrokeCap.Round)
}

private fun DrawScope.joint(p: Offset, color: Color = ForgeRed, mult: Float = 0.65f) {
    drawCircle(color, radius = strokeW() * mult, center = p)
}

private fun DrawScope.head(p: Offset, r: Float = strokeW() * 1.45f) {
    drawCircle(ForgeBlack, radius = r, center = p)
    drawCircle(ForgeWhite, radius = r, center = p, style = Stroke(width = strokeW() * 0.45f))
}

private fun DrawScope.drawBarbell(center: Offset, plateRadius: Float = strokeW() * 2.1f) {
    val halfW = size.width * 0.08f
    drawLine(ForgeGrey, Offset(center.x - halfW, center.y), Offset(center.x + halfW, center.y), strokeWidth = strokeW() * 0.6f, cap = StrokeCap.Round)
    drawCircle(ForgeRed, radius = plateRadius, center = center)
    drawCircle(ForgeWhite, radius = plateRadius * 0.35f, center = center)
}

private fun DrawScope.drawPushUp(rep: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val foot = Offset(w * 0.16f, fy - strokeW() * 0.4f)
    val hand = Offset(w * 0.72f, fy - strokeW() * 0.4f)
    val shoulderY = fy - h * (0.42f - rep * 0.24f)
    val shoulder = Offset(w * 0.70f, shoulderY)
    val hipY = foot.y + (shoulder.y - foot.y) * 0.50f
    val hip = Offset(w * 0.43f, hipY)
    val elbow = Offset(w * 0.61f - rep * w * 0.04f, (shoulder.y + hand.y) * 0.5f - rep * h * 0.04f)
    val hd = Offset(shoulder.x + w * 0.10f, shoulder.y - h * 0.05f)

    // Legs & core
    limb(foot, hip)
    limb(hip, shoulder, ForgeRed, 1.15f)
    // Arm flexing (highlighted)
    limb(shoulder, elbow, ForgeRed)
    limb(elbow, hand, ForgeWhite)
    joint(shoulder, ForgeRed)
    joint(elbow, ForgeWhite, 0.45f)
    head(hd)
}

private fun DrawScope.drawSquat(rep: Float, withBar: Boolean) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val ankle = Offset(w * 0.48f, fy - strokeW() * 0.3f)
    val knee = Offset(w * (0.50f + rep * 0.11f), fy - h * (0.24f - rep * 0.02f))
    val hip = Offset(w * (0.46f - rep * 0.14f), fy - h * (0.46f - rep * 0.22f))
    val shoulder = Offset(w * (0.48f + rep * 0.04f), fy - h * (0.70f - rep * 0.20f))
    val hd = Offset(shoulder.x + w * 0.02f, shoulder.y - h * 0.10f)

    // Thighs highlighted red
    limb(ankle, knee, ForgeWhite)
    limb(knee, hip, ForgeRed, 1.15f)
    limb(hip, shoulder, ForgeWhite, 1.1f)
    joint(hip, ForgeRed)
    joint(knee, ForgeRed, 0.5f)
    if (withBar) {
        val barPos = Offset(shoulder.x - w * 0.03f, shoulder.y - h * 0.01f)
        limb(shoulder, Offset(barPos.x + w * 0.06f, barPos.y + h * 0.09f), ForgeWhite, 0.8f)
        drawBarbell(barPos, plateRadius = strokeW() * 1.9f)
    } else {
        limb(shoulder, Offset(shoulder.x + w * (0.12f + rep * 0.10f), shoulder.y + h * (0.10f - rep * 0.08f)), ForgeWhite, 0.8f)
    }
    head(hd)
}

private fun DrawScope.drawPullUp(rep: Float) {
    val w = size.width
    val h = size.height
    val barY = h * 0.16f
    // Overhead bar
    drawLine(Color(0xFF555555), Offset(w * 0.16f, barY), Offset(w * 0.84f, barY), strokeWidth = strokeW() * 0.7f, cap = StrokeCap.Round)
    val lift = rep * h * 0.22f
    val shoulderY = h * 0.42f - lift
    val shoulderL = Offset(w * 0.42f, shoulderY)
    val shoulderR = Offset(w * 0.58f, shoulderY)
    val gripL = Offset(w * 0.34f, barY)
    val gripR = Offset(w * 0.66f, barY)
    val elbowL = Offset(w * (0.36f - rep * 0.08f), (gripL.y + shoulderL.y) * 0.52f + rep * h * 0.07f)
    val elbowR = Offset(w * (0.64f + rep * 0.08f), (gripR.y + shoulderR.y) * 0.52f + rep * h * 0.07f)
    val hip = Offset(w * 0.50f, shoulderY + h * 0.25f)
    val knee = Offset(w * 0.50f, hip.y + h * 0.16f)
    val foot = Offset(w * 0.52f, (knee.y + h * 0.14f).coerceAtMost(h * 0.94f))

    // Back/lats glow + arms
    limb(shoulderL, gripL, if (rep > 0.3f) ForgeRed else ForgeWhite)
    limb(shoulderL, elbowL, ForgeRed)
    limb(elbowL, gripL, ForgeWhite)
    limb(shoulderR, elbowR, ForgeRed)
    limb(elbowR, gripR, ForgeWhite)
    limb(shoulderL, shoulderR, ForgeRed, 1.15f)
    limb(Offset(w * 0.5f, shoulderY), hip, ForgeWhite, 1.15f)
    limb(hip, knee, ForgeWhite)
    limb(knee, foot, ForgeWhite)
    head(Offset(w * 0.5f, shoulderY - h * 0.10f))
}

private fun DrawScope.drawPlank(p: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val pulse = (0.5f + 0.5f * sin(p * 2f * PI.toFloat()))
    val foot = Offset(w * 0.14f, fy - strokeW() * 0.3f)
    val hip = Offset(w * 0.44f, fy - h * (0.28f + pulse * 0.015f))
    val shoulder = Offset(w * 0.72f, fy - h * 0.30f)
    val elbow = Offset(w * 0.72f, fy - strokeW() * 0.4f)
    val hand = Offset(w * 0.82f, fy - strokeW() * 0.4f)

    // Core tension glow line
    drawLine(
        ForgeRed.copy(alpha = 0.22f + pulse * 0.25f),
        hip,
        shoulder,
        strokeWidth = strokeW() * 2.5f,
        cap = StrokeCap.Round
    )
    limb(foot, hip, ForgeWhite)
    limb(hip, shoulder, ForgeRed, 1.2f)
    limb(shoulder, elbow, ForgeWhite)
    limb(elbow, hand, ForgeWhite)
    joint(hip, ForgeRed)
    joint(shoulder, ForgeRed)
    head(Offset(shoulder.x + w * 0.10f, shoulder.y - h * 0.04f))
}

private fun DrawScope.drawLunge(rep: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val drop = rep * h * 0.17f
    val hip = Offset(w * 0.48f, fy - h * 0.46f + drop)
    val shoulder = Offset(w * 0.49f, hip.y - h * 0.24f)
    val fKnee = Offset(w * (0.58f + rep * 0.09f), fy - h * 0.23f + drop * 0.2f)
    val fFoot = Offset(w * 0.70f, fy - strokeW() * 0.3f)
    val bKnee = Offset(w * (0.40f - rep * 0.07f), fy - h * 0.22f + drop * 0.9f)
    val bFoot = Offset(w * 0.22f, fy - strokeW() * 0.3f)

    limb(hip, bKnee, ForgeWhite)
    limb(bKnee, bFoot, ForgeWhite)
    limb(hip, fKnee, ForgeRed, 1.15f)
    limb(fKnee, fFoot, ForgeWhite)
    limb(hip, shoulder, ForgeWhite, 1.1f)
    joint(fKnee, ForgeRed, 0.55f)
    joint(hip, ForgeRed, 0.55f)
    head(Offset(shoulder.x, shoulder.y - h * 0.10f))
}

private fun DrawScope.drawBurpee(p: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    when {
        p < 0.25f -> drawSquat(p / 0.25f, withBar = false)
        p < 0.72f -> {
            val sub = ((p - 0.25f) / 0.47f)
            val pushRep = ((1f - cos(sub * 2f * PI.toFloat())) * 0.5f).coerceIn(0f, 1f)
            drawPushUp(pushRep)
        }
        else -> {
            val sub = (p - 0.72f) / 0.28f
            val jump = sin(sub * PI.toFloat()).coerceIn(0f, 1f) * h * 0.20f
            val foot = Offset(w * 0.50f, fy - strokeW() * 0.4f - jump)
            val knee = Offset(w * 0.52f, foot.y - h * 0.20f)
            val hip = Offset(w * 0.48f, knee.y - h * 0.20f)
            val shoulder = Offset(w * 0.50f, hip.y - h * 0.22f)
            limb(foot, knee, ForgeWhite)
            limb(knee, hip, ForgeRed)
            limb(hip, shoulder, ForgeRed)
            limb(shoulder, Offset(shoulder.x - w * 0.08f, shoulder.y - h * 0.18f), ForgeWhite, 0.85f)
            limb(shoulder, Offset(shoulder.x + w * 0.08f, shoulder.y - h * 0.18f), ForgeWhite, 0.85f)
            head(Offset(shoulder.x, shoulder.y - h * 0.09f))
        }
    }
}

private fun DrawScope.drawDip(rep: Float) {
    val w = size.width
    val h = size.height
    val barY = h * 0.50f
    // Parallel dip bars
    drawLine(Color(0xFF4A4A4A), Offset(w * 0.22f, barY), Offset(w * 0.78f, barY), strokeWidth = strokeW() * 0.65f, cap = StrokeCap.Round)
    drawLine(Color(0xFF333333), Offset(w * 0.28f, barY), Offset(w * 0.28f, h * 0.90f), strokeWidth = strokeW() * 0.5f)
    drawLine(Color(0xFF333333), Offset(w * 0.72f, barY), Offset(w * 0.72f, h * 0.90f), strokeWidth = strokeW() * 0.5f)

    val hand = Offset(w * 0.50f, barY - strokeW() * 0.2f)
    val drop = rep * h * 0.16f
    val shoulder = Offset(w * 0.54f, h * 0.28f + drop)
    val elbow = Offset(w * (0.43f - rep * 0.05f), (hand.y + shoulder.y) * 0.5f - rep * h * 0.04f)
    val hip = Offset(w * 0.48f, shoulder.y + h * 0.26f)
    val knee = Offset(w * 0.44f, hip.y + h * 0.15f)
    val foot = Offset(w * 0.36f, knee.y + h * 0.12f)

    limb(hand, elbow, ForgeWhite)
    limb(elbow, shoulder, ForgeRed, 1.15f)
    limb(shoulder, hip, ForgeRed, 1.15f)
    limb(hip, knee, ForgeWhite)
    limb(knee, foot, ForgeWhite)
    joint(shoulder, ForgeRed)
    head(Offset(shoulder.x + w * 0.03f, shoulder.y - h * 0.09f))
}

private fun DrawScope.drawMountainClimber(p: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val drive = sin(p * 2f * PI.toFloat())
    val hand = Offset(w * 0.72f, fy - strokeW() * 0.4f)
    val shoulder = Offset(w * 0.70f, fy - h * 0.39f)
    val hip = Offset(w * 0.42f, fy - h * 0.34f)
    val foot1 = Offset(w * (0.16f + (0.5f + 0.5f * drive) * 0.34f), fy - strokeW() * 0.4f - (0.5f + 0.5f * drive) * h * 0.06f)
    val knee1 = Offset((hip.x + foot1.x) * 0.55f, hip.y + (0.5f + 0.5f * drive) * h * 0.10f)
    val foot2 = Offset(w * (0.16f + (0.5f - 0.5f * drive) * 0.34f), fy - strokeW() * 0.4f)
    val knee2 = Offset((hip.x + foot2.x) * 0.55f, hip.y + (0.5f - 0.5f * drive) * h * 0.10f)

    limb(hip, knee2, ForgeGrey)
    limb(knee2, foot2, ForgeGrey)
    limb(hip, knee1, ForgeRed, 1.15f)
    limb(knee1, foot1, ForgeWhite)
    limb(hip, shoulder, ForgeRed, 1.15f)
    limb(shoulder, hand, ForgeWhite)
    head(Offset(shoulder.x + w * 0.10f, shoulder.y - h * 0.05f))
}

private fun DrawScope.drawBenchPress(rep: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val benchY = fy - h * 0.24f
    // Bench
    drawLine(Color(0xFF4A4A4A), Offset(w * 0.20f, benchY), Offset(w * 0.74f, benchY), strokeWidth = strokeW() * 1.1f, cap = StrokeCap.Round)
    drawLine(Color(0xFF333333), Offset(w * 0.28f, benchY), Offset(w * 0.28f, fy), strokeWidth = strokeW() * 0.6f)
    drawLine(Color(0xFF333333), Offset(w * 0.66f, benchY), Offset(w * 0.66f, fy), strokeWidth = strokeW() * 0.6f)

    val shoulder = Offset(w * 0.60f, benchY - strokeW() * 0.7f)
    val hip = Offset(w * 0.36f, benchY - strokeW() * 0.6f)
    val knee = Offset(w * 0.20f, benchY - strokeW() * 0.3f)
    val foot = Offset(w * 0.16f, fy - strokeW() * 0.3f)
    val barY = shoulder.y - h * (0.36f - rep * 0.26f)
    val bar = Offset(w * 0.58f, barY)
    val elbow = Offset(w * (0.60f - rep * 0.06f), (shoulder.y + bar.y) * 0.52f)

    limb(foot, knee, ForgeWhite)
    limb(knee, hip, ForgeWhite)
    limb(hip, shoulder, ForgeRed, 1.15f)
    limb(shoulder, elbow, ForgeRed)
    limb(elbow, bar, ForgeWhite)
    drawBarbell(bar, plateRadius = strokeW() * 1.9f)
    head(Offset(shoulder.x + w * 0.11f, benchY - strokeW() * 1.0f))
}

private fun DrawScope.drawDeadlift(rep: Float, isRdl: Boolean) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    // rep=0 bottom, rep=1 top
    val pull = rep
    val ankle = Offset(w * 0.50f, fy - strokeW() * 0.3f)
    val kneeBend = if (isRdl) 0.04f else 0.11f * (1f - pull)
    val knee = Offset(w * (0.50f + kneeBend), fy - h * 0.24f)
    val hip = Offset(w * (0.34f + pull * 0.15f), fy - h * (0.38f + pull * 0.09f))
    val shoulder = Offset(w * (0.58f - pull * 0.09f), fy - h * (0.48f + pull * 0.23f))
    val bar = Offset(w * 0.56f, fy - strokeW() * 2.1f - pull * h * 0.28f)

    limb(ankle, knee, ForgeWhite)
    limb(knee, hip, if (isRdl) ForgeRed else ForgeWhite, 1.1f)
    limb(hip, shoulder, ForgeRed, 1.2f)
    limb(shoulder, bar, ForgeWhite, 0.85f)
    joint(hip, ForgeRed)
    drawBarbell(bar, plateRadius = strokeW() * 2.0f)
    head(Offset(shoulder.x + (1f - pull) * w * 0.06f, shoulder.y - h * 0.09f))
}

private fun DrawScope.drawOverheadPress(rep: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val foot = Offset(w * 0.50f, fy - strokeW() * 0.3f)
    val hip = Offset(w * 0.50f, fy - h * 0.42f)
    val shoulder = Offset(w * 0.50f, fy - h * 0.64f)
    val bar = Offset(w * 0.52f, fy - h * (0.66f + rep * 0.20f))
    val elbow = Offset(w * 0.56f, (shoulder.y + bar.y) * 0.52f)

    limb(foot, hip, ForgeWhite)
    limb(hip, shoulder, ForgeWhite, 1.15f)
    limb(shoulder, elbow, ForgeRed)
    limb(elbow, bar, ForgeRed)
    joint(shoulder, ForgeRed)
    head(Offset(shoulder.x - w * 0.01f, shoulder.y - h * 0.09f))
    drawBarbell(bar, plateRadius = strokeW() * 1.6f)
}

private fun DrawScope.drawInclinePress(rep: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val seat = Offset(w * 0.36f, fy - h * 0.22f)
    val top = Offset(w * 0.62f, fy - h * 0.56f)
    drawLine(Color(0xFF4A4A4A), seat, top, strokeWidth = strokeW() * 1.0f, cap = StrokeCap.Round)
    drawLine(Color(0xFF333333), Offset(w * 0.36f, seat.y), Offset(w * 0.36f, fy), strokeWidth = strokeW() * 0.5f)
    val hip = Offset(seat.x - w * 0.02f, seat.y - strokeW() * 0.5f)
    val shoulder = Offset(top.x - w * 0.06f, top.y - strokeW() * 0.3f)
    val foot = Offset(w * 0.16f, fy - strokeW() * 0.3f)
    val db = Offset(shoulder.x + w * 0.02f, shoulder.y - h * (0.14f + rep * 0.22f))
    limb(foot, Offset(w * 0.22f, fy - h * 0.20f), ForgeWhite)
    limb(Offset(w * 0.22f, fy - h * 0.20f), hip, ForgeWhite)
    limb(hip, shoulder, ForgeRed, 1.15f)
    limb(shoulder, db, ForgeWhite)
    drawRoundRect(ForgeRed, topLeft = Offset(db.x - strokeW() * 1.4f, db.y - strokeW() * 1.0f), size = Size(strokeW() * 2.8f, strokeW() * 2.0f), cornerRadius = CornerRadius(4f, 4f))
    head(Offset(top.x + w * 0.03f, top.y - h * 0.07f))
}

private fun DrawScope.drawBentRow(rep: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val foot = Offset(w * 0.42f, fy - strokeW() * 0.3f)
    val knee = Offset(w * 0.46f, fy - h * 0.24f)
    val hip = Offset(w * 0.36f, fy - h * 0.45f)
    val shoulder = Offset(w * 0.62f, fy - h * 0.60f)
    val bar = Offset(w * (0.62f - rep * 0.10f), fy - h * (0.28f + rep * 0.20f))
    val elbow = Offset(w * (0.58f - rep * 0.11f), (shoulder.y + bar.y) * 0.50f - rep * h * 0.10f)

    limb(foot, knee, ForgeWhite)
    limb(knee, hip, ForgeWhite)
    limb(hip, shoulder, ForgeRed, 1.15f)
    limb(shoulder, elbow, ForgeRed)
    limb(elbow, bar, ForgeWhite)
    drawBarbell(bar, plateRadius = strokeW() * 1.8f)
    head(Offset(shoulder.x + w * 0.08f, shoulder.y - h * 0.05f))
}

private fun DrawScope.drawFacePull(rep: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val pulley = Offset(w * 0.86f, fy - h * 0.68f)
    drawLine(Color(0xFF4A4A4A), Offset(pulley.x, fy), Offset(pulley.x, h * 0.12f), strokeWidth = strokeW() * 0.6f)
    val hip = Offset(w * 0.36f, fy - h * 0.42f)
    val foot = Offset(w * 0.38f, fy - strokeW() * 0.3f)
    val shoulder = Offset(w * 0.38f, fy - h * 0.64f)
    val hd = Offset(shoulder.x, shoulder.y - h * 0.10f)
    val hand = Offset(w * (0.64f - rep * 0.20f), hd.y + h * 0.03f)
    val elbow = Offset(w * (0.50f - rep * 0.16f), shoulder.y - rep * h * 0.05f)
    // Cable line
    drawLine(ForgeRed, pulley, hand, strokeWidth = 3f)
    limb(foot, hip, ForgeWhite)
    limb(hip, shoulder, ForgeWhite, 1.1f)
    limb(shoulder, elbow, ForgeRed)
    limb(elbow, hand, ForgeRed)
    joint(shoulder, ForgeRed)
    head(hd)
}

private fun DrawScope.drawBicepCurl(rep: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val foot = Offset(w * 0.48f, fy - strokeW() * 0.3f)
    val hip = Offset(w * 0.48f, fy - h * 0.42f)
    val shoulder = Offset(w * 0.48f, fy - h * 0.65f)
    val elbow = Offset(w * 0.50f, fy - h * 0.47f)
    val angle = (PI * 0.55 - rep * PI * 0.85).toFloat()
    val armLen = h * 0.20f
    val hand = Offset(elbow.x + cos(angle) * armLen * 0.8f, elbow.y + sin(angle) * armLen)

    limb(foot, hip, ForgeWhite)
    limb(hip, shoulder, ForgeWhite, 1.15f)
    limb(shoulder, elbow, ForgeRed, 1.15f)
    limb(elbow, hand, ForgeRed)
    joint(elbow, ForgeWhite, 0.45f)
    drawCircle(ForgeRedBright, radius = strokeW() * 1.1f, center = hand)
    head(Offset(shoulder.x, shoulder.y - h * 0.10f))
}

private fun DrawScope.drawTricepPushdown(rep: Float) {
    drawFloor()
    val w = size.width
    val h = size.height
    val fy = floorY()
    val pulley = Offset(w * 0.78f, h * 0.14f)
    drawLine(Color(0xFF4A4A4A), Offset(pulley.x, fy), Offset(pulley.x, h * 0.10f), strokeWidth = strokeW() * 0.6f)
    val foot = Offset(w * 0.42f, fy - strokeW() * 0.3f)
    val hip = Offset(w * 0.42f, fy - h * 0.42f)
    val shoulder = Offset(w * 0.44f, fy - h * 0.64f)
    val elbow = Offset(w * 0.48f, fy - h * 0.46f)
    val angle = (-PI * 0.32 + rep * PI * 0.75).toFloat()
    val armLen = h * 0.20f
    val hand = Offset(elbow.x + cos(angle) * armLen, elbow.y + sin(angle) * armLen)
    drawLine(ForgeRed, pulley, hand, strokeWidth = 3f)
    limb(foot, hip, ForgeWhite)
    limb(hip, shoulder, ForgeWhite, 1.15f)
    limb(shoulder, elbow, ForgeWhite)
    limb(elbow, hand, ForgeRed, 1.15f)
    joint(elbow, ForgeRed, 0.5f)
    head(Offset(shoulder.x, shoulder.y - h * 0.10f))
}

private fun DrawScope.drawGenericPulse(p: Float) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val pulse = (0.5f + 0.5f * sin(p * 2f * PI.toFloat()))
    drawCircle(
        ForgeRed.copy(alpha = 0.22f + pulse * 0.3f),
        radius = size.minDimension * (0.24f + pulse * 0.12f),
        center = Offset(cx, cy),
        style = Stroke(width = 4f)
    )
    drawCircle(ForgeWhite, radius = size.minDimension * 0.08f, center = Offset(cx, cy - size.height * 0.16f))
    limb(Offset(cx, cy - size.height * 0.08f), Offset(cx, cy + size.height * 0.14f), ForgeRed, 1.1f)
    limb(Offset(cx - size.width * 0.12f, cy - size.height * 0.02f), Offset(cx + size.width * 0.12f, cy - size.height * 0.02f), ForgeWhite, 0.9f)
    limb(Offset(cx, cy + size.height * 0.14f), Offset(cx - size.width * 0.09f, cy + size.height * 0.30f), ForgeWhite)
    limb(Offset(cx, cy + size.height * 0.14f), Offset(cx + size.width * 0.09f, cy + size.height * 0.30f), ForgeWhite)
}
