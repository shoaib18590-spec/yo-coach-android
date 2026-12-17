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
        exercise("chest_cable_fly","Cable Chest Fly","CHEST","CABLE","HORIZONTAL_ADDUCTION","Bring the handles together in a smooth arc with a soft elbow bend.", instructions = """Stand between chest-height cable pulleys with one handle in each hand.
Step forward into a stable stance and keep a soft bend in your elbows.
Bring your hands together in a wide arc in front of your chest.
Open your arms slowly without forcing a deep stretch; keep shoulders comfortable."""),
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
        exercise("back_neutral_pulldown","Neutral-Grip Lat Pulldown","BACK","CABLE","VERTICAL_PULL","Pull the neutral handles down while keeping the torso steady.", instructions = """Sit at the pulldown station and secure your thighs beneath the pads.
Hold the neutral handles with arms extended and torso upright.
Pull the handles toward your upper chest by driving your elbows down.
Return slowly without shrugging or swinging your torso."""),
        exercise("back_seated_row","Seated Cable Row","BACK","CABLE","HORIZONTAL_PULL","Pull toward the torso without rocking or rounding the lower back.", secondaryMusclesJson = """["Biceps","Rear deltoids"]""", instructions = """Sit at the cable row station and place your feet on the footrests.
Grip the handle and sit upright with a slight forward lean.
Drive your elbows back and pull the handle toward your lower abdomen.
Squeeze your shoulder blades together at the end of the pull.
Extend your arms under control back to the starting position.
Repeat for the desired number of reps."""),
        exercise("back_chest_supported_row","Chest-Supported Row","BACK","MACHINE","HORIZONTAL_PULL","Pull the handles back while keeping the chest supported.", instructions = """Adjust the chest pad and sit with your chest supported and feet planted.
Grip the handles with arms extended.
Pull toward your ribs, keeping elbows close and squeezing your shoulder blades gently.
Extend your arms slowly while keeping your chest against the pad."""),
        exercise("back_one_arm_row","Single-Arm Dumbbell Row","BACK","DUMBBELL","HORIZONTAL_PULL","Brace on a bench and row the dumbbell toward the hip.","INTERMEDIATE", instructions = """Place one knee and hand on a bench for support.
Hold a dumbbell in the other hand with arm extended.
Pull the dumbbell up toward your hip, squeezing your shoulder blade.
Lower the dumbbell with control.
Repeat on both sides."""),
        exercise("back_assisted_pullup","Assisted Pull-Up","BACK","MACHINE","VERTICAL_PULL","Use assistance that allows smooth, controlled repetitions.","INTERMEDIATE", instructions = """Choose assistance that allows smooth, controlled repetitions.
Position your knees or feet on the machine support and grip the handles.
Pull upward until your chin approaches handle height without craning your neck.
Lower slowly to the starting position."""),
        exercise("back_face_pull","Face Pull","BACK","CABLE","HORIZONTAL_PULL","Pull the rope toward face level with elbows comfortably high.", instructions = """Set a rope attachment around upper-chest or face height and hold both ends.
Step back until the cable is taut, with arms extended.
Pull the rope toward your face, separating your hands and keeping shoulders down.
Return slowly without leaning backward."""),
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
        exercise("shoulder_reverse_pecdeck","Reverse Pec Deck","SHOULDERS","MACHINE","HORIZONTAL_ABDUCTION","Move the arms apart while keeping the chest supported.", instructions = """Adjust the seat so the handles are level with your shoulders.
Sit facing the machine with chest supported and elbows softly bent.
Move your arms outward until comfortably in line with your torso.
Return the handles slowly without shrugging."""),
        exercise("shoulder_front_raise","Dumbbell Front Raise","SHOULDERS","DUMBBELL","SHOULDER_FLEXION","Raise the dumbbells to a comfortable height without swinging.", instructions = """Stand with dumbbells at your sides, palms facing your thighs.
Raise one or both dumbbells forward to shoulder height.
Lower under control.
Repeat."""),
        exercise("arms_biceps_curl","Dumbbell Biceps Curl","ARMS","DUMBBELL","ELBOW_FLEXION","Curl without swinging the torso.", secondaryMusclesJson = """["Brachialis","Forearms"]""", instructions = """Stand tall holding dumbbells with palms facing forward.
Keep elbows close to your sides and wrists straight.
Curl toward your shoulders without swinging your torso.
Lower slowly until your arms are nearly straight."""),
        exercise("arms_hammer_curl","Dumbbell Hammer Curl","ARMS","DUMBBELL","ELBOW_FLEXION","Keep palms facing each other and curl smoothly.", instructions = """Stand holding dumbbells at your sides with palms facing each other.
Curl the weights up while keeping your palms facing inward.
Squeeze at the top, then lower under control.
Repeat."""),
        exercise("arms_cable_curl","Cable Biceps Curl","ARMS","CABLE","ELBOW_FLEXION","Keep elbows close to your sides as you curl.", instructions = """Attach a handle to a low pulley and stand facing the machine.
Keep feet stable, elbows close to your sides and upper arms still.
Curl the handle toward your shoulders.
Lower under control without letting the cable pull your shoulders forward."""),
        exercise("arms_preacher_curl","Preacher Curl Machine","ARMS","MACHINE","ELBOW_FLEXION","Keep upper arms supported and avoid forcing the bottom position.", instructions = """Sit at a preacher bench with your upper arms resting on the pad.
Hold an EZ-bar with an underhand grip.
Curl the bar up toward your shoulders.
Lower with control until arms are nearly straight.
Repeat."""),
        exercise("arms_triceps_pushdown","Cable Triceps Pushdown","ARMS","CABLE","ELBOW_EXTENSION","Extend the elbows while keeping upper arms close to your sides.", secondaryMusclesJson = """["Shoulders"]""", instructions = """Attach a bar or rope to a high pulley and face the machine.
Keep elbows tucked near your ribs.
Extend your elbows to bring the handle toward your thighs.
Bend your elbows slowly to return, keeping upper arms still."""),
        exercise("arms_overhead_extension","Overhead Cable Triceps Extension","ARMS","CABLE","ELBOW_EXTENSION","Extend the elbows overhead without flaring the ribs.", instructions = """Attach a rope to a high pulley and turn away from the machine.
Hold the rope behind your head with elbows bent and upper arms steady.
Straighten your elbows to extend your hands forward and upward.
Bend your elbows slowly without flaring your ribs."""),
        exercise("arms_triceps_dip","Assisted Triceps Dip","ARMS","MACHINE","ELBOW_EXTENSION","Use assistance and a comfortable shoulder depth.","INTERMEDIATE", instructions = """Select enough machine assistance for controlled repetitions.
Grip the handles and begin with elbows bent and shoulders comfortable.
Press down to straighten your arms without aggressively locking the elbows.
Bend your elbows slowly to return."""),
        exercise("legs_leg_press","Leg Press","LEGS","MACHINE","SQUAT","Lower until your hips remain supported, then press without locking the knees.", secondaryMusclesJson = """["Glutes","Hamstrings"]""", instructions = """Sit in the leg press machine with feet shoulder-width apart on the platform.
Release the safety catches and lower the platform by bending your knees.
Push the platform back up until legs are nearly straight.
Do not lock your knees at the top.
Repeat."""),
        exercise("legs_goblet_squat","Goblet Squat","LEGS","DUMBBELL","SQUAT","Sit between the hips while keeping the whole foot grounded.", instructions = """Hold a kettlebell at chest height with both hands.
Squat down keeping the weight close to your chest.
Drive back up.
Repeat."""),
        exercise("legs_box_squat","Box Squat","LEGS","BOX","SQUAT","Sit back to a stable box and stand with control.", instructions = """Stand in front of a stable box or bench with feet about shoulder-width apart.
Brace gently and push your hips back as you bend your knees.
Touch the box softly without dropping or relaxing completely.
Drive through your whole foot to stand; keep knees tracking with toes."""),
        exercise("legs_leg_extension","Leg Extension","LEGS","MACHINE","KNEE_EXTENSION","Extend the knees smoothly without snapping them straight.", instructions = """Sit in the leg extension machine with ankles behind the pad.
Extend your legs until they are straight.
Squeeze your quads at the top.
Lower with control.
Repeat."""),
        exercise("legs_hamstring_curl","Seated Hamstring Curl","LEGS","MACHINE","KNEE_FLEXION","Curl the pad down smoothly and return under control.", secondaryMusclesJson = """["Calves"]""", instructions = """Adjust the seat so your knees line up with the machine pivot.
Set the lower-leg pad just above your heels and secure the thigh restraint.
Start with legs extended comfortably, then bend your knees to pull the pad down.
Return slowly until your legs are extended again."""),
        exercise("legs_lying_curl","Lying Hamstring Curl","LEGS","MACHINE","KNEE_FLEXION","Curl the pad toward the body without lifting the hips.", instructions = """Lie face down with the pad just above your heels and hips resting on the bench.
Hold the handles and brace your abdomen gently.
Bend your knees to bring your heels toward your hips.
Lower slowly until your legs are straight, without lifting your pelvis."""),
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
        exercise("legs_hip_thrust","Hip Thrust","GLUTES","BARBELL","HIP_EXTENSION","Drive through the feet and finish with a controlled hip extension.","INTERMEDIATE", """["Hamstrings","Core stabilisers"]""", instructions = """Sit with your upper back supported against a stable bench and feet flat.
Position a padded barbell or suitable resistance across your hips.
Drive through your feet to lift your hips until torso and thighs align.
Avoid arching your lower back; lower under control."""),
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
        exercise("core_pallof_press","Pallof Press","CORE","CABLE","ANTI_ROTATION","Press the handle away while resisting rotation.", instructions = """Attach a handle at chest height and stand side-on to the cable machine.
Hold it at your chest, step away until the cable is taut and set your feet comfortably apart.
Press your hands straight forward while resisting torso rotation.
Return hands to your chest and repeat on the other side."""),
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
        exercise("core_bird_dog","Bird Dog","CORE","BODYWEIGHT","TRUNK_STABILITY","Reach opposite arm and leg while keeping the pelvis steady.", instructions = """Start on hands and knees with hands beneath shoulders and knees beneath hips.
Brace your abdomen and keep your back level.
Reach one arm forward while extending the opposite leg behind you.
Return without rotating your hips and alternate sides."""),
        exercise("cardio_treadmill_walk","Treadmill Walk","CARDIO","TREADMILL","CARDIO","Walk at a pace that allows controlled breathing.", instructions = """Stand on the side rails before starting the belt.
Choose a comfortable walking speed and an appropriate incline.
Step onto the belt and walk upright with relaxed shoulders.
Slow the belt before stepping off; use a pace that allows controlled breathing."""),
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
        exercise("chest_incline_machine","Incline Machine Chest Press","CHEST","MACHINE","INCLINE_PUSH","Press forward and slightly upward while keeping the shoulder blades supported.", instructions = """Adjust the seat so handles begin around upper-chest height.
Sit with your back supported and feet planted.
Press forward and slightly upward, stopping before elbows lock or shoulders feel uncomfortable.
Return slowly through a comfortable range."""),
        exercise("chest_cable_low_high","Low-to-High Cable Fly","CHEST","CABLE","HORIZONTAL_ADDUCTION","Bring the handles upward and together in a smooth arc without shrugging.", instructions = """Set both cable pulleys low and attach handles.
Stand between them with one foot slightly forward and a handle in each hand.
Sweep your hands upward and inward toward upper-chest height with elbows softly bent.
Return slowly without shrugging or swinging."""),
        exercise("back_straight_arm_pulldown","Straight-Arm Cable Pulldown","BACK","CABLE","SHOULDER_EXTENSION","Sweep the bar toward the thighs while keeping a soft bend in the elbows.", instructions = """Attach a straight bar or rope to a high pulley and face the machine.
Hold the handle with arms extended and elbows softly bent.
Brace your abdomen and sweep the handle down toward your thighs.
Return slowly without rocking your torso."""),
        exercise("back_back_extension","Back Extension","BACK","MACHINE","TRUNK_EXTENSION","Raise the torso until it is aligned with the legs; avoid overextending.", instructions = """Adjust the bench pad to sit just below your hip bones.
Cross your arms over your chest and hinge forward at the hips with a neutral spine.
Raise your torso until your body is aligned.
Avoid arching backward; move slowly and stop if you feel pain."""),
        exercise("shoulder_cable_rear_delt","Cable Rear-Delt Fly","SHOULDERS","CABLE","HORIZONTAL_ABDUCTION","Move the arms apart with light resistance and controlled shoulder motion.", instructions = """Set a cable around shoulder height and hold the handle with the far hand.
Stand side-on with arm crossing gently in front of your body.
Move your arm outward in a controlled arc to a comfortable shoulder-height position.
Return slowly and repeat on the other side."""),
        exercise("shoulder_y_raise","Incline Bench Y-Raise","SHOULDERS","DUMBBELL","SCAPULAR_UPWARD_ROTATION","Raise light dumbbells into a Y shape without shrugging excessively.", instructions = """Set an incline bench to a low angle and lie chest-down with light dumbbells.
Let your arms hang with thumbs facing upward.
Raise your arms diagonally into a Y shape without shrugging.
Lower slowly without swinging."""),
        exercise("arms_incline_curl","Incline Dumbbell Curl","ARMS","DUMBBELL","ELBOW_FLEXION","Keep the upper arms still and curl through a comfortable range.","INTERMEDIATE", instructions = """Set a bench to a comfortable incline and sit back with dumbbells.
Let your arms hang naturally with palms forward and shoulders relaxed.
Curl toward your shoulders while keeping upper arms still.
Lower slowly without rolling your shoulders forward."""),
        exercise("arms_rope_overhead_extension","Rope Overhead Triceps Extension","ARMS","CABLE","ELBOW_EXTENSION","Extend the elbows smoothly while keeping the upper arms steady.", instructions = """Attach a rope to a low pulley and face away from the machine.
Hold it behind your head with elbows bent and upper arms near your ears.
Straighten your elbows overhead while keeping ribs stacked over hips.
Bend your elbows slowly to return."""),
        exercise("legs_hip_abduction","Hip Abduction Machine","GLUTES","MACHINE","HIP_ABDUCTION","Move the knees outward with control and avoid bouncing.", instructions = """Sit with your back supported and pads against the outside of your thighs.
Choose a manageable resistance and sit upright.
Press your knees outward smoothly without bouncing.
Return slowly without letting the weights drop."""),
        exercise("legs_hip_adduction","Hip Adduction Machine","LEGS","MACHINE","HIP_ADDUCTION","Bring the legs together smoothly without forcing the range.", instructions = """Sit with your back supported and pads against the inside of your thighs.
Set a comfortable starting range with legs apart.
Bring your knees inward smoothly and pause briefly.
Return slowly without forcing a deep stretch."""),
        exercise("legs_glute_kickback","Cable Glute Kickback","GLUTES","CABLE","HIP_EXTENSION","Extend the hip without arching the lower back or rotating the pelvis.", instructions = """Attach an ankle strap to a low cable and secure it around one ankle.
Face the machine and hold the support lightly.
Move the strapped leg backward by extending your hip without arching your back.
Return slowly and repeat on both sides."""),
        exercise("legs_step_up","Dumbbell Step-Up","LEGS","DUMBBELL","SINGLE_LEG_SQUAT","Step onto a stable platform and drive through the working foot.","INTERMEDIATE", instructions = """Stand facing a stable step of a suitable height.
Place your whole lead foot on the platform.
Drive through that foot to stand on the platform, keeping the knee aligned with toes.
Step down slowly and complete the other side."""),
        exercise("legs_reverse_lunge","Reverse Lunge","LEGS","BODYWEIGHT","SINGLE_LEG_SQUAT","Step back and lower under control, using a comfortable stride.","INTERMEDIATE", instructions = """Stand tall with feet hip-width apart.
Step one foot backward and lower both knees within a comfortable range.
Keep the front foot flat and knee tracking with toes.
Push through the front foot to stand and alternate legs."""),
        exercise("legs_tibialis_raise","Tibialis Raise","LEGS","BODYWEIGHT","ANKLE_DORSIFLEXION","Lift the toes toward the shins while keeping the heels grounded.", instructions = """Stand with your back against a wall and feet slightly forward.
Keep heels on the floor and lift the fronts of your feet toward your shins.
Pause briefly at the top.
Lower toes slowly without rocking."""),
        exercise("legs_trap_bar_deadlift","Trap-Bar Deadlift","LEGS","BARBELL","HIP_HINGE","Brace, push through the floor and stand tall without leaning back.","INTERMEDIATE", instructions = """Stand inside the trap bar with feet hip-width apart.
Hinge at your hips and bend your knees to grip the handles with a neutral spine.
Brace and push through the floor to stand tall without leaning backward.
Lower by hinging at the hips and bending your knees under control."""),
        exercise("core_hanging_knee_raise","Hanging Knee Raise","CORE","PULL_UP_BAR","TRUNK_FLEXION","Raise the knees without swinging and lower them with control.","INTERMEDIATE", instructions = """Grip a stable pull-up bar or use a supported captain's-chair station.
Begin with your body still and shoulders controlled.
Bend your knees and raise them toward your torso without swinging.
Lower slowly to the starting position."""),
        exercise("core_cable_woodchop","Cable Wood Chop","CORE","CABLE","ROTATION","Rotate through the upper torso in a controlled range while keeping hips stable.", instructions = """Set a cable around shoulder height and stand side-on.
Hold the handle with both hands and step away until the cable is taut.
Rotate your upper torso smoothly to guide your hands diagonally across your body.
Return slowly and repeat on both sides."""),
        exercise("core_suitcase_carry","Suitcase Carry","CORE","DUMBBELL","LATERAL_STABILITY","Walk tall with one weight at your side, resisting leaning.", instructions = """Choose a manageable dumbbell or kettlebell and hold it in one hand.
Stand tall with shoulders level, ribs over hips and eyes forward.
Walk with steady steps without leaning toward or away from the weight.
Set the weight down safely and repeat on the other side."""),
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
        }, instructions = """Start with the treadmill belt stopped and stand on the side rails.
Choose a comfortable walking speed and begin with a modest incline.
Walk upright with a natural stride and relaxed shoulders.
Reduce the incline and slow the belt before stepping off.""")
    }
}
