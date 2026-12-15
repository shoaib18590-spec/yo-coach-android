package com.yocoach.android.data.local

import com.yocoach.android.data.local.dao.ExerciseCatalogDao
import com.yocoach.android.data.local.entity.ExerciseEntity

/** Curated text-only starter catalogue. Media remains empty until properly licensed assets are added. */
object ExerciseCatalogSeeder {
    private fun exercise(
        id: String, name: String, muscle: String, equipment: String,
        pattern: String, description: String, difficulty: String = "BEGINNER"
    ) = ExerciseEntity(
        id = id, name = name, description = description,
        primaryMuscleGroup = muscle, equipment = equipment,
        movementPattern = pattern, difficulty = difficulty,
        safetyNotes = "Use a controlled range of motion. Stop if you feel sharp pain.",
        isPublished = true
    )

    private val starterExercises = listOf(
        exercise("chest_machine_press","Machine Chest Press","CHEST","MACHINE","HORIZONTAL_PUSH","Press the handles forward while keeping your shoulders comfortable."),
        exercise("chest_db_bench","Dumbbell Bench Press","CHEST","DUMBBELL","HORIZONTAL_PUSH","Lower the dumbbells under control and press without bouncing.","INTERMEDIATE"),
        exercise("chest_incline_db","Incline Dumbbell Press","CHEST","DUMBBELL","INCLINE_PUSH","Press from a shallow incline with wrists stacked over elbows.","INTERMEDIATE"),
        exercise("chest_cable_fly","Cable Chest Fly","CHEST","CABLE","HORIZONTAL_ADDUCTION","Bring the handles together in a smooth arc with a soft elbow bend."),
        exercise("chest_pec_deck","Pec Deck Fly","CHEST","MACHINE","HORIZONTAL_ADDUCTION","Bring the pads together without forcing a deep shoulder stretch."),
        exercise("chest_push_up","Push-Up","CHEST","BODYWEIGHT","HORIZONTAL_PUSH","Keep your body in a straight line and lower with control."),
        exercise("back_lat_pulldown","Lat Pulldown","BACK","CABLE","VERTICAL_PULL","Pull the bar toward the upper chest without leaning excessively."),
        exercise("back_neutral_pulldown","Neutral-Grip Lat Pulldown","BACK","CABLE","VERTICAL_PULL","Pull the neutral handles down while keeping the torso steady."),
        exercise("back_seated_row","Seated Cable Row","BACK","CABLE","HORIZONTAL_PULL","Pull toward the torso without rocking or rounding the lower back."),
        exercise("back_chest_supported_row","Chest-Supported Row","BACK","MACHINE","HORIZONTAL_PULL","Pull the handles back while keeping the chest supported."),
        exercise("back_one_arm_row","Single-Arm Dumbbell Row","BACK","DUMBBELL","HORIZONTAL_PULL","Brace on a bench and row the dumbbell toward the hip.","INTERMEDIATE"),
        exercise("back_assisted_pullup","Assisted Pull-Up","BACK","MACHINE","VERTICAL_PULL","Use assistance that allows smooth, controlled repetitions.","INTERMEDIATE"),
        exercise("back_face_pull","Face Pull","BACK","CABLE","HORIZONTAL_PULL","Pull the rope toward face level with elbows comfortably high."),
        exercise("shoulder_machine_press","Machine Shoulder Press","SHOULDERS","MACHINE","VERTICAL_PUSH","Press overhead within a comfortable shoulder range."),
        exercise("shoulder_db_press","Seated Dumbbell Shoulder Press","SHOULDERS","DUMBBELL","VERTICAL_PUSH","Press overhead without arching the lower back.","INTERMEDIATE"),
        exercise("shoulder_lateral_raise","Dumbbell Lateral Raise","SHOULDERS","DUMBBELL","ABDUCTION","Raise the arms out to the sides without swinging."),
        exercise("shoulder_cable_lateral","Cable Lateral Raise","SHOULDERS","CABLE","ABDUCTION","Raise the cable arm out to the side with a controlled tempo."),
        exercise("shoulder_reverse_pecdeck","Reverse Pec Deck","SHOULDERS","MACHINE","HORIZONTAL_ABDUCTION","Move the arms apart while keeping the chest supported."),
        exercise("shoulder_front_raise","Dumbbell Front Raise","SHOULDERS","DUMBBELL","SHOULDER_FLEXION","Raise the dumbbells to a comfortable height without swinging."),
        exercise("arms_biceps_curl","Dumbbell Biceps Curl","ARMS","DUMBBELL","ELBOW_FLEXION","Curl without swinging the torso."),
        exercise("arms_hammer_curl","Dumbbell Hammer Curl","ARMS","DUMBBELL","ELBOW_FLEXION","Keep palms facing each other and curl smoothly."),
        exercise("arms_cable_curl","Cable Biceps Curl","ARMS","CABLE","ELBOW_FLEXION","Keep elbows close to your sides as you curl."),
        exercise("arms_preacher_curl","Preacher Curl Machine","ARMS","MACHINE","ELBOW_FLEXION","Keep upper arms supported and avoid forcing the bottom position."),
        exercise("arms_triceps_pushdown","Cable Triceps Pushdown","ARMS","CABLE","ELBOW_EXTENSION","Extend the elbows while keeping upper arms close to your sides."),
        exercise("arms_overhead_extension","Overhead Cable Triceps Extension","ARMS","CABLE","ELBOW_EXTENSION","Extend the elbows overhead without flaring the ribs."),
        exercise("arms_triceps_dip","Assisted Triceps Dip","ARMS","MACHINE","ELBOW_EXTENSION","Use assistance and a comfortable shoulder depth.","INTERMEDIATE"),
        exercise("legs_leg_press","Leg Press","LEGS","MACHINE","SQUAT","Lower until your hips remain supported, then press without locking the knees."),
        exercise("legs_goblet_squat","Goblet Squat","LEGS","DUMBBELL","SQUAT","Sit between the hips while keeping the whole foot grounded."),
        exercise("legs_box_squat","Box Squat","LEGS","BODYWEIGHT","SQUAT","Sit back to a stable box and stand with control."),
        exercise("legs_leg_extension","Leg Extension","LEGS","MACHINE","KNEE_EXTENSION","Extend the knees smoothly without snapping them straight."),
        exercise("legs_hamstring_curl","Seated Hamstring Curl","LEGS","MACHINE","KNEE_FLEXION","Curl the pad down smoothly and return under control."),
        exercise("legs_lying_curl","Lying Hamstring Curl","LEGS","MACHINE","KNEE_FLEXION","Curl the pad toward the body without lifting the hips."),
        exercise("legs_calf_raise","Standing Calf Raise","LEGS","MACHINE","ANKLE_PLANTARFLEXION","Rise through the balls of the feet and lower slowly."),
        exercise("legs_seated_calf","Seated Calf Raise","LEGS","MACHINE","ANKLE_PLANTARFLEXION","Lift and lower the heels through a comfortable range."),
        exercise("legs_hip_thrust","Hip Thrust","GLUTES","BARBELL","HIP_EXTENSION","Drive through the feet and finish with a controlled hip extension.","INTERMEDIATE"),
        exercise("legs_glute_bridge","Glute Bridge","GLUTES","BODYWEIGHT","HIP_EXTENSION","Lift the hips while keeping the ribs down."),
        exercise("legs_romanian_deadlift","Dumbbell Romanian Deadlift","LEGS","DUMBBELL","HIP_HINGE","Hinge at the hips with a neutral spine and soft knees.","INTERMEDIATE"),
        exercise("legs_split_squat","Split Squat","LEGS","BODYWEIGHT","SINGLE_LEG_SQUAT","Lower under control while keeping balance and a comfortable stance.","INTERMEDIATE"),
        exercise("core_plank","Forearm Plank","CORE","BODYWEIGHT","TRUNK_STABILITY","Brace gently and keep the body aligned."),
        exercise("core_dead_bug","Dead Bug","CORE","BODYWEIGHT","TRUNK_STABILITY","Move opposite arm and leg while keeping the lower back controlled."),
        exercise("core_pallof_press","Pallof Press","CORE","CABLE","ANTI_ROTATION","Press the handle away while resisting rotation."),
        exercise("core_cable_crunch","Cable Crunch","CORE","CABLE","TRUNK_FLEXION","Curl the torso gently without pulling with the arms."),
        exercise("core_side_plank","Side Plank","CORE","BODYWEIGHT","LATERAL_STABILITY","Keep the hips lifted and torso aligned."),
        exercise("core_bird_dog","Bird Dog","CORE","BODYWEIGHT","TRUNK_STABILITY","Reach opposite arm and leg while keeping the pelvis steady."),
        exercise("cardio_treadmill_walk","Treadmill Walk","CARDIO","TREADMILL","CARDIO","Walk at a pace that allows controlled breathing."),
        exercise("cardio_stationary_bike","Stationary Bike","CARDIO","BIKE","CARDIO","Pedal smoothly and adjust resistance to your fitness level."),
        exercise("cardio_elliptical","Elliptical Trainer","CARDIO","ELLIPTICAL","CARDIO","Use a steady stride and a comfortable resistance.")
    )

    suspend fun seedIfEmpty(dao: ExerciseCatalogDao) {
        if (dao.publishedCount() == 0) dao.insertAll(starterExercises)
    }
}
