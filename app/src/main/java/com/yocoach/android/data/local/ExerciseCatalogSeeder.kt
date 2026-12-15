package com.yocoach.android.data.local

import com.yocoach.android.data.local.dao.ExerciseCatalogDao
import com.yocoach.android.data.local.entity.ExerciseEntity

/** Curated text-only starter catalogue. Media remains empty until properly licensed assets are added. */
object ExerciseCatalogSeeder {
    private fun exercise(
        id: String, name: String, muscle: String, equipment: String,
        pattern: String, description: String, difficulty: String = "BEGINNER",
        secondaryMusclesJson: String = "[]"
    ) = ExerciseEntity(
        id = id, name = name, description = description,
        primaryMuscleGroup = muscle, secondaryMuscleGroupsJson = secondaryMusclesJson,
        equipment = equipment,
        movementPattern = pattern, difficulty = difficulty,
        safetyNotes = "Use a controlled range of motion. Stop if you feel sharp pain.",
        isPublished = true
    )

    private val starterExercises = listOf(
        exercise("chest_machine_press","Machine Chest Press","CHEST","MACHINE","HORIZONTAL_PUSH","Press the handles forward while keeping your shoulders comfortable.", secondaryMusclesJson = """["Triceps","Front deltoids"]"""),
        exercise("chest_db_bench","Dumbbell Bench Press","CHEST","DUMBBELL","HORIZONTAL_PUSH","Lower the dumbbells under control and press without bouncing.","INTERMEDIATE", """["Triceps","Front deltoids"]"""),
        exercise("chest_incline_db","Incline Dumbbell Press","CHEST","DUMBBELL","INCLINE_PUSH","Press from a shallow incline with wrists stacked over elbows.","INTERMEDIATE"),
        exercise("chest_cable_fly","Cable Chest Fly","CHEST","CABLE","HORIZONTAL_ADDUCTION","Bring the handles together in a smooth arc with a soft elbow bend."),
        exercise("chest_pec_deck","Pec Deck Fly","CHEST","MACHINE","HORIZONTAL_ADDUCTION","Bring the pads together without forcing a deep shoulder stretch."),
        exercise("chest_push_up","Push-Up","CHEST","BODYWEIGHT","HORIZONTAL_PUSH","Keep your body in a straight line and lower with control."),
        exercise("back_lat_pulldown","Lat Pulldown","BACK","CABLE","VERTICAL_PULL","Pull the bar toward the upper chest without leaning excessively.", secondaryMusclesJson = """["Biceps","Rear deltoids"]"""),
        exercise("back_neutral_pulldown","Neutral-Grip Lat Pulldown","BACK","CABLE","VERTICAL_PULL","Pull the neutral handles down while keeping the torso steady."),
        exercise("back_seated_row","Seated Cable Row","BACK","CABLE","HORIZONTAL_PULL","Pull toward the torso without rocking or rounding the lower back.", secondaryMusclesJson = """["Biceps","Rear deltoids"]"""),
        exercise("back_chest_supported_row","Chest-Supported Row","BACK","MACHINE","HORIZONTAL_PULL","Pull the handles back while keeping the chest supported."),
        exercise("back_one_arm_row","Single-Arm Dumbbell Row","BACK","DUMBBELL","HORIZONTAL_PULL","Brace on a bench and row the dumbbell toward the hip.","INTERMEDIATE"),
        exercise("back_assisted_pullup","Assisted Pull-Up","BACK","MACHINE","VERTICAL_PULL","Use assistance that allows smooth, controlled repetitions.","INTERMEDIATE"),
        exercise("back_face_pull","Face Pull","BACK","CABLE","HORIZONTAL_PULL","Pull the rope toward face level with elbows comfortably high."),
        exercise("shoulder_machine_press","Machine Shoulder Press","SHOULDERS","MACHINE","VERTICAL_PUSH","Press overhead within a comfortable shoulder range.", secondaryMusclesJson = """["Triceps","Upper chest"]"""),
        exercise("shoulder_db_press","Seated Dumbbell Shoulder Press","SHOULDERS","DUMBBELL","VERTICAL_PUSH","Press overhead without arching the lower back.","INTERMEDIATE"),
        exercise("shoulder_lateral_raise","Dumbbell Lateral Raise","SHOULDERS","DUMBBELL","ABDUCTION","Raise the arms out to the sides without swinging.", secondaryMusclesJson = """["Upper trapezius"]"""),
        exercise("shoulder_cable_lateral","Cable Lateral Raise","SHOULDERS","CABLE","ABDUCTION","Raise the cable arm out to the side with a controlled tempo."),
        exercise("shoulder_reverse_pecdeck","Reverse Pec Deck","SHOULDERS","MACHINE","HORIZONTAL_ABDUCTION","Move the arms apart while keeping the chest supported."),
        exercise("shoulder_front_raise","Dumbbell Front Raise","SHOULDERS","DUMBBELL","SHOULDER_FLEXION","Raise the dumbbells to a comfortable height without swinging."),
        exercise("arms_biceps_curl","Dumbbell Biceps Curl","ARMS","DUMBBELL","ELBOW_FLEXION","Curl without swinging the torso.", secondaryMusclesJson = """["Brachialis","Forearms"]"""),
        exercise("arms_hammer_curl","Dumbbell Hammer Curl","ARMS","DUMBBELL","ELBOW_FLEXION","Keep palms facing each other and curl smoothly."),
        exercise("arms_cable_curl","Cable Biceps Curl","ARMS","CABLE","ELBOW_FLEXION","Keep elbows close to your sides as you curl."),
        exercise("arms_preacher_curl","Preacher Curl Machine","ARMS","MACHINE","ELBOW_FLEXION","Keep upper arms supported and avoid forcing the bottom position."),
        exercise("arms_triceps_pushdown","Cable Triceps Pushdown","ARMS","CABLE","ELBOW_EXTENSION","Extend the elbows while keeping upper arms close to your sides.", secondaryMusclesJson = """["Shoulders"]"""),
        exercise("arms_overhead_extension","Overhead Cable Triceps Extension","ARMS","CABLE","ELBOW_EXTENSION","Extend the elbows overhead without flaring the ribs."),
        exercise("arms_triceps_dip","Assisted Triceps Dip","ARMS","MACHINE","ELBOW_EXTENSION","Use assistance and a comfortable shoulder depth.","INTERMEDIATE"),
        exercise("legs_leg_press","Leg Press","LEGS","MACHINE","SQUAT","Lower until your hips remain supported, then press without locking the knees.", secondaryMusclesJson = """["Glutes","Hamstrings"]"""),
        exercise("legs_goblet_squat","Goblet Squat","LEGS","DUMBBELL","SQUAT","Sit between the hips while keeping the whole foot grounded."),
        exercise("legs_box_squat","Box Squat","LEGS","BODYWEIGHT","SQUAT","Sit back to a stable box and stand with control."),
        exercise("legs_leg_extension","Leg Extension","LEGS","MACHINE","KNEE_EXTENSION","Extend the knees smoothly without snapping them straight."),
        exercise("legs_hamstring_curl","Seated Hamstring Curl","LEGS","MACHINE","KNEE_FLEXION","Curl the pad down smoothly and return under control.", secondaryMusclesJson = """["Calves"]"""),
        exercise("legs_lying_curl","Lying Hamstring Curl","LEGS","MACHINE","KNEE_FLEXION","Curl the pad toward the body without lifting the hips."),
        exercise("legs_calf_raise","Standing Calf Raise","LEGS","MACHINE","ANKLE_PLANTARFLEXION","Rise through the balls of the feet and lower slowly."),
        exercise("legs_seated_calf","Seated Calf Raise","LEGS","MACHINE","ANKLE_PLANTARFLEXION","Lift and lower the heels through a comfortable range."),
        exercise("legs_hip_thrust","Hip Thrust","GLUTES","BARBELL","HIP_EXTENSION","Drive through the feet and finish with a controlled hip extension.","INTERMEDIATE", """["Hamstrings","Core stabilisers"]"""),
        exercise("legs_glute_bridge","Glute Bridge","GLUTES","BODYWEIGHT","HIP_EXTENSION","Lift the hips while keeping the ribs down."),
        exercise("legs_romanian_deadlift","Dumbbell Romanian Deadlift","LEGS","DUMBBELL","HIP_HINGE","Hinge at the hips with a neutral spine and soft knees.","INTERMEDIATE", """["Glutes","Hamstrings","Back extensors"]"""),
        exercise("legs_split_squat","Split Squat","LEGS","BODYWEIGHT","SINGLE_LEG_SQUAT","Lower under control while keeping balance and a comfortable stance.","INTERMEDIATE"),
        exercise("core_plank","Forearm Plank","CORE","BODYWEIGHT","TRUNK_STABILITY","Brace gently and keep the body aligned."),
        exercise("core_dead_bug","Dead Bug","CORE","BODYWEIGHT","TRUNK_STABILITY","Move opposite arm and leg while keeping the lower back controlled."),
        exercise("core_pallof_press","Pallof Press","CORE","CABLE","ANTI_ROTATION","Press the handle away while resisting rotation."),
        exercise("core_cable_crunch","Cable Crunch","CORE","CABLE","TRUNK_FLEXION","Curl the torso gently without pulling with the arms."),
        exercise("core_side_plank","Side Plank","CORE","BODYWEIGHT","LATERAL_STABILITY","Keep the hips lifted and torso aligned."),
        exercise("core_bird_dog","Bird Dog","CORE","BODYWEIGHT","TRUNK_STABILITY","Reach opposite arm and leg while keeping the pelvis steady."),
        exercise("cardio_treadmill_walk","Treadmill Walk","CARDIO","TREADMILL","CARDIO","Walk at a pace that allows controlled breathing."),
        exercise("cardio_stationary_bike","Stationary Bike","CARDIO","BIKE","CARDIO","Pedal smoothly and adjust resistance to your fitness level."),
        exercise("cardio_elliptical","Elliptical Trainer","CARDIO","ELLIPTICAL","CARDIO","Use a steady stride and a comfortable resistance."),
        exercise("chest_incline_machine","Incline Machine Chest Press","CHEST","MACHINE","INCLINE_PUSH","Press forward and slightly upward while keeping the shoulder blades supported."),
        exercise("chest_cable_low_high","Low-to-High Cable Fly","CHEST","CABLE","HORIZONTAL_ADDUCTION","Bring the handles upward and together in a smooth arc without shrugging."),
        exercise("back_straight_arm_pulldown","Straight-Arm Cable Pulldown","BACK","CABLE","SHOULDER_EXTENSION","Sweep the bar toward the thighs while keeping a soft bend in the elbows."),
        exercise("back_back_extension","Back Extension","BACK","MACHINE","TRUNK_EXTENSION","Raise the torso until it is aligned with the legs; avoid overextending."),
        exercise("shoulder_cable_rear_delt","Cable Rear-Delt Fly","SHOULDERS","CABLE","HORIZONTAL_ABDUCTION","Move the arms apart with light resistance and controlled shoulder motion."),
        exercise("shoulder_y_raise","Incline Bench Y-Raise","SHOULDERS","DUMBBELL","SCAPULAR_UPWARD_ROTATION","Raise light dumbbells into a Y shape without shrugging excessively."),
        exercise("arms_incline_curl","Incline Dumbbell Curl","ARMS","DUMBBELL","ELBOW_FLEXION","Keep the upper arms still and curl through a comfortable range.","INTERMEDIATE"),
        exercise("arms_rope_overhead_extension","Rope Overhead Triceps Extension","ARMS","CABLE","ELBOW_EXTENSION","Extend the elbows smoothly while keeping the upper arms steady."),
        exercise("legs_hip_abduction","Hip Abduction Machine","GLUTES","MACHINE","HIP_ABDUCTION","Move the knees outward with control and avoid bouncing."),
        exercise("legs_hip_adduction","Hip Adduction Machine","LEGS","MACHINE","HIP_ADDUCTION","Bring the legs together smoothly without forcing the range."),
        exercise("legs_glute_kickback","Cable Glute Kickback","GLUTES","CABLE","HIP_EXTENSION","Extend the hip without arching the lower back or rotating the pelvis."),
        exercise("legs_step_up","Dumbbell Step-Up","LEGS","DUMBBELL","SINGLE_LEG_SQUAT","Step onto a stable platform and drive through the working foot.","INTERMEDIATE"),
        exercise("legs_reverse_lunge","Reverse Lunge","LEGS","BODYWEIGHT","SINGLE_LEG_SQUAT","Step back and lower under control, using a comfortable stride.","INTERMEDIATE"),
        exercise("legs_tibialis_raise","Tibialis Raise","LEGS","BODYWEIGHT","ANKLE_DORSIFLEXION","Lift the toes toward the shins while keeping the heels grounded."),
        exercise("legs_trap_bar_deadlift","Trap-Bar Deadlift","LEGS","BARBELL","HIP_HINGE","Brace, push through the floor and stand tall without leaning back.","INTERMEDIATE"),
        exercise("core_hanging_knee_raise","Hanging Knee Raise","CORE","BODYWEIGHT","TRUNK_FLEXION","Raise the knees without swinging and lower them with control.","INTERMEDIATE"),
        exercise("core_cable_woodchop","Cable Wood Chop","CORE","CABLE","ROTATION","Rotate through the upper torso in a controlled range while keeping hips stable."),
        exercise("core_suitcase_carry","Suitcase Carry","CORE","DUMBBELL","LATERAL_STABILITY","Walk tall with one weight at your side, resisting leaning."),
        exercise("cardio_incline_walk","Incline Treadmill Walk","CARDIO","TREADMILL","CARDIO","Choose an incline and pace that allow steady, controlled breathing.")
    )

    /**
     * Idempotently adds new catalogue entries on every launch. Existing rows are
     * never overwritten, so user-visible catalogue updates reach existing installs
     * without changing exercise snapshots or programme prescriptions.
     */
    suspend fun seedCatalog(dao: ExerciseCatalogDao) {
        dao.insertAll(starterExercises)
    }
}
