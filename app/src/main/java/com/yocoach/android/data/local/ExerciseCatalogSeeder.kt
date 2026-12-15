package com.yocoach.android.data.local

import com.yocoach.android.data.local.dao.ExerciseCatalogDao
import com.yocoach.android.data.local.entity.ExerciseEntity

/** Curated text-only starter catalogue. Media remains empty until properly licensed assets are added. */
object ExerciseCatalogSeeder {
    private fun exercise(
        id: String, name: String, muscle: String, equipment: String,
        pattern: String, description: String, difficulty: String = "BEGINNER",
        secondaryMusclesJson: String = "[]",
        instructions: String = ""
    ) = ExerciseEntity(
        id = id, name = name, description = description,
        primaryMuscleGroup = muscle, secondaryMuscleGroupsJson = secondaryMusclesJson,
        equipment = equipment,
        movementPattern = pattern, difficulty = difficulty,
        safetyNotes = "Use a controlled range of motion. Stop if you feel sharp pain.",
        instructions = instructions,
        isPublished = true
    )

    private val starterExercises = listOf(
        exercise("chest_machine_press","Machine Chest Press","CHEST","MACHINE","HORIZONTAL_PUSH","Press the handles forward while keeping your shoulders comfortable.", secondaryMusclesJson = """["Triceps","Front deltoids"]""", instructions = """Sit in the machine with your back flat against the pad.
Grip the handles at chest level.
Push the handles forward until your arms are fully extended.
Slowly return to the starting position.
Repeat."""),
        exercise("chest_db_bench","Dumbbell Bench Press","CHEST","DUMBBELL","HORIZONTAL_PUSH","Lower the dumbbells under control and press without bouncing.","INTERMEDIATE", """["Triceps","Front deltoids"]""", instructions = """Lie on a flat bench holding a dumbbell in each hand at chest level.
Press the dumbbells up until your arms are fully extended.
Lower them slowly back to the start.
Repeat."""),
        exercise("chest_incline_db","Incline Dumbbell Press","CHEST","DUMBBELL","INCLINE_PUSH","Press from a shallow incline with wrists stacked over elbows.","INTERMEDIATE", instructions = """Set bench to 30-degree incline and sit back with dumbbells at shoulder level.
Press dumbbells up and together until arms are fully extended.
Lower dumbbells back to shoulder level with control.
Repeat."""),
        exercise("chest_cable_fly","Cable Chest Fly","CHEST","CABLE","HORIZONTAL_ADDUCTION","Bring the handles together in a smooth arc with a soft elbow bend."),
        exercise("chest_pec_deck","Pec Deck Fly","CHEST","MACHINE","HORIZONTAL_ADDUCTION","Bring the pads together without forcing a deep shoulder stretch.", instructions = """Sit in the pec deck machine and grip the handles with your arms out to the sides, elbows slightly bent.
Adjust the seat so the handles align with mid-chest height.
Squeeze the handles together in front of your chest.
Hold the contraction briefly at the center.
Return under control to the starting position.
Repeat for the desired number of reps."""),
        exercise("chest_push_up","Push-Up","CHEST","BODYWEIGHT","HORIZONTAL_PUSH","Keep your body in a straight line and lower with control.", instructions = """Start in a high plank position with hands shoulder-width apart.
Lower your body until your chest nearly touches the floor.
Push back up to the starting position.
Keep your body in a straight line throughout.
Repeat."""),
        exercise("back_lat_pulldown","Lat Pulldown","BACK","CABLE","VERTICAL_PULL","Pull the bar toward the upper chest without leaning excessively.", secondaryMusclesJson = """["Biceps","Rear deltoids"]""", instructions = """Sit at the lat pulldown machine with thighs secured under the pads.
Grip the wide bar with an overhand grip.
Pull the bar down to your upper chest, squeezing your lats.
Slowly return the bar to the starting position.
Repeat."""),
        exercise("back_neutral_pulldown","Neutral-Grip Lat Pulldown","BACK","CABLE","VERTICAL_PULL","Pull the neutral handles down while keeping the torso steady."),
        exercise("back_seated_row","Seated Cable Row","BACK","CABLE","HORIZONTAL_PULL","Pull toward the torso without rocking or rounding the lower back.", secondaryMusclesJson = """["Biceps","Rear deltoids"]""", instructions = """Sit at the cable row station and place your feet on the footrests.
Grip the handle and sit upright with a slight forward lean.
Drive your elbows back and pull the handle toward your lower abdomen.
Squeeze your shoulder blades together at the end of the pull.
Extend your arms under control back to the starting position.
Repeat for the desired number of reps."""),
        exercise("back_chest_supported_row","Chest-Supported Row","BACK","MACHINE","HORIZONTAL_PULL","Pull the handles back while keeping the chest supported."),
        exercise("back_one_arm_row","Single-Arm Dumbbell Row","BACK","DUMBBELL","HORIZONTAL_PULL","Brace on a bench and row the dumbbell toward the hip.","INTERMEDIATE", instructions = """Place one knee and hand on a bench for support.
Hold a dumbbell in the other hand with arm extended.
Pull the dumbbell up toward your hip, squeezing your shoulder blade.
Lower the dumbbell with control.
Repeat on both sides."""),
        exercise("back_assisted_pullup","Assisted Pull-Up","BACK","MACHINE","VERTICAL_PULL","Use assistance that allows smooth, controlled repetitions.","INTERMEDIATE"),
        exercise("back_face_pull","Face Pull","BACK","CABLE","HORIZONTAL_PULL","Pull the rope toward face level with elbows comfortably high."),
        exercise("shoulder_machine_press","Machine Shoulder Press","SHOULDERS","MACHINE","VERTICAL_PUSH","Press overhead within a comfortable shoulder range.", secondaryMusclesJson = """["Triceps","Upper chest"]""", instructions = """Sit in the machine with your back against the pad.
Grip the handles at shoulder level.
Press the handles overhead until arms are fully extended.
Lower with control to the starting position.
Repeat."""),
        exercise("shoulder_db_press","Seated Dumbbell Shoulder Press","SHOULDERS","DUMBBELL","VERTICAL_PUSH","Press overhead without arching the lower back.","INTERMEDIATE", instructions = """Sit on a bench with back support, holding dumbbells at shoulder height.
Press the dumbbells overhead until arms are fully extended.
Lower the dumbbells back to shoulder level.
Repeat."""),
        exercise("shoulder_lateral_raise","Dumbbell Lateral Raise","SHOULDERS","DUMBBELL","ABDUCTION","Raise the arms out to the sides without swinging.", secondaryMusclesJson = """["Upper trapezius"]""", instructions = """Stand holding dumbbells at your sides.
Raise the dumbbells out to the sides until arms are parallel to the floor.
Lower under control.
Repeat."""),
        exercise("shoulder_cable_lateral","Cable Lateral Raise","SHOULDERS","CABLE","ABDUCTION","Raise the cable arm out to the side with a controlled tempo.", instructions = """Stand sideways to a low pulley and grip the handle with the hand farther from the machine.
Keep a soft bend in the elbow and let the cable run across the front of your body.
Raise the arm out to the side until parallel to the floor.
Lower under control. Complete reps per side, then switch.
Maintain tension — do not let the weight rest at the bottom."""),
        exercise("shoulder_reverse_pecdeck","Reverse Pec Deck","SHOULDERS","MACHINE","HORIZONTAL_ABDUCTION","Move the arms apart while keeping the chest supported."),
        exercise("shoulder_front_raise","Dumbbell Front Raise","SHOULDERS","DUMBBELL","SHOULDER_FLEXION","Raise the dumbbells to a comfortable height without swinging.", instructions = """Stand with dumbbells at your sides, palms facing your thighs.
Raise one or both dumbbells forward to shoulder height.
Lower under control.
Repeat."""),
        exercise("arms_biceps_curl","Dumbbell Biceps Curl","ARMS","DUMBBELL","ELBOW_FLEXION","Curl without swinging the torso.", secondaryMusclesJson = """["Brachialis","Forearms"]"""),
        exercise("arms_hammer_curl","Dumbbell Hammer Curl","ARMS","DUMBBELL","ELBOW_FLEXION","Keep palms facing each other and curl smoothly.", instructions = """Stand holding dumbbells at your sides with palms facing each other.
Curl the weights up while keeping your palms facing inward.
Squeeze at the top, then lower under control.
Repeat."""),
        exercise("arms_cable_curl","Cable Biceps Curl","ARMS","CABLE","ELBOW_FLEXION","Keep elbows close to your sides as you curl."),
        exercise("arms_preacher_curl","Preacher Curl Machine","ARMS","MACHINE","ELBOW_FLEXION","Keep upper arms supported and avoid forcing the bottom position.", instructions = """Sit at a preacher bench with your upper arms resting on the pad.
Hold an EZ-bar with an underhand grip.
Curl the bar up toward your shoulders.
Lower with control until arms are nearly straight.
Repeat."""),
        exercise("arms_triceps_pushdown","Cable Triceps Pushdown","ARMS","CABLE","ELBOW_EXTENSION","Extend the elbows while keeping upper arms close to your sides.", secondaryMusclesJson = """["Shoulders"]"""),
        exercise("arms_overhead_extension","Overhead Cable Triceps Extension","ARMS","CABLE","ELBOW_EXTENSION","Extend the elbows overhead without flaring the ribs."),
        exercise("arms_triceps_dip","Assisted Triceps Dip","ARMS","MACHINE","ELBOW_EXTENSION","Use assistance and a comfortable shoulder depth.","INTERMEDIATE"),
        exercise("legs_leg_press","Leg Press","LEGS","MACHINE","SQUAT","Lower until your hips remain supported, then press without locking the knees.", secondaryMusclesJson = """["Glutes","Hamstrings"]""", instructions = """Sit in the leg press machine with feet shoulder-width apart on the platform.
Release the safety catches and lower the platform by bending your knees.
Push the platform back up until legs are nearly straight.
Do not lock your knees at the top.
Repeat."""),
        exercise("legs_goblet_squat","Goblet Squat","LEGS","DUMBBELL","SQUAT","Sit between the hips while keeping the whole foot grounded.", instructions = """Hold a kettlebell at chest height with both hands.
Squat down keeping the weight close to your chest.
Drive back up.
Repeat."""),
        exercise("legs_box_squat","Box Squat","LEGS","BODYWEIGHT","SQUAT","Sit back to a stable box and stand with control."),
        exercise("legs_leg_extension","Leg Extension","LEGS","MACHINE","KNEE_EXTENSION","Extend the knees smoothly without snapping them straight.", instructions = """Sit in the leg extension machine with ankles behind the pad.
Extend your legs until they are straight.
Squeeze your quads at the top.
Lower with control.
Repeat."""),
        exercise("legs_hamstring_curl","Seated Hamstring Curl","LEGS","MACHINE","KNEE_FLEXION","Curl the pad down smoothly and return under control.", secondaryMusclesJson = """["Calves"]"""),
        exercise("legs_lying_curl","Lying Hamstring Curl","LEGS","MACHINE","KNEE_FLEXION","Curl the pad toward the body without lifting the hips."),
        exercise("legs_calf_raise","Standing Calf Raise","LEGS","MACHINE","ANKLE_PLANTARFLEXION","Rise through the balls of the feet and lower slowly.", instructions = """Stand on the edge of a platform or calf raise machine.
Lower heels below the platform.
Push up onto your toes.
Lower slowly.
Repeat."""),
        exercise("legs_seated_calf","Seated Calf Raise","LEGS","MACHINE","ANKLE_PLANTARFLEXION","Lift and lower the heels through a comfortable range.", instructions = """Sit at a calf raise machine with the pads resting on your thighs.
Lower your heels as far as possible.
Raise up onto your toes.
Lower under control.
Repeat."""),
        exercise("legs_hip_thrust","Hip Thrust","GLUTES","BARBELL","HIP_EXTENSION","Drive through the feet and finish with a controlled hip extension.","INTERMEDIATE", """["Hamstrings","Core stabilisers"]"""),
        exercise("legs_glute_bridge","Glute Bridge","GLUTES","BODYWEIGHT","HIP_EXTENSION","Lift the hips while keeping the ribs down.", instructions = """Lie on your back with knees bent and feet flat on the floor.
Drive your hips up by squeezing your glutes.
Hold briefly at the top with hips fully extended.
Lower your hips back down with control.
Repeat."""),
        exercise("legs_romanian_deadlift","Dumbbell Romanian Deadlift","LEGS","DUMBBELL","HIP_HINGE","Hinge at the hips with a neutral spine and soft knees.","INTERMEDIATE", """["Glutes","Hamstrings","Back extensors"]""", instructions = """Stand holding dumbbells in front of your thighs with a soft knee bend.
Hinge at the hips and push your glutes back.
Lower the dumbbells along your legs until you feel a hamstring stretch.
Keep your back flat and shoulders pulled back.
Drive your hips forward to return to standing.
Repeat for the desired number of reps."""),
        exercise("legs_split_squat","Split Squat","LEGS","BODYWEIGHT","SINGLE_LEG_SQUAT","Lower under control while keeping balance and a comfortable stance.","INTERMEDIATE", instructions = """Stand in a split stance with one foot forward and one back.
Keep your torso upright and core braced.
Lower your hips straight down by bending both knees.
Stop when the back knee is just above the floor.
Drive through the front heel to return to the start.
Complete reps on one side, then switch."""),
        exercise("core_plank","Forearm Plank","CORE","BODYWEIGHT","TRUNK_STABILITY","Brace gently and keep the body aligned.", instructions = """Place your forearms on the floor with elbows under your shoulders.
Extend your legs back and rise onto your toes.
Keep your body in a straight line from head to heels.
Brace your core and squeeze your glutes.
Hold the position for the desired duration.
Lower your knees to exit the hold."""),
        exercise("core_dead_bug","Dead Bug","CORE","BODYWEIGHT","TRUNK_STABILITY","Move opposite arm and leg while keeping the lower back controlled.", instructions = """Lie on your back with arms extended toward the ceiling and knees at 90 degrees.
Lower your right arm and left leg toward the floor while keeping the lower back pressed down.
Return to start.
Repeat on the other side.
Alternate."""),
        exercise("core_pallof_press","Pallof Press","CORE","CABLE","ANTI_ROTATION","Press the handle away while resisting rotation."),
        exercise("core_cable_crunch","Cable Crunch","CORE","CABLE","TRUNK_FLEXION","Curl the torso gently without pulling with the arms.", instructions = """Kneel in front of a cable machine with a rope attachment at the top.
Hold the rope near your forehead with elbows bent.
Crunch down by flexing your spine and bringing your elbows to your thighs.
Squeeze your abs hard at the bottom.
Return to the start position and repeat."""),
        exercise("core_side_plank","Side Plank","CORE","BODYWEIGHT","LATERAL_STABILITY","Keep the hips lifted and torso aligned.", instructions = """Lie on your side with your forearm on the floor, elbow under your shoulder.
Lift your hips off the floor, forming a straight line from head to feet.
Hold the position, keeping your core tight.
Breathe steadily.
Repeat on both sides."""),
        exercise("core_bird_dog","Bird Dog","CORE","BODYWEIGHT","TRUNK_STABILITY","Reach opposite arm and leg while keeping the pelvis steady."),
        exercise("cardio_treadmill_walk","Treadmill Walk","CARDIO","TREADMILL","CARDIO","Walk at a pace that allows controlled breathing."),
        exercise("cardio_stationary_bike","Stationary Bike","CARDIO","BIKE","CARDIO","Pedal smoothly and adjust resistance to your fitness level.", instructions = """Set the saddle height so your knee stays slightly bent at the bottom of the pedal stroke, then sit down and place the balls of your feet on the pedals.
Take the handlebars with a relaxed grip and sit tall, with your back neutral and your shoulders down.
Push one pedal down and forward while the other rises, keeping the effort in your legs rather than pulling on the bars.
Keep pedalling in a smooth, even circle at a steady cadence, breathing in rhythm with the stroke.
Adjust the resistance to hold your target effort, and continue for the desired time or distance."""),
        exercise("cardio_elliptical","Elliptical Trainer","CARDIO","ELLIPTICAL","CARDIO","Use a steady stride and a comfortable resistance.", instructions = """Step onto the foot plates one at a time, holding the fixed centre post until you are steady, then take a moving handle in each hand.
Start the pedals turning forward, keeping your whole foot down on the plate rather than lifting your heel.
Push one handle away as the opposite foot travels forward, and pull the other back, so the arms and legs work in opposition.
Stand tall with your hips over the pedals and your core braced instead of hanging back on the handles.
Set the resistance and ramp so you can hold a smooth stride, and continue for the desired time or distance."""),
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
     * Idempotently refreshes curated catalogue metadata on every launch. Updates
     * existing rows in place so foreign-key references and historical exercise
     * snapshots remain stable while existing installs receive new instructions.
     */
    suspend fun seedCatalog(dao: ExerciseCatalogDao) {
        // Catalogue refreshes must not erase independently managed media references.
        val existingMediaIds = starterExercises.mapNotNull { exercise ->
            dao.getPublishedById(exercise.id)?.demonstrationMediaAssetId
                ?.let { assetId -> exercise.id to assetId }
        }.toMap()
        dao.upsertAll(starterExercises.map { exercise ->
            exercise.copy(
                demonstrationMediaAssetId =
                    existingMediaIds[exercise.id] ?: exercise.demonstrationMediaAssetId
            )
        })
    }
}
