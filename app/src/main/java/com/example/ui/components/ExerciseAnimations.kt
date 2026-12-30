package com.example.ui.components

import android.graphics.drawable.Animatable
import android.graphics.drawable.Drawable
import android.graphics.drawable.DrawableWrapper
import android.os.Build
import androidx.annotation.AnyRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.drawable.ScaleDrawable
import coil.request.ImageRequest
import com.example.R
import com.example.domain.ExerciseTemplate
import com.example.ui.theme.ForgeBlack
import com.example.ui.theme.ForgeBorderStrong
import com.example.ui.theme.ForgeCharcoal
import com.example.ui.theme.ForgeDarkRed
import com.example.ui.theme.ForgeRed
import com.example.ui.theme.ForgeRedBright
import com.example.ui.theme.ForgeWhite

private val AssetBackdropWhite = Color.White

private enum class ExerciseAnimType {
    PUSH_UP, SQUAT, BARBELL_SQUAT, DEEP_SQUAT_HOLD, PULL_UP, PLANK, SIDE_PLANK, LUNGE, BURPEE, DIP, MOUNTAIN_CLIMBER,
    BENCH_PRESS, DEADLIFT, OVERHEAD_PRESS, RDL, INCLINE_PRESS, BENT_ROW, FACE_PULL,
    BICEP_CURL, TRICEP_PUSHDOWN,
    JUMPING_JACK, SIT_UP, CRUNCH, REVERSE_CRUNCH, TOE_TOUCH, DEAD_BUG, FLUTTER_KICK,
    LEG_RAISE, HANGING_LEG_RAISE, HOLLOW_HOLD, HIGH_KNEES, GLUTE_BRIDGE, WALL_SIT, RUSSIAN_TWIST,
    SUPERMAN, BICYCLE_CRUNCH, BIRD_DOG,
    HAMSTRING_STRETCH, HIP_FLEXOR_STRETCH, QUAD_STRETCH, CHILDS_POSE, COBRA_STRETCH,
    SHOULDER_STRETCH, CHEST_OPENER, CAT_COW, THORACIC_ROTATION, ARM_CIRCLES, HIP_90_90, ANKLE_ROCK,
    WORLDS_GREATEST_STRETCH,
    CHEEK_LIFT, CHEEK_PUFF, BROW_LIFT, EYE_SQUEEZE, FISH_FACE,
    CHIN_LIFT, MEWING, VOWEL_STRETCH, JAW_JUT, TONGUE_PRESS,
    CHIN_TUCK, SIDE_NECK_TILT, NECK_ROTATION, NECK_FLEXION, ISOMETRIC_NECK,
    GENERIC
}

private data class ExerciseVisualAsset(
    @AnyRes val resId: Int,
    val isGif: Boolean
)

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
        "bird dog" in n || "bird-dog" in n -> ExerciseAnimType.BIRD_DOG
        "jumping jack" in n -> ExerciseAnimType.JUMPING_JACK
        "reverse crunch" in n -> ExerciseAnimType.REVERSE_CRUNCH
        "bicycle" in n -> ExerciseAnimType.BICYCLE_CRUNCH
        "toe touch" in n -> ExerciseAnimType.TOE_TOUCH
        "crunch" in n -> ExerciseAnimType.CRUNCH
        "sit-up" in n || "sit up" in n -> ExerciseAnimType.SIT_UP
        "flutter kick" in n -> ExerciseAnimType.FLUTTER_KICK
        "dead bug" in n -> ExerciseAnimType.DEAD_BUG
        "hollow" in n -> ExerciseAnimType.HOLLOW_HOLD
        "hanging leg raise" in n -> ExerciseAnimType.HANGING_LEG_RAISE
        "leg raise" in n -> ExerciseAnimType.LEG_RAISE
        "high knee" in n -> ExerciseAnimType.HIGH_KNEES
        "glute bridge" in n -> ExerciseAnimType.GLUTE_BRIDGE
        "wall sit" in n -> ExerciseAnimType.WALL_SIT
        "russian twist" in n -> ExerciseAnimType.RUSSIAN_TWIST
        "superman" in n -> ExerciseAnimType.SUPERMAN
        "side plank" in n -> ExerciseAnimType.SIDE_PLANK
        "hamstring" in n -> ExerciseAnimType.HAMSTRING_STRETCH
        "hip flexor" in n -> ExerciseAnimType.HIP_FLEXOR_STRETCH
        "quad" in n && "stretch" in n -> ExerciseAnimType.QUAD_STRETCH
        "child" in n && "pose" in n -> ExerciseAnimType.CHILDS_POSE
        "cobra" in n -> ExerciseAnimType.COBRA_STRETCH
        "chest opener" in n -> ExerciseAnimType.CHEST_OPENER
        "shoulder" in n && "stretch" in n -> ExerciseAnimType.SHOULDER_STRETCH
        "cat-cow" in n || "cat cow" in n -> ExerciseAnimType.CAT_COW
        "thoracic" in n -> ExerciseAnimType.THORACIC_ROTATION
        "arm circle" in n -> ExerciseAnimType.ARM_CIRCLES
        "90/90" in n -> ExerciseAnimType.HIP_90_90
        "ankle" in n -> ExerciseAnimType.ANKLE_ROCK
        "deep squat" in n -> ExerciseAnimType.DEEP_SQUAT_HOLD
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

private fun resolveVisualAsset(type: ExerciseAnimType): ExerciseVisualAsset = when (type) {
    ExerciseAnimType.PUSH_UP -> ExerciseVisualAsset(R.raw.anim_push_up, isGif = true)
    ExerciseAnimType.SQUAT, ExerciseAnimType.BARBELL_SQUAT -> ExerciseVisualAsset(R.raw.anim_squat, isGif = true)
    ExerciseAnimType.DEEP_SQUAT_HOLD -> ExerciseVisualAsset(R.drawable.ex_deep_squat_hold, isGif = false)
    ExerciseAnimType.PULL_UP -> ExerciseVisualAsset(R.raw.anim_pull_up, isGif = true)
    ExerciseAnimType.PLANK -> ExerciseVisualAsset(R.raw.anim_plank, isGif = true)
    ExerciseAnimType.SIDE_PLANK -> ExerciseVisualAsset(R.drawable.ex_side_plank, isGif = false)
    ExerciseAnimType.LUNGE -> ExerciseVisualAsset(R.raw.anim_lunge, isGif = true)
    ExerciseAnimType.BURPEE -> ExerciseVisualAsset(R.raw.anim_burpee, isGif = true)
    ExerciseAnimType.DIP -> ExerciseVisualAsset(R.raw.anim_dip, isGif = true)
    ExerciseAnimType.MOUNTAIN_CLIMBER -> ExerciseVisualAsset(R.raw.anim_mountain_climber, isGif = true)
    ExerciseAnimType.BENCH_PRESS -> ExerciseVisualAsset(R.drawable.ex_bench_press, isGif = false)
    ExerciseAnimType.INCLINE_PRESS -> ExerciseVisualAsset(R.drawable.ex_incline_press, isGif = false)
    ExerciseAnimType.OVERHEAD_PRESS -> ExerciseVisualAsset(R.drawable.ex_overhead_press, isGif = false)
    ExerciseAnimType.DEADLIFT -> ExerciseVisualAsset(R.drawable.ex_deadlift, isGif = false)
    ExerciseAnimType.RDL -> ExerciseVisualAsset(R.drawable.ex_rdl, isGif = false)
    ExerciseAnimType.BENT_ROW -> ExerciseVisualAsset(R.raw.anim_bent_row, isGif = true)
    ExerciseAnimType.FACE_PULL -> ExerciseVisualAsset(R.drawable.ex_face_pull, isGif = false)
    ExerciseAnimType.BICEP_CURL -> ExerciseVisualAsset(R.drawable.ex_bicep_curl, isGif = false)
    ExerciseAnimType.TRICEP_PUSHDOWN -> ExerciseVisualAsset(R.drawable.ex_tricep_pushdown, isGif = false)
    ExerciseAnimType.JUMPING_JACK -> ExerciseVisualAsset(R.raw.anim_jumping_jack, isGif = true)
    ExerciseAnimType.SIT_UP -> ExerciseVisualAsset(R.raw.anim_sit_up, isGif = true)
    ExerciseAnimType.CRUNCH -> ExerciseVisualAsset(R.raw.anim_crunch, isGif = true)
    ExerciseAnimType.REVERSE_CRUNCH -> ExerciseVisualAsset(R.drawable.ex_reverse_crunch, isGif = false)
    ExerciseAnimType.TOE_TOUCH -> ExerciseVisualAsset(R.raw.anim_toe_touch, isGif = true)
    ExerciseAnimType.DEAD_BUG -> ExerciseVisualAsset(R.raw.anim_dead_bug, isGif = true)
    ExerciseAnimType.FLUTTER_KICK -> ExerciseVisualAsset(R.raw.anim_flutter_kick, isGif = true)
    ExerciseAnimType.LEG_RAISE -> ExerciseVisualAsset(R.raw.anim_leg_raise, isGif = true)
    ExerciseAnimType.HANGING_LEG_RAISE -> ExerciseVisualAsset(R.drawable.ex_hanging_leg_raise, isGif = false)
    ExerciseAnimType.HOLLOW_HOLD -> ExerciseVisualAsset(R.drawable.ex_hollow_hold, isGif = false)
    ExerciseAnimType.HIGH_KNEES -> ExerciseVisualAsset(R.raw.anim_high_knees, isGif = true)
    ExerciseAnimType.GLUTE_BRIDGE -> ExerciseVisualAsset(R.raw.anim_glute_bridge, isGif = true)
    ExerciseAnimType.WALL_SIT -> ExerciseVisualAsset(R.drawable.ex_wall_sit, isGif = false)
    ExerciseAnimType.RUSSIAN_TWIST -> ExerciseVisualAsset(R.raw.anim_russian_twist, isGif = true)
    ExerciseAnimType.SUPERMAN -> ExerciseVisualAsset(R.raw.anim_superman, isGif = true)
    ExerciseAnimType.BICYCLE_CRUNCH -> ExerciseVisualAsset(R.raw.anim_bicycle_crunch, isGif = true)
    ExerciseAnimType.BIRD_DOG -> ExerciseVisualAsset(R.raw.anim_bird_dog, isGif = true)
    ExerciseAnimType.HAMSTRING_STRETCH -> ExerciseVisualAsset(R.raw.anim_hamstring_stretch, isGif = true)
    ExerciseAnimType.HIP_FLEXOR_STRETCH -> ExerciseVisualAsset(R.drawable.ex_hip_flexor_stretch, isGif = false)
    ExerciseAnimType.HIP_90_90 -> ExerciseVisualAsset(R.drawable.ex_hip_90_90, isGif = false)
    ExerciseAnimType.QUAD_STRETCH -> ExerciseVisualAsset(R.drawable.ex_quad_stretch, isGif = false)
    ExerciseAnimType.CHILDS_POSE -> ExerciseVisualAsset(R.drawable.ex_childs_pose, isGif = false)
    ExerciseAnimType.COBRA_STRETCH -> ExerciseVisualAsset(R.drawable.ex_cobra_stretch, isGif = false)
    ExerciseAnimType.CAT_COW -> ExerciseVisualAsset(R.raw.anim_cat_cow, isGif = true)
    ExerciseAnimType.THORACIC_ROTATION -> ExerciseVisualAsset(R.drawable.ex_thoracic_rotation, isGif = false)
    ExerciseAnimType.WORLDS_GREATEST_STRETCH -> ExerciseVisualAsset(R.drawable.ex_worlds_greatest_stretch, isGif = false)
    ExerciseAnimType.ARM_CIRCLES -> ExerciseVisualAsset(R.drawable.ex_arm_circles, isGif = false)
    ExerciseAnimType.SHOULDER_STRETCH -> ExerciseVisualAsset(R.drawable.ex_shoulder_stretch, isGif = false)
    ExerciseAnimType.CHEST_OPENER -> ExerciseVisualAsset(R.drawable.ex_chest_opener, isGif = false)
    ExerciseAnimType.ANKLE_ROCK -> ExerciseVisualAsset(R.drawable.ex_ankle_rock, isGif = false)
    ExerciseAnimType.CHEEK_LIFT -> ExerciseVisualAsset(R.raw.anim_cheek_lift, isGif = true)
    ExerciseAnimType.CHEEK_PUFF -> ExerciseVisualAsset(R.raw.anim_cheek_puff, isGif = true)
    ExerciseAnimType.BROW_LIFT -> ExerciseVisualAsset(R.raw.anim_brow_lift, isGif = true)
    ExerciseAnimType.EYE_SQUEEZE -> ExerciseVisualAsset(R.raw.anim_eye_squeeze, isGif = true)
    ExerciseAnimType.FISH_FACE -> ExerciseVisualAsset(R.raw.anim_fish_face, isGif = true)
    ExerciseAnimType.CHIN_LIFT -> ExerciseVisualAsset(R.raw.anim_chin_lift, isGif = true)
    ExerciseAnimType.MEWING -> ExerciseVisualAsset(R.raw.anim_mewing, isGif = true)
    ExerciseAnimType.VOWEL_STRETCH -> ExerciseVisualAsset(R.raw.anim_vowel_stretch, isGif = true)
    ExerciseAnimType.JAW_JUT -> ExerciseVisualAsset(R.raw.anim_jaw_jut, isGif = true)
    ExerciseAnimType.TONGUE_PRESS -> ExerciseVisualAsset(R.raw.anim_tongue_press, isGif = true)
    ExerciseAnimType.CHIN_TUCK -> ExerciseVisualAsset(R.raw.anim_chin_tuck, isGif = true)
    ExerciseAnimType.NECK_FLEXION -> ExerciseVisualAsset(R.raw.anim_neck_flexion, isGif = true)
    ExerciseAnimType.ISOMETRIC_NECK -> ExerciseVisualAsset(R.raw.anim_isometric_neck, isGif = true)
    ExerciseAnimType.SIDE_NECK_TILT -> ExerciseVisualAsset(R.raw.anim_side_neck_tilt, isGif = true)
    ExerciseAnimType.NECK_ROTATION -> ExerciseVisualAsset(R.raw.anim_neck_rotation, isGif = true)
    ExerciseAnimType.GENERIC -> ExerciseVisualAsset(R.raw.anim_lunge_touch, isGif = true)
}

private fun unwrapAnimatable(drawable: Drawable?): Animatable? = when {
    drawable == null -> null
    drawable is Animatable -> drawable
    drawable is ScaleDrawable -> unwrapAnimatable(drawable.child)
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && drawable is DrawableWrapper -> unwrapAnimatable(drawable.drawable)
    else -> null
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
    ExerciseAnimType.DEEP_SQUAT_HOLD -> listOf(
        "Set feet flat slightly wider than hips and sink deep between knees.",
        "Keep chest upright and gently press elbows outward against inner knees.",
        "Breathe slowly into your hips to build ankle and hip mobility."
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
    ExerciseAnimType.SIDE_PLANK -> listOf(
        "Stack elbow directly beneath shoulder and keep hips high.",
        "Form a straight line from ankles through torso to crown.",
        "Brace obliques steadily and switch sides for equal duration."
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
    ExerciseAnimType.CRUNCH -> listOf(
        "Press lower back gently into the mat and tuck chin softly.",
        "Lift shoulder blades by curling ribs toward pelvis.",
        "Pause 1 second at peak tension before lowering with control."
    )
    ExerciseAnimType.REVERSE_CRUNCH -> listOf(
        "Keep lower back flat and knees softly bent at ~90°.",
        "Curl hips slightly off the mat using lower abs, not momentum.",
        "Lower pelvis slowly so your back never arches off the floor."
    )
    ExerciseAnimType.TOE_TOUCH -> listOf(
        "Extend legs upward perpendicular to the floor.",
        "Reach fingertips smoothly toward your toes by flexing upper abs.",
        "Keep neck relaxed and lower shoulders under control."
    )
    ExerciseAnimType.DEAD_BUG -> listOf(
        "Glue lower back flat against the floor for the entire set.",
        "Extend opposite arm and leg slowly until hovering above the mat.",
        "Exhale on extension and return cleanly before switching sides."
    )
    ExerciseAnimType.FLUTTER_KICK -> listOf(
        "Slide hands lightly under glutes if needed to anchor low back.",
        "Make small, brisk kicks a few inches above the floor.",
        "Keep legs long and breathe steadily throughout."
    )
    ExerciseAnimType.LEG_RAISE -> listOf(
        "Press your lower back gently into the floor throughout.",
        "Keep legs straight and lift smoothly to 90°.",
        "Lower heels near the floor without arching your spine."
    )
    ExerciseAnimType.HANGING_LEG_RAISE -> listOf(
        "Hang actively from the bar with shoulders engaged down away from ears.",
        "Curl pelvis upward as you lift straight legs toward parallel.",
        "Lower legs smoothly with zero swinging momentum."
    )
    ExerciseAnimType.HOLLOW_HOLD -> listOf(
        "Press your entire lower back firmly into the floor with zero gap.",
        "Lift shoulders slightly and hover straight legs and overhead arms.",
        "Breathe steadily while holding rigid tension across your deep core."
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
    ExerciseAnimType.BIRD_DOG -> listOf(
        "Start on all fours with wrists under shoulders and knees under hips.",
        "Reach opposite arm and leg straight out without twisting hips.",
        "Pause 2 seconds with core braced, then switch sides smoothly."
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
    ExerciseAnimType.CHEST_OPENER -> listOf(
        "Clasp hands gently behind your lower back with chest lifted tall.",
        "Roll shoulders down and back to open the front of your chest.",
        "Hold steady with relaxed breathing — avoid overarching low back."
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
    ExerciseAnimType.PLANK, ExerciseAnimType.SIDE_PLANK, ExerciseAnimType.WALL_SIT,
    ExerciseAnimType.HOLLOW_HOLD, ExerciseAnimType.DEEP_SQUAT_HOLD ->
        if (p < 0.5f) "BRACE & BREATHE" else "HOLD POSTURE"
    ExerciseAnimType.HAMSTRING_STRETCH, ExerciseAnimType.HIP_FLEXOR_STRETCH,
    ExerciseAnimType.QUAD_STRETCH, ExerciseAnimType.CHILDS_POSE,
    ExerciseAnimType.COBRA_STRETCH, ExerciseAnimType.SHOULDER_STRETCH,
    ExerciseAnimType.CHEST_OPENER ->
        if (p < 0.5f) "INHALE & RELAX" else "DEEPEN HOLD"
    ExerciseAnimType.MEWING -> when {
        p < 0.14f -> "RELAX"
        p < 0.42f -> "LIFT TONGUE"
        p < 0.68f -> "HOLD PALATE"
        else -> "RELEASE"
    }
    ExerciseAnimType.CHEEK_PUFF -> when {
        p < 0.08f || p > 0.94f -> "NEUTRAL"
        p < 0.50f -> "PUFF RIGHT"
        else -> "PUFF LEFT"
    }
    ExerciseAnimType.VOWEL_STRETCH -> if (p > 0.25f && p < 0.75f) "SHAPE 'E'" else "SHAPE 'O'"
    ExerciseAnimType.SIDE_NECK_TILT -> when {
        p < 0.08f || p > 0.94f -> "CENTER"
        p < 0.50f -> "TILT RIGHT"
        else -> "TILT LEFT"
    }
    ExerciseAnimType.NECK_ROTATION -> when {
        p < 0.08f || p > 0.94f -> "CENTER"
        p < 0.50f -> "TURN RIGHT"
        else -> "TURN LEFT"
    }
    ExerciseAnimType.NECK_FLEXION -> when {
        p < 0.08f || p > 0.94f -> "NEUTRAL"
        p < 0.50f -> "CHIN DOWN"
        else -> "LOOK UP"
    }
    ExerciseAnimType.ISOMETRIC_NECK -> if (p < 0.5f) "PRESS RIGHT" else "PRESS LEFT"
    ExerciseAnimType.CHIN_TUCK -> when {
        p < 0.14f -> "NEUTRAL"
        p < 0.42f -> "GLIDE BACK"
        p < 0.68f -> "HOLD TUCK"
        else -> "RELEASE"
    }
    ExerciseAnimType.CHEEK_LIFT, ExerciseAnimType.BROW_LIFT, ExerciseAnimType.EYE_SQUEEZE,
    ExerciseAnimType.FISH_FACE, ExerciseAnimType.CHIN_LIFT, ExerciseAnimType.JAW_JUT,
    ExerciseAnimType.TONGUE_PRESS -> when {
        p < 0.14f -> "REST"
        p < 0.42f -> "ENGAGE"
        p < 0.68f -> "HOLD"
        else -> "RELEASE"
    }
    ExerciseAnimType.CAT_COW -> if (p < 0.5f) "CAT (ARCH)" else "COW (DROP)"
    ExerciseAnimType.THORACIC_ROTATION, ExerciseAnimType.WORLDS_GREATEST_STRETCH ->
        if (p < 0.5f) "ROTATE OPEN" else "RETURN"
    ExerciseAnimType.HIGH_KNEES, ExerciseAnimType.BICYCLE_CRUNCH, ExerciseAnimType.RUSSIAN_TWIST,
    ExerciseAnimType.HIP_90_90, ExerciseAnimType.DEAD_BUG, ExerciseAnimType.BIRD_DOG ->
        if (p < 0.5f) "LEFT SIDE" else "RIGHT SIDE"
    ExerciseAnimType.JUMPING_JACK -> if (p < 0.5f) "JUMP WIDE" else "SNAP IN"
    ExerciseAnimType.SIT_UP, ExerciseAnimType.CRUNCH, ExerciseAnimType.REVERSE_CRUNCH,
    ExerciseAnimType.TOE_TOUCH, ExerciseAnimType.LEG_RAISE, ExerciseAnimType.HANGING_LEG_RAISE,
    ExerciseAnimType.GLUTE_BRIDGE, ExerciseAnimType.SUPERMAN ->
        if (p < 0.48f) "LIFT & SQUEEZE" else "CONTROL DOWN"
    ExerciseAnimType.BURPEE -> when {
        p < 0.25f -> "DROP DOWN"
        p < 0.55f -> "PUSH-UP"
        p < 0.80f -> "SNAP IN"
        else -> "STAND / JUMP"
    }
    ExerciseAnimType.MOUNTAIN_CLIMBER -> if (p < 0.5f) "LEFT DRIVE" else "RIGHT DRIVE"
    ExerciseAnimType.PULL_UP, ExerciseAnimType.BENT_ROW, ExerciseAnimType.FACE_PULL,
    ExerciseAnimType.BICEP_CURL, ExerciseAnimType.DEADLIFT ->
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
    val context = LocalContext.current
    val animType = remember(exerciseName) { resolveAnimType(exerciseName) }
    val asset = remember(animType) { resolveVisualAsset(animType) }
    var animatable by remember(asset.resId) { mutableStateOf<Animatable?>(null) }

    val imageRequest = remember(asset.resId) {
        ImageRequest.Builder(context)
            .data(asset.resId)
            .crossfade(false)
            .build()
    }

    LaunchedEffect(isPlaying, animatable) {
        animatable?.let { drawable ->
            if (isPlaying) drawable.start() else drawable.stop()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ex_phase")
    val cycleMs = if (slowMo) 3800 else 2200
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase_cycle"
    )
    val guideScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "guide_pulse"
    )

    LaunchedEffect(isPlaying, phase, animType) {
        if (isPlaying) {
            onPhaseChanged?.invoke(phaseLabel(animType, phase))
        } else {
            onPhaseChanged?.invoke("PAUSED")
        }
    }

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(AssetBackdropWhite),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = "$exerciseName form demonstration",
            contentScale = ContentScale.Fit,
            onSuccess = { state ->
                val found = unwrapAnimatable(state.result.drawable)
                animatable = found
                if (found != null) {
                    if (isPlaying) found.start() else found.stop()
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .graphicsLayer {
                    if (!asset.isGif && isPlaying) {
                        scaleX = guideScale
                        scaleY = guideScale
                    }
                }
        )
    }
}

@Composable
fun ExerciseFormDialog(
    exercise: ExerciseTemplate,
    onDismiss: () -> Unit
) {
    val animType = remember(exercise.name) { resolveAnimType(exercise.name) }
    val asset = remember(animType) { resolveVisualAsset(animType) }
    var isPlaying by remember { mutableStateOf(true) }
    var currentPhase by remember { mutableStateOf(if (asset.isGif) "ANIMATED DEMO" else "3D GUIDE") }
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
                        .height(240.dp)
                ) {
                    ExerciseAnimationPreview(
                        exerciseName = exercise.name,
                        isPlaying = isPlaying,
                        onPhaseChanged = { currentPhase = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("exercise_demo_canvas")
                    )
                    Surface(
                        color = Color.Transparent,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.5.dp, ForgeDarkRed),
                        modifier = Modifier.fillMaxSize()
                    ) {}
                    Surface(
                        color = ForgeBlack.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(topStart = 8.dp),
                        modifier = Modifier.align(Alignment.BottomEnd)
                    ) {
                        Text(
                            text = if (asset.isGif) "3D ANIMATED" else "3D GUIDE",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (asset.isGif) ForgeRedBright else ForgeWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                ForgeOutlinedButton(
                    text = if (isPlaying) "Pause Demo" else "Play Demo",
                    icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    borderColor = if (isPlaying) ForgeBorderStrong else ForgeRed,
                    contentColor = if (isPlaying) ForgeWhite else ForgeRedBright,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exercise_demo_toggle_button"),
                    onClick = { isPlaying = !isPlaying }
                )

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
    width: Dp = 84.dp,
    height: Dp = 74.dp,
    onClick: () -> Unit
) {
    val asset = remember(exerciseName) { resolveVisualAsset(resolveAnimType(exerciseName)) }

    Surface(
        modifier = Modifier
            .size(width = width, height = height)
            .clickable(onClick = onClick)
            .testTag("exercise_thumb_${exerciseName.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(10.dp),
        color = AssetBackdropWhite,
        border = BorderStroke(1.dp, ForgeDarkRed)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ExerciseAnimationPreview(
                exerciseName = exerciseName,
                isPlaying = true,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = ForgeBlack.copy(alpha = 0.76f),
                shape = RoundedCornerShape(topStart = 6.dp),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    if (asset.isGif) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Animated preview",
                            tint = ForgeRedBright,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                    Text(
                        text = if (asset.isGif) "3D" else "GUIDE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (asset.isGif) ForgeRedBright else ForgeWhite
                    )
                }
            }
        }
    }
}
