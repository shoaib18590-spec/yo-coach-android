# Youth Exercise Safety Review Package

**Purpose:** Qualified professional review of the exercise catalogue and youth recommendation safeguards.  
**Prepared:** 20 December 2026  
**Engineering status:** Fail-closed technical restriction implemented; no exercise is approved for youth recommendation.  
**Professional approval:** NOT PROVIDED. This document is a review pack, not medical or exercise-science approval.

## 1. Decision required

Yo! Coach currently supports declared ages 14–17 with a parent/guardian review acknowledgement. The acknowledgement is self-attestation and does not verify guardian identity or consent.

The starter catalogue contains 66 exercise entries. The application previously allowed the automatic programme generator to select published exercises for under-18 profiles based on location and general difficulty. Difficulty labels are not evidence of youth suitability.

A fail-closed policy is now implemented:

- The youth recommendation allowlist is intentionally empty.
- Automatic programme generation for under-18 profiles returns a clear unavailable error until a qualified youth-exercise professional approves specific exercise IDs.
- Adult programme generation is unchanged.
- No exercise ID should be added to the youth allowlist by engineering judgement alone.
- This restriction does not represent professional approval and does not by itself certify every manually selected or user-entered workout as safe.

## 2. Professional review scope

The reviewer should assess every exercise individually and define the exact age/eligibility range and conditions for any approval.

For each candidate, review and record:

1. Age band and developmental considerations, including whether approval differs for early, middle and late adolescence.
2. Required supervision and coach/guardian qualifications.
3. Movement competency and prerequisite skills.
4. Technique cues, common faults and safe setup/exit.
5. Equipment fit, adjustment, stability and access requirements.
6. Appropriate intensity, effort limits, volume, frequency, rest and progression.
7. Suitable regressions and alternatives for limited experience or ability.
8. Injury, pain, medical-condition and contraindication warnings, including when to stop and seek qualified assessment.
9. Whether the exercise should be excluded entirely for the app's intended youth audience.
10. The exact approved catalogue ID, conditions, evidence/references, reviewer name/qualification and review date.

The professional should also review the automatic programme structure, session frequency, exercise combinations, weekly volume, progression logic, recovery messaging and the risk of unsupervised use. Review the complete instruction text and any demonstration imagery, not just the exercise name.

## 3. Catalogue inventory

The following inventory was extracted from the repository's `ExerciseCatalogSeeder.kt` at the preparation commit. Catalogue labels and equipment metadata are source data, not a safety classification. All entries remain NOT REVIEWED and NOT APPROVED for youth recommendation.

| Exercise ID | Catalogue name | Muscle group | Equipment | Movement pattern | Source difficulty | Youth decision |
|---|---|---|---|---|---|---|
| chest_machine_press | Machine Chest Press | CHEST | MACHINE | HORIZONTAL_PUSH | BEGINNER (default; verify source) | NOT REVIEWED |
| chest_db_bench | Dumbbell Bench Press | CHEST | DUMBBELL | HORIZONTAL_PUSH | INTERMEDIATE | NOT REVIEWED |
| chest_incline_db | Incline Dumbbell Press | CHEST | DUMBBELL | INCLINE_PUSH | INTERMEDIATE | NOT REVIEWED |
| chest_cable_fly | Cable Chest Fly | CHEST | CABLE | HORIZONTAL_ADDUCTION | BEGINNER (default; verify source) | NOT REVIEWED |
| chest_pec_deck | Pec Deck Fly | CHEST | MACHINE | HORIZONTAL_ADDUCTION | BEGINNER (default; verify source) | NOT REVIEWED |
| chest_push_up | Push-Up | CHEST | BODYWEIGHT | HORIZONTAL_PUSH | BEGINNER (default; verify source) | NOT REVIEWED |
| back_lat_pulldown | Lat Pulldown | BACK | CABLE | VERTICAL_PULL | BEGINNER (default; verify source) | NOT REVIEWED |
| back_neutral_pulldown | Neutral-Grip Lat Pulldown | BACK | CABLE | VERTICAL_PULL | BEGINNER (default; verify source) | NOT REVIEWED |
| back_seated_row | Seated Cable Row | BACK | CABLE | HORIZONTAL_PULL | BEGINNER (default; verify source) | NOT REVIEWED |
| back_chest_supported_row | Chest-Supported Row | BACK | MACHINE | HORIZONTAL_PULL | BEGINNER (default; verify source) | NOT REVIEWED |
| back_one_arm_row | Single-Arm Dumbbell Row | BACK | DUMBBELL | HORIZONTAL_PULL | INTERMEDIATE | NOT REVIEWED |
| back_assisted_pullup | Assisted Pull-Up | BACK | MACHINE | VERTICAL_PULL | INTERMEDIATE | NOT REVIEWED |
| back_face_pull | Face Pull | BACK | CABLE | HORIZONTAL_PULL | BEGINNER (default; verify source) | NOT REVIEWED |
| shoulder_machine_press | Machine Shoulder Press | SHOULDERS | MACHINE | VERTICAL_PUSH | BEGINNER (default; verify source) | NOT REVIEWED |
| shoulder_db_press | Seated Dumbbell Shoulder Press | SHOULDERS | DUMBBELL | VERTICAL_PUSH | INTERMEDIATE | NOT REVIEWED |
| shoulder_lateral_raise | Dumbbell Lateral Raise | SHOULDERS | DUMBBELL | ABDUCTION | BEGINNER (default; verify source) | NOT REVIEWED |
| shoulder_cable_lateral | Cable Lateral Raise | SHOULDERS | CABLE | ABDUCTION | BEGINNER (default; verify source) | NOT REVIEWED |
| shoulder_reverse_pecdeck | Reverse Pec Deck | SHOULDERS | MACHINE | HORIZONTAL_ABDUCTION | BEGINNER (default; verify source) | NOT REVIEWED |
| shoulder_front_raise | Dumbbell Front Raise | SHOULDERS | DUMBBELL | SHOULDER_FLEXION | BEGINNER (default; verify source) | NOT REVIEWED |
| arms_biceps_curl | Dumbbell Biceps Curl | ARMS | DUMBBELL | ELBOW_FLEXION | BEGINNER (default; verify source) | NOT REVIEWED |
| arms_hammer_curl | Dumbbell Hammer Curl | ARMS | DUMBBELL | ELBOW_FLEXION | BEGINNER (default; verify source) | NOT REVIEWED |
| arms_cable_curl | Cable Biceps Curl | ARMS | CABLE | ELBOW_FLEXION | BEGINNER (default; verify source) | NOT REVIEWED |
| arms_preacher_curl | Preacher Curl Machine | ARMS | MACHINE | ELBOW_FLEXION | BEGINNER (default; verify source) | NOT REVIEWED |
| arms_triceps_pushdown | Cable Triceps Pushdown | ARMS | CABLE | ELBOW_EXTENSION | BEGINNER (default; verify source) | NOT REVIEWED |
| arms_overhead_extension | Overhead Cable Triceps Extension | ARMS | CABLE | ELBOW_EXTENSION | BEGINNER (default; verify source) | NOT REVIEWED |
| arms_triceps_dip | Assisted Triceps Dip | ARMS | MACHINE | ELBOW_EXTENSION | INTERMEDIATE | NOT REVIEWED |
| legs_leg_press | Leg Press | LEGS | MACHINE | SQUAT | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_goblet_squat | Goblet Squat | LEGS | DUMBBELL | SQUAT | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_box_squat | Box Squat | LEGS | BOX | SQUAT | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_leg_extension | Leg Extension | LEGS | MACHINE | KNEE_EXTENSION | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_hamstring_curl | Seated Hamstring Curl | LEGS | MACHINE | KNEE_FLEXION | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_lying_curl | Lying Hamstring Curl | LEGS | MACHINE | KNEE_FLEXION | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_calf_raise | Standing Calf Raise | LEGS | MACHINE | ANKLE_PLANTARFLEXION | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_seated_calf | Seated Calf Raise | LEGS | MACHINE | ANKLE_PLANTARFLEXION | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_hip_thrust | Hip Thrust | GLUTES | BARBELL | HIP_EXTENSION | INTERMEDIATE | NOT REVIEWED |
| legs_glute_bridge | Glute Bridge | GLUTES | BODYWEIGHT | HIP_EXTENSION | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_romanian_deadlift | Dumbbell Romanian Deadlift | LEGS | DUMBBELL | HIP_HINGE | INTERMEDIATE | NOT REVIEWED |
| legs_split_squat | Split Squat | LEGS | BODYWEIGHT | SINGLE_LEG_SQUAT | INTERMEDIATE | NOT REVIEWED |
| core_plank | Forearm Plank | CORE | BODYWEIGHT | TRUNK_STABILITY | BEGINNER (default; verify source) | NOT REVIEWED |
| core_dead_bug | Dead Bug | CORE | BODYWEIGHT | TRUNK_STABILITY | BEGINNER (default; verify source) | NOT REVIEWED |
| core_pallof_press | Pallof Press | CORE | CABLE | ANTI_ROTATION | BEGINNER (default; verify source) | NOT REVIEWED |
| core_cable_crunch | Cable Crunch | CORE | CABLE | TRUNK_FLEXION | BEGINNER (default; verify source) | NOT REVIEWED |
| core_side_plank | Side Plank | CORE | BODYWEIGHT | LATERAL_STABILITY | BEGINNER (default; verify source) | NOT REVIEWED |
| core_bird_dog | Bird Dog | CORE | BODYWEIGHT | TRUNK_STABILITY | BEGINNER (default; verify source) | NOT REVIEWED |
| cardio_treadmill_walk | Treadmill Walk | CARDIO | TREADMILL | CARDIO | BEGINNER (default; verify source) | NOT REVIEWED |
| cardio_stationary_bike | Stationary Bike | CARDIO | BIKE | CARDIO | BEGINNER (default; verify source) | NOT REVIEWED |
| cardio_elliptical | Elliptical Trainer | CARDIO | ELLIPTICAL | CARDIO | BEGINNER (default; verify source) | NOT REVIEWED |
| chest_incline_machine | Incline Machine Chest Press | CHEST | MACHINE | INCLINE_PUSH | BEGINNER (default; verify source) | NOT REVIEWED |
| chest_cable_low_high | Low-to-High Cable Fly | CHEST | CABLE | HORIZONTAL_ADDUCTION | BEGINNER (default; verify source) | NOT REVIEWED |
| back_straight_arm_pulldown | Straight-Arm Cable Pulldown | BACK | CABLE | SHOULDER_EXTENSION | BEGINNER (default; verify source) | NOT REVIEWED |
| back_back_extension | Back Extension | BACK | MACHINE | TRUNK_EXTENSION | BEGINNER (default; verify source) | NOT REVIEWED |
| shoulder_cable_rear_delt | Cable Rear-Delt Fly | SHOULDERS | CABLE | HORIZONTAL_ABDUCTION | BEGINNER (default; verify source) | NOT REVIEWED |
| shoulder_y_raise | Incline Bench Y-Raise | SHOULDERS | DUMBBELL | SCAPULAR_UPWARD_ROTATION | BEGINNER (default; verify source) | NOT REVIEWED |
| arms_incline_curl | Incline Dumbbell Curl | ARMS | DUMBBELL | ELBOW_FLEXION | INTERMEDIATE | NOT REVIEWED |
| arms_rope_overhead_extension | Rope Overhead Triceps Extension | ARMS | CABLE | ELBOW_EXTENSION | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_hip_abduction | Hip Abduction Machine | GLUTES | MACHINE | HIP_ABDUCTION | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_hip_adduction | Hip Adduction Machine | LEGS | MACHINE | HIP_ADDUCTION | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_glute_kickback | Cable Glute Kickback | GLUTES | CABLE | HIP_EXTENSION | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_step_up | Dumbbell Step-Up | LEGS | DUMBBELL | SINGLE_LEG_SQUAT | INTERMEDIATE | NOT REVIEWED |
| legs_reverse_lunge | Reverse Lunge | LEGS | BODYWEIGHT | SINGLE_LEG_SQUAT | INTERMEDIATE | NOT REVIEWED |
| legs_tibialis_raise | Tibialis Raise | LEGS | BODYWEIGHT | ANKLE_DORSIFLEXION | BEGINNER (default; verify source) | NOT REVIEWED |
| legs_trap_bar_deadlift | Trap-Bar Deadlift | LEGS | BARBELL | HIP_HINGE | INTERMEDIATE | NOT REVIEWED |
| core_hanging_knee_raise | Hanging Knee Raise | CORE | PULL_UP_BAR | TRUNK_FLEXION | INTERMEDIATE | NOT REVIEWED |
| core_cable_woodchop | Cable Wood Chop | CORE | CABLE | ROTATION | BEGINNER (default; verify source) | NOT REVIEWED |
| core_suitcase_carry | Suitcase Carry | CORE | DUMBBELL | LATERAL_STABILITY | BEGINNER (default; verify source) | NOT REVIEWED |
| cardio_incline_walk | Incline Treadmill Walk | CARDIO | TREADMILL | CARDIO | BEGINNER (default; verify source) | NOT REVIEWED |

## 4. Required review record

For each exercise that a qualified reviewer approves, complete:

- Exercise ID:
- Approved age band:
- Approval conditions:
- Required supervision:
- Equipment/setup constraints:
- Technique prerequisites:
- Approved intensity/volume/frequency:
- Progression and regression limits:
- Stop conditions and referral guidance:
- Evidence/references:
- Reviewer name and professional qualification:
- Review date and next review date:

The engineering owner must then map the written approval to the exact stable exercise ID and add a regression test proving that only those approved IDs can be recommended to under-18 profiles. Any unlisted, renamed or newly added exercise must remain excluded by default.

## 5. Engineering control and verification

Implemented in this branch:

- `YouthExerciseSafetyPolicy` contains an intentionally empty allowlist.
- `ProgrammeAutoGenerator` filters youth candidates through that policy.
- When no approved youth exercise exists, generation fails closed with an explicit explanation rather than generating a plan from the adult catalogue.
- Adult programme generation continues to use the existing catalogue/location filters.
- Unit regression coverage asserts that youth generation is blocked while the allowlist is empty and adult generation remains functional.

Verification is pending until the full Android CI workflow passes on the final commit containing these changes. A passing build/test run verifies the software gate, not professional suitability.

## 6. Owner and professional actions

- [ ] App owner appoints a suitably qualified youth strength-and-conditioning / exercise professional.
- [ ] Reviewer assesses all catalogue entries and the complete programme-generation rules.
- [ ] Reviewer supplies signed/dated decisions and conditions.
- [ ] App owner decides whether the product continues to serve ages 14–17 and approves the safeguarding operating model.
- [ ] Engineering maps only expressly approved IDs into the allowlist and adds regression tests.
- [ ] Legal/safeguarding reviewer assesses the combined product, guardian involvement, age assurance and UK child privacy obligations.
- [ ] Repeat CI and record evidence after any allowlist change.

**Release rule:** Until these actions are complete, do not enable youth exercise auto-recommendations or describe the catalogue as youth-approved.


## Phase 11 whole-path safeguarding update — 20 December 2026

The youth allowlist remains empty. The final source audit found that earlier fail-closed behaviour covered automatic programme generation but not all manual entry points. A consolidated source repair now applies the same allowlist to exercise browsing, Train exercise selection, manual programme building, standalone workout creation, saved-programme start and set logging in an already-open workout. With no professionally approved exercise IDs, these workout paths are unavailable in under-18 mode. This is intentional fail-closed behaviour, not professional approval and not a permanent product design decision.

The new UI regression test and source changes have not yet been verified by CI. Do not add catalogue IDs to the allowlist until the qualified review package is completed and documented.
