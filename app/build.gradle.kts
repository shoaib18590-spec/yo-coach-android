import java.io.File
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import java.net.URL
import java.net.HttpURLConnection
import java.io.IOException
import java.security.MessageDigest
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

fun buildConfigString(environmentName: String): String {
    val escaped = System.getenv(environmentName).orEmpty()
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
    return "\"$escaped\""
}

fun buildConfigBoolean(environmentName: String): String =
    (System.getenv(environmentName)?.trim()?.equals("true", ignoreCase = true) == true).toString()

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.yocoach.android"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.yocoach.android"
        minSdk = 28
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0-trial2"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testInstrumentationRunnerArguments["clearPackageData"] = "true"
        buildConfigField("String", "FIREBASE_API_KEY", buildConfigString("YOCOACH_FIREBASE_API_KEY"))
        buildConfigField("String", "FIREBASE_APP_ID", buildConfigString("YOCOACH_FIREBASE_APP_ID"))
        buildConfigField("String", "FIREBASE_PROJECT_ID", buildConfigString("YOCOACH_FIREBASE_PROJECT_ID"))
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", buildConfigString("YOCOACH_GOOGLE_WEB_CLIENT_ID"))
        buildConfigField("String", "PRIVACY_POLICY_URL", buildConfigString("YOCOACH_PRIVACY_POLICY_URL"))
        buildConfigField("boolean", "EXTERNAL_AI_ENABLED", buildConfigBoolean("YOCOACH_EXTERNAL_AI_ENABLED"))
    }

    signingConfigs {
        create("release") {
            val storePath = System.getenv("YOCOACH_UPLOAD_STORE_FILE")
            if (!storePath.isNullOrBlank()) storeFile = file(storePath)
            storePassword = System.getenv("YOCOACH_UPLOAD_STORE_PASSWORD") ?: ""
            keyAlias = System.getenv("YOCOACH_UPLOAD_KEY_ALIAS") ?: ""
            keyPassword = System.getenv("YOCOACH_UPLOAD_KEY_PASSWORD") ?: ""
        }
    }

    buildTypes {
        release {
            // External AI remains disabled in every release variant until a separately
            // reviewed safety, privacy, age-assurance and Play-policy approval changes source.
            buildConfigField("boolean", "EXTERNAL_AI_ENABLED", "false")
            if (!System.getenv("YOCOACH_UPLOAD_STORE_FILE").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        // Isolate instrumentation cases from SharedPreferences and app-private files.
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
    }

    sourceSets.getByName("androidTest").assets.srcDir("$projectDir/schemas")
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}


// The model is bundled into the APK, so photo classification works offline at runtime.
// Download it at build time from a pinned upstream commit and verify the Git blob hashes.
fun verifiedGitBlobSha1(file: File): String {
    val digest = MessageDigest.getInstance("SHA-1")
    digest.update("blob ${file.length()}\u0000".toByteArray(Charsets.UTF_8))
    file.inputStream().buffered().use { input ->
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            digest.update(buffer, 0, count)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
}

val aiyAssetsDirectory = layout.buildDirectory.dir("generated/aiyFoodClassifierAssets")
android.sourceSets.getByName("main").assets.srcDir(aiyAssetsDirectory)

val prepareAiyFoodClassifierAssets by tasks.registering {
    val modelFile = aiyAssetsDirectory.map { it.file("food_model.tflite") }
    val labelsFile = aiyAssetsDirectory.map { it.file("food_labels.txt") }
    outputs.files(modelFile, labelsFile)

    doLast {
        val upstreamCommit = "0397ef084e90a7e28ed14381af902eb9a6178196"
        fun ensureAsset(file: File, path: String, expectedGitBlobSha1: String) {
            if (file.isFile && verifiedGitBlobSha1(file) == expectedGitBlobSha1) return
            file.parentFile.mkdirs()
            val temporary = File(file.parentFile, file.name + ".download")
            val url = URL("https://raw.githubusercontent.com/suryapamungkas/food-lens/$upstreamCommit/$path")
            url.openConnection().apply {
                connectTimeout = 30_000
                readTimeout = 120_000
            }.getInputStream().use { input ->
                temporary.outputStream().buffered().use { output -> input.copyTo(output) }
            }
            check(verifiedGitBlobSha1(temporary) == expectedGitBlobSha1) {
                "Downloaded AIY model asset failed its pinned Git blob integrity check: $path"
            }
            if (file.exists()) check(file.delete()) { "Could not replace stale model asset: $path" }
            check(temporary.renameTo(file)) { "Could not install model asset: $path" }
        }

        ensureAsset(
            modelFile.get().asFile,
            "assets/ml/food_model.tflite",
            "4566976bc5a919e1936aa8717823a116f199f84f"
        )
        ensureAsset(
            labelsFile.get().asFile,
            "assets/ml/labels.txt",
            "75d89849404c3dee398547eb1bcf32eff2c28d78"
        )
    }
}

// A compact, visually screened subset of CC0 exercise illustrations.
// The exact upstream commit and Git blob hashes are pinned for reproducible, offline runtime assets.
data class ExerciseMediaDownload(
    val sourcePath: String,
    val targetPath: String,
    val expectedGitBlobSha1: String
)

val exerciseMediaDirectory = layout.buildDirectory.dir("generated/exerciseMediaAssets")
android.sourceSets.getByName("main").assets.srcDir(exerciseMediaDirectory)

val exerciseMediaDownloads = listOf(
    ExerciseMediaDownload("images/chest-press-machine/start.webp", "exercise_media/media_machine_chest_press_start.webp", "4cfee4790c8f62251f339c405002d1752f67d6f6"),
    ExerciseMediaDownload("images/chest-press-machine/end.webp", "exercise_media/media_machine_chest_press_end.webp", "e5471fa8b8f4046f11b6884bafd14a54d9c3e51b"),
    // The source labels these positions in reverse for this movement; map the bent-elbow pose first.
    ExerciseMediaDownload("images/dumbbell-chest-press/end.webp", "exercise_media/media_dumbbell_bench_press_start.webp", "896da0a65fcb4e3db92b805554b5e39e0919e270"),
    ExerciseMediaDownload("images/dumbbell-chest-press/start.webp", "exercise_media/media_dumbbell_bench_press_end.webp", "5cf35ca3b21ff6aac79116ad400d1cde488412ad"),
    ExerciseMediaDownload("images/lat-pulldown/start.webp", "exercise_media/media_lat_pulldown_start.webp", "5e403cb3ed257decf1b87cbc1716525d299d4031"),
    ExerciseMediaDownload("images/lat-pulldown/end.webp", "exercise_media/media_lat_pulldown_end.webp", "51f25aa48265da23742aa21c69b7113785241ca2"),
    ExerciseMediaDownload("images/seated-cable-row/start.webp", "exercise_media/media_seated_cable_row_start.webp", "6b862b19ae28cce107f879a10c8fa307c4aabe1a"),
    ExerciseMediaDownload("images/seated-cable-row/end.webp", "exercise_media/media_seated_cable_row_end.webp", "9a24d60a1e324484cadcf5e490a1ff09265c4e9f"),
    ExerciseMediaDownload("images/shoulder-press-machine/start.webp", "exercise_media/media_machine_shoulder_press_start.webp", "34889796750192b5f156051e9a8686c25290f12f"),
    ExerciseMediaDownload("images/shoulder-press-machine/end.webp", "exercise_media/media_machine_shoulder_press_end.webp", "91813607e9155481406147d9f4971eaee19c13b4"),
    ExerciseMediaDownload("images/cable-lateral-raise/start.webp", "exercise_media/media_cable_lateral_raise_start.webp", "2bc04efff07f5ba0919e9e363a9f8177feae8fed"),
    ExerciseMediaDownload("images/cable-lateral-raise/end.webp", "exercise_media/media_cable_lateral_raise_end.webp", "39b7cd022e8ebbbc9e09e22e70f82679db78ee34"),
    ExerciseMediaDownload("images/reverse-pec-deck/start.webp", "exercise_media/media_reverse_pec_deck_start.webp", "32e54546640cae595333d4a77e9572750f056177"),
    ExerciseMediaDownload("images/reverse-pec-deck/end.webp", "exercise_media/media_reverse_pec_deck_end.webp", "451107205924e07831b7512d087a66448ba786c4"),
    // The source labels the leg-press positions in reverse; map bent knees to start.
    ExerciseMediaDownload("images/leg-press/end.webp", "exercise_media/media_leg_press_start.webp", "de75dcf399bf41a3026821c8c245b8902349ec83"),
    ExerciseMediaDownload("images/leg-press/start.webp", "exercise_media/media_leg_press_end.webp", "be0ec9c6d2dc3a02633dde96184f0c1121e260d5"),
    ExerciseMediaDownload("images/hip-thrusts/start.webp", "exercise_media/media_hip_thrust_start.webp", "bb2f9af628cb565134f4f59ede20d48ad8b42189"),
    ExerciseMediaDownload("images/hip-thrusts/end.webp", "exercise_media/media_hip_thrust_end.webp", "276a0a4ad9e881a0d291a1cd416c378d9e3f9b06"),
    ExerciseMediaDownload("images/pallof-press/start.webp", "exercise_media/media_pallof_press_start.webp", "c6bbe1bcaf71d38de78b9586f849fb9941b33ccf"),
    ExerciseMediaDownload("images/pallof-press/end.webp", "exercise_media/media_pallof_press_end.webp", "67f1e99f61a38ecca71d3fe63c937eadc6a42e2d"),
    ExerciseMediaDownload("images/dead-bug/start.webp", "exercise_media/media_dead_bug_start.webp", "7f99c191cfa3ca810f51e2243d097d5d63db838b"),
    ExerciseMediaDownload("images/dead-bug/end.webp", "exercise_media/media_dead_bug_end.webp", "e267db45430f48808b940e14c9852d6e1f498e20"),
    ExerciseMediaDownload("images/plank/hold.webp", "exercise_media/media_forearm_plank_start.webp", "4c23e0a154f41116dd7494a657f7c6b9c59f4409"),
    ExerciseMediaDownload("images/stationary-bike/hold.webp", "exercise_media/media_stationary_bike_start.webp", "a6609f43ec9fcc8bc20037ac3ca53722d5278f5a"),
    // The source labels calf-raise positions in reverse; map heels lowered to start.
    ExerciseMediaDownload("images/calf-raises/end.webp", "exercise_media/media_standing_calf_raise_start.webp", "f029b04f27c55e0d38bf863687b8cdabb3724457"),
    ExerciseMediaDownload("images/calf-raises/start.webp", "exercise_media/media_standing_calf_raise_end.webp", "99dcf8c31f3c717d5e802b4c11f9e2bf93484c11"),
    // Additional visually screened CC0 illustrations; source blobs are pinned for reproducible builds.
    ExerciseMediaDownload("images/incline-dumbbell-press/start.webp", "exercise_media/media_chest_incline_db_start.webp", "8f2f0dc7fedfc5b5d30804cb756b5e61e3d9a4ae"),
    ExerciseMediaDownload("images/incline-dumbbell-press/end.webp", "exercise_media/media_chest_incline_db_end.webp", "9cb46928023fc462dddcce82b0cc84a825ba1943"),
    ExerciseMediaDownload("images/push-up/start.webp", "exercise_media/media_chest_push_up_start.webp", "db2d24b074410fa001a9dd774ab84704081a1b07"),
    ExerciseMediaDownload("images/push-up/end.webp", "exercise_media/media_chest_push_up_end.webp", "5d3a2259535e01076f3f585375c1d75f239f3709"),
    ExerciseMediaDownload("images/assisted-pull-up/start.webp", "exercise_media/media_back_assisted_pullup_start.webp", "addf7d10676b4e143edb8ed39199704836afeeb7"),
    ExerciseMediaDownload("images/assisted-pull-up/end.webp", "exercise_media/media_back_assisted_pullup_end.webp", "396973e1067f9dedd85996f5b1f15d5f0105afe2"),
    ExerciseMediaDownload("images/face-pulls/start.webp", "exercise_media/media_back_face_pull_start.webp", "e00ecfaf7680f1e173c6399f4b63f8c8d0b43969"),
    ExerciseMediaDownload("images/face-pulls/end.webp", "exercise_media/media_back_face_pull_end.webp", "d70de9e0f403cc797f7e2525b0a8b3f8af371b18"),
    ExerciseMediaDownload("images/dumbbell-shoulder-press/start.webp", "exercise_media/media_shoulder_db_press_start.webp", "6d6f0073a339d3eaee235fd7f55ff59aceaa5b15"),
    ExerciseMediaDownload("images/dumbbell-shoulder-press/end.webp", "exercise_media/media_shoulder_db_press_end.webp", "071229be7a80db6fdb951e5cd716828956381f07"),
    ExerciseMediaDownload("images/lateral-raises/start.webp", "exercise_media/media_shoulder_lateral_raise_start.webp", "e02326ccb6b5c9db41f30ae5ac7ea40c9dfa7727"),
    ExerciseMediaDownload("images/lateral-raises/end.webp", "exercise_media/media_shoulder_lateral_raise_end.webp", "9807eb96aa51cbbc8d757e18165a50888f5affce"),
    ExerciseMediaDownload("images/front-raises/start.webp", "exercise_media/media_shoulder_front_raise_start.webp", "752827abb243003909fae220fc6c494daa122bc0"),
    ExerciseMediaDownload("images/front-raises/end.webp", "exercise_media/media_shoulder_front_raise_end.webp", "50170f0f2be60cf3723f19f891faddb564122fcf"),
    ExerciseMediaDownload("images/biceps-curl/start.webp", "exercise_media/media_arms_biceps_curl_start.webp", "7ad9c90db04587b5c1b09b71ed1a8e8267ef2b06"),
    ExerciseMediaDownload("images/biceps-curl/end.webp", "exercise_media/media_arms_biceps_curl_end.webp", "e15a58ccef2f78e4daa1804cc4c27988a50f9c85"),
    ExerciseMediaDownload("images/hammer-curls/start.webp", "exercise_media/media_arms_hammer_curl_start.webp", "77cc575f9c42f5294f7900ba9df6d3abbf3676ea"),
    ExerciseMediaDownload("images/hammer-curls/end.webp", "exercise_media/media_arms_hammer_curl_end.webp", "b1cc5741c5287dc151bc7f2f2926d3fbe1d24d3e"),
    ExerciseMediaDownload("images/preacher-curl/start.webp", "exercise_media/media_arms_preacher_curl_start.webp", "ae9cd5db87b788c4b19eb855f0c541674fb8f3f6"),
    ExerciseMediaDownload("images/preacher-curl/end.webp", "exercise_media/media_arms_preacher_curl_end.webp", "644752d6118bd8cef1c6a9d9d8941664031f00e4"),
    ExerciseMediaDownload("images/box-squat/start.webp", "exercise_media/media_legs_box_squat_start.webp", "9dcf715ee1908f203d52230f4eda0840928fc9cd"),
    ExerciseMediaDownload("images/box-squat/end.webp", "exercise_media/media_legs_box_squat_end.webp", "387a79bdb9ca59a0a6c7c834e0bf8dc32526fe69"),
    ExerciseMediaDownload("images/leg-extension/start.webp", "exercise_media/media_legs_leg_extension_start.webp", "d0cbbc7e512204fb273699ca1c915185cc1d8cb8"),
    ExerciseMediaDownload("images/leg-extension/end.webp", "exercise_media/media_legs_leg_extension_end.webp", "068496e48db447af6e5aa8dda242735511662061"),
    ExerciseMediaDownload("images/seated-calf-raise/start.webp", "exercise_media/media_legs_seated_calf_start.webp", "d3dda5c170fa7af836083e28e731a0f9129abdfd"),
    ExerciseMediaDownload("images/seated-calf-raise/end.webp", "exercise_media/media_legs_seated_calf_end.webp", "031afc6e35be11e48c49a400d2c75274457e37b5"),
    ExerciseMediaDownload("images/dumbbell-romanian-deadlift/start.webp", "exercise_media/media_legs_romanian_deadlift_start.webp", "cb751a10e058d1349dbd954a6e66563305feb36e"),
    ExerciseMediaDownload("images/dumbbell-romanian-deadlift/end.webp", "exercise_media/media_legs_romanian_deadlift_end.webp", "7eedf4279bc49d6a99aa498b68697883b97ed9bd"),
    ExerciseMediaDownload("images/side-plank/hold.webp", "exercise_media/media_core_side_plank_start.webp", "056684cb8a31e4f8c455455598edfb6e08466dde"),
    ExerciseMediaDownload("images/cable-crunch/start.webp", "exercise_media/media_core_cable_crunch_start.webp", "c2ae971bffc5832b581a78c0bf06aeff21e661f0"),
    ExerciseMediaDownload("images/cable-crunch/end.webp", "exercise_media/media_core_cable_crunch_end.webp", "80702e917c692dad07c975755438e9f3c5fe7a24"),
    ExerciseMediaDownload("images/bird-dog/start.webp", "exercise_media/media_core_bird_dog_start.webp", "0a1a952d63ff2d3acafb33538127a46a04f7543a"),
    ExerciseMediaDownload("images/bird-dog/end.webp", "exercise_media/media_core_bird_dog_end.webp", "400ffa4bf3522e3387ef76ae6f05febe9455d5df"),
    ExerciseMediaDownload("images/treadmill-incline-walk/hold.webp", "exercise_media/media_cardio_treadmill_walk_start.webp", "4fc27de1c9ec47d981fe6a7700debb8b8211cd82"),
    ExerciseMediaDownload("images/back-extensions/start.webp", "exercise_media/media_back_back_extension_start.webp", "369bbc5aa82524a6021a209e13f69a95dbb93cb4"),
    ExerciseMediaDownload("images/back-extensions/end.webp", "exercise_media/media_back_back_extension_end.webp", "a79c6137d7cdca0df87e8540965e75ffe7fb2424"),
    ExerciseMediaDownload("images/incline-dumbbell-curl/start.webp", "exercise_media/media_arms_incline_curl_start.webp", "3d8ae32afefcf312c2d85c58c1c5958a169d7e57"),
    ExerciseMediaDownload("images/incline-dumbbell-curl/end.webp", "exercise_media/media_arms_incline_curl_end.webp", "ea59bfc2c33fd02fa001e21b47fa506e5b78be80"),
    ExerciseMediaDownload("images/hip-abduction-machine/start.webp", "exercise_media/media_legs_hip_abduction_start.webp", "5ff66471bf2f72451ad7b9dce379cdf82aff0dca"),
    ExerciseMediaDownload("images/hip-abduction-machine/end.webp", "exercise_media/media_legs_hip_abduction_end.webp", "87f5e639c434ad9c519a9e508e8535bf098c5c9c"),
    ExerciseMediaDownload("images/hip-adduction-machine/start.webp", "exercise_media/media_legs_hip_adduction_start.webp", "fe65d36e076388b82d7e27792014f7ff1f27a7b8"),
    ExerciseMediaDownload("images/hip-adduction-machine/end.webp", "exercise_media/media_legs_hip_adduction_end.webp", "201402fe86d079bab8222562d870a9227fdc049f"),
    ExerciseMediaDownload("images/cable-kickback/start.webp", "exercise_media/media_legs_glute_kickback_start.webp", "a80458f17e9df64bc463e4677996a346bb8ef1d1"),
    ExerciseMediaDownload("images/cable-kickback/end.webp", "exercise_media/media_legs_glute_kickback_end.webp", "e6245e007e1e4ffedf9a3028a5cdd7661aa84bd7"),
    ExerciseMediaDownload("images/dumbbell-step-up/start.webp", "exercise_media/media_legs_step_up_start.webp", "4d812ee835807bbf494e2f6d7472926030cbbc93"),
    ExerciseMediaDownload("images/dumbbell-step-up/end.webp", "exercise_media/media_legs_step_up_end.webp", "b554ab04b17a3d52472ba1f6aa78fa2aca2199b6"),
    ExerciseMediaDownload("images/reverse-lunge/start.webp", "exercise_media/media_legs_reverse_lunge_start.webp", "3979c15db94a4de20b6354feb47c0ae0ab20f6e7"),
    ExerciseMediaDownload("images/reverse-lunge/end.webp", "exercise_media/media_legs_reverse_lunge_end.webp", "3e0f2552e26b989ef1847e0bb3d5a9bbc3a9e6cd"),
    ExerciseMediaDownload("images/trap-bar-deadlift/start.webp", "exercise_media/media_legs_trap_bar_deadlift_start.webp", "c84f18472d1a107385772a7c8044c137b606eb4b"),
    ExerciseMediaDownload("images/trap-bar-deadlift/end.webp", "exercise_media/media_legs_trap_bar_deadlift_end.webp", "9aae4f0a1716f3ed4b0f028024ccf338a74a42be"),
    ExerciseMediaDownload("images/hanging-knee-raise/start.webp", "exercise_media/media_core_hanging_knee_raise_start.webp", "ed9d2b70084d2905735bc105f34a0b4d69b96dd4"),
    ExerciseMediaDownload("images/hanging-knee-raise/end.webp", "exercise_media/media_core_hanging_knee_raise_end.webp", "7afbba677100c7c9df1cd40f1f3074adb160488d"),
    ExerciseMediaDownload("images/wall-tibialis-raise/start.webp", "exercise_media/media_legs_tibialis_raise_start.webp", "bbf10a413fdad27310431704d63d07f9cc792d76"),
    ExerciseMediaDownload("images/wall-tibialis-raise/end.webp", "exercise_media/media_legs_tibialis_raise_end.webp", "9d03398f5cb5dfafa70f04ab2a5c8db613c67061"),
    ExerciseMediaDownload("images/glute-bridge/start.webp", "exercise_media/media_legs_glute_bridge_start.webp", "f6945e706c2bcd39f16bc09b494a8b97e9f7e4dc"),
    ExerciseMediaDownload("images/glute-bridge/end.webp", "exercise_media/media_legs_glute_bridge_end.webp", "30dcffc016657ae67cd6018047a54cf5e80e1402"),
    ExerciseMediaDownload("images/goblet-squat/start.webp", "exercise_media/media_legs_goblet_squat_start.webp", "f4b43abb8cafd94a40fe376be73793b5aee3633d"),
    ExerciseMediaDownload("images/goblet-squat/end.webp", "exercise_media/media_legs_goblet_squat_end.webp", "2157a49066cba758c400905e175d609012247697"),
    ExerciseMediaDownload("images/cable-fly-low-to-high/start.webp", "exercise_media/media_chest_cable_low_high_start.webp", "7a7276426a4aea408e71efbae6d257dd8ac501be"),
    ExerciseMediaDownload("images/cable-fly-low-to-high/end.webp", "exercise_media/media_chest_cable_low_high_end.webp", "0d5d4505acdbd100077a6be61572521468a40716"),
    ExerciseMediaDownload("images/straight-arm-pulldown/start.webp", "exercise_media/media_back_straight_arm_pulldown_start.webp", "b87e6b249286af9c49a3a489adbfabc12284c69a"),
    ExerciseMediaDownload("images/straight-arm-pulldown/end.webp", "exercise_media/media_back_straight_arm_pulldown_end.webp", "9a3ad8ed7be0b395f7f6c787876d9fe799bb36e4"),
    ExerciseMediaDownload("images/cable-fly-high-to-low/start.webp", "exercise_media/media_chest_cable_fly_start.webp", "5870927411eda8f1aa74cc9321f84f212f4ffd72"),
    ExerciseMediaDownload("images/cable-fly-high-to-low/end.webp", "exercise_media/media_chest_cable_fly_end.webp", "4f3bcf9a7decea43a24b223c26fb8fc2d2fa2f35"),
    ExerciseMediaDownload("images/assisted-dip-machine/start.webp", "exercise_media/media_arms_triceps_dip_start.webp", "69bec9e90fb41107e3d350c372efc8e94e4a779d"),
    ExerciseMediaDownload("images/assisted-dip-machine/end.webp", "exercise_media/media_arms_triceps_dip_end.webp", "dddae63e9a0d954ad4c6d045601f3aa2710ce1fd"),
    ExerciseMediaDownload("images/pec-deck/start.webp", "exercise_media/media_chest_pec_deck_start.webp", "7755854fb72f5ade04ee4b4e7a5b30236a46adb9"),
    ExerciseMediaDownload("images/pec-deck/end.webp", "exercise_media/media_chest_pec_deck_end.webp", "ff7edb52b5813438e8c687533a6d8fa3340cfc62"),
    ExerciseMediaDownload("images/dumbbell-row/start.webp", "exercise_media/media_back_one_arm_row_start.webp", "38b94b0914f5d438a378da88eecefe08228dca85"),
    ExerciseMediaDownload("images/dumbbell-row/end.webp", "exercise_media/media_back_one_arm_row_end.webp", "8c36fa3fe371e37389079a1f3b494847b4889abb"),
    ExerciseMediaDownload("images/chest-supported-dumbbell-row/start.webp", "exercise_media/media_back_chest_supported_row_start.webp", "dc28dcc96a92761be0f01d87cfd75bd0097ac1e7"),
    ExerciseMediaDownload("images/chest-supported-dumbbell-row/end.webp", "exercise_media/media_back_chest_supported_row_end.webp", "74217657f446e335828cc7ac59abd2e19c834614"),
    ExerciseMediaDownload("images/seated-leg-curl/start.webp", "exercise_media/media_legs_hamstring_curl_start.webp", "9deb68e35f3c2cb14e1409d761f71281ccb4ab67"),
    ExerciseMediaDownload("images/seated-leg-curl/end.webp", "exercise_media/media_legs_hamstring_curl_end.webp", "ed8efa0a0d72440c293268ce81dbefbd78c04f07"),
    ExerciseMediaDownload("images/leg-curl/start.webp", "exercise_media/media_legs_lying_curl_start.webp", "00b9781e53c715e9180106facc223644f24f919e"),
    ExerciseMediaDownload("images/leg-curl/end.webp", "exercise_media/media_legs_lying_curl_end.webp", "d52199b96d3b326050bee26fdc044dc45e94baee"),
    ExerciseMediaDownload("images/close-grip-lat-pulldown/start.webp", "exercise_media/media_back_neutral_pulldown_start.webp", "a10b23ec4975f43cfe9e76a99f8cee2b79c9fa7d"),
    ExerciseMediaDownload("images/close-grip-lat-pulldown/end.webp", "exercise_media/media_back_neutral_pulldown_end.webp", "5ca18211d3f9b5405318a2c1561f7b8fd8518716"),
    ExerciseMediaDownload("images/cable-woodchopper/start.webp", "exercise_media/media_core_cable_woodchop_start.webp", "ecc9814164b899b9f59832716cf90ea62a92ccf6"),
    ExerciseMediaDownload("images/cable-woodchopper/end.webp", "exercise_media/media_core_cable_woodchop_end.webp", "aa21b549e362e7688905f2abb610761f66780543"),
    ExerciseMediaDownload("images/cable-curl/start.webp", "exercise_media/media_arms_cable_curl_start.webp", "df0ec859b06e7ab90680b171ff5103d19a26ce87"),
    ExerciseMediaDownload("images/cable-curl/end.webp", "exercise_media/media_arms_cable_curl_end.webp", "dee1ec460418d3ac046b7653e5370e517c4078e1"),
    ExerciseMediaDownload("images/cable-overhead-triceps-extension/start.webp", "exercise_media/media_arms_overhead_extension_start.webp", "26f2b6a7e6a9a32007fa5eea2686a3b3cfa97a52"),
    ExerciseMediaDownload("images/cable-overhead-triceps-extension/end.webp", "exercise_media/media_arms_overhead_extension_end.webp", "d1e7174412a7c49d0f31d3c4ba48cede368f3b73"),
    ExerciseMediaDownload("images/tricep-pushdowns/start.webp", "exercise_media/media_arms_triceps_pushdown_start.webp", "f550e93d27268f90bca55e258f83d06a93dc77b1"),
    ExerciseMediaDownload("images/tricep-pushdowns/end.webp", "exercise_media/media_arms_triceps_pushdown_end.webp", "9fd2e3eeaae3db6c31c44683f15d451694e747e8"),
    ExerciseMediaDownload("images/plate-loaded-incline-chest-press/start.webp", "exercise_media/media_chest_incline_machine_start.webp", "cc05d297180d21536e424277f41e06abd2b8913d"),
    ExerciseMediaDownload("images/plate-loaded-incline-chest-press/end.webp", "exercise_media/media_chest_incline_machine_end.webp", "a66a9b63e3018e5237f0d7483951f13f43979a2d"),
    ExerciseMediaDownload("images/elliptical/start.webp", "exercise_media/media_cardio_elliptical_start.webp", "07db93b1d737b0072fc0fc02978b7b2885c4c504"),
    ExerciseMediaDownload("images/elliptical/end.webp", "exercise_media/media_cardio_elliptical_end.webp", "6c1316bd591b243303e75d013bec509d49741eeb")
)

val prepareExerciseMediaAssets by tasks.registering {
    outputs.dir(exerciseMediaDirectory)
    doLast {
        val upstreamCommit = "2786aefa4b36a08faeca8114e0d1eb0af3ef6732"
        val root = exerciseMediaDirectory.get().asFile
        exerciseMediaDownloads.forEach { asset ->
            val output = File(root, asset.targetPath)
            if (output.isFile && verifiedGitBlobSha1(output) == asset.expectedGitBlobSha1) return@forEach
            output.parentFile.mkdirs()
            val temporary = File(output.parentFile, output.name + ".download")
            val url = URL("https://raw.githubusercontent.com/MarvinNazari/exercise-images/$upstreamCommit/${asset.sourcePath}")
            url.openConnection().apply {
                connectTimeout = 30_000
                readTimeout = 120_000
            }.getInputStream().use { input ->
                temporary.outputStream().buffered().use { destination -> input.copyTo(destination) }
            }
            check(verifiedGitBlobSha1(temporary) == asset.expectedGitBlobSha1) {
                "Exercise illustration failed its pinned Git blob integrity check: ${asset.sourcePath}"
            }
            if (output.exists()) check(output.delete()) { "Could not replace stale exercise image: ${asset.targetPath}" }
            check(temporary.renameTo(output)) { "Could not install exercise image: ${asset.targetPath}" }
        }
    }
}

// Meal suggestion photographs are bundled for offline use. Original Commons files are
// SHA-1 pinned, then resized at build time to keep the installed app lightweight.
data class MealPhotoDownload(
    val sourceUrl: String,
    val targetPath: String,
    val expectedSha1: String
)

fun rawSha1(file: File): String {
    val digest = MessageDigest.getInstance("SHA-1")
    file.inputStream().buffered().use { input ->
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            digest.update(buffer, 0, count)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
}

val mealPhotoDirectory = layout.buildDirectory.dir("generated/mealSuggestionPhotoAssets")
val mealPhotoHashDirectory = layout.buildDirectory.dir("generated/mealPhotoSourceHashes")
android.sourceSets.getByName("main").assets.srcDir(mealPhotoDirectory)

val mealPhotoDownloads = listOf(
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/f/f0/Chicken_Karahi.JPG",
        "meal_photos/chicken_karahi.jpg",
        "f2743a9cee89f5c6ded170cc9e85364ee6856124"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/9/90/Chicken_Shawarma.jpg",
        "meal_photos/chicken_shawarma.jpg",
        "bf8bcfc3008dcab3de6ef558daa1a486da2120ad"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/5/57/Seekh_Kebabs.jpg",
        "meal_photos/seekh_kebabs.jpg",
        "d55d95f6384c326e5edc5948530a61b1c5017be0"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/b/bd/Lamb_Curry_Pot.JPG",
        "meal_photos/lamb_curry.jpg",
        "984cd538e5e792fbff42f0fb1f56ba901fd27030"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/3/32/Beef_curry_from_Kerala.jpg",
        "meal_photos/beef_curry.jpg",
        "3f37ef77f45284b85db3d4077fab7514340e1ce9"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/6/68/Chicken_Soup.JPG",
        "meal_photos/chicken_soup.jpg",
        "3948d5d12f420dfd49e84d1882ac1f12fa9ad10a"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/4/4d/Dal%2C_part_of_the_Indian_staple_diet.jpg",
        "meal_photos/masoor_daal.jpg",
        "51a12472844e1256594a51f9880f70fd499f92c7"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/4/4d/Chicken_Pasta_in_White_Sauce.jpg",
        "meal_photos/chicken_pasta.jpg",
        "ba1e71af0a8988697458790a97539303c08720c4"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/f/f4/Beef_burger_%283352570237%29.jpg",
        "meal_photos/beef_burger.jpg",
        "842094ba02b729113ceb0513205c4d481823392e"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/d/d0/Lamb_chops_%284589716291%29.jpg",
        "meal_photos/lamb_chops.jpg",
        "2378c67913b6b2572cb2fe4937c2a48436dc5645"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/9/9d/Chicken-Tikka.jpg",
        "meal_photos/chicken_tikka.jpg",
        "72c19a4eda61ce4167c5fbbebd443d77cb252fd2"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/a/a5/Peri-Peri_Chicken_dish.jpg",
        "meal_photos/peri_peri_chicken.jpg",
        "220f4139b190bb77d5f0f074e6c8c6dc3b764081"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/2/27/Chicken_burger_%2826765418241%29.jpg",
        "meal_photos/chicken_burger.jpg",
        "8f31d402337b48b3f6ca156b3d23c1f8c5ac434e"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/0/09/Beef_Steak.jpg",
        "meal_photos/beef_steak.jpg",
        "d84023565f587d3ad9ed9be3a577053903c6b7ae"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/c/c9/Stuffed_pepper.jpg",
        "meal_photos/stuffed_pepper.jpg",
        "72ee07de021056c8c2e0daabbd97a316150c51da"
    ),
    MealPhotoDownload(
        "https://upload.wikimedia.org/wikipedia/commons/a/a8/2008-01-08BakedPotatoes01.jpg",
        "meal_photos/baked_potatoes.jpg",
        "d260186f95d8976bde9f27ea2516f74c62cc0faf"
    )
)

fun downloadMealPhotoWithRetry(asset: MealPhotoDownload, destination: File) {
    var lastFailure: Exception? = null
    for (attempt in 1..6) {
        val connection = URL(asset.sourceUrl).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 30_000
            connection.readTimeout = 120_000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("User-Agent", "YoCoach-Android/0.1 (+https://github.com/shoaib18590-spec/yo-coach-android)")
            connection.setRequestProperty("Accept", "image/jpeg")
            val status = connection.responseCode
            if (status == 429 || status in 500..599) {
                if (attempt == 6) throw IOException("Wikimedia returned HTTP $status for ${asset.sourceUrl}")
                val retryAfterSeconds = connection.getHeaderField("Retry-After")?.toLongOrNull()
                    ?.coerceIn(1L, 30L)
                val delayMillis = retryAfterSeconds?.times(1000L)
                    ?: (2_000L * (1L shl (attempt - 1))).coerceAtMost(30_000L)
                Thread.sleep(delayMillis)
                continue
            }
            if (status !in 200..299) {
                throw IOException("Photo source returned HTTP $status for ${asset.sourceUrl}")
            }
            connection.inputStream.use { input ->
                destination.outputStream().buffered().use { output -> input.copyTo(output) }
            }
            Thread.sleep(1_500L)
            return
        } catch (failure: Exception) {
            lastFailure = failure
            if (attempt == 6) throw failure
            val delayMillis = (2_000L * (1L shl (attempt - 1))).coerceAtMost(30_000L)
            Thread.sleep(delayMillis)
        } finally {
            connection.disconnect()
        }
    }
    throw lastFailure ?: IOException("Could not download meal photograph: ${asset.sourceUrl}")
}

val prepareMealSuggestionPhotoAssets by tasks.registering {
    outputs.dirs(mealPhotoDirectory, mealPhotoHashDirectory)
    doLast {
        val root = mealPhotoDirectory.get().asFile
        val hashRoot = mealPhotoHashDirectory.get().asFile
        mealPhotoDownloads.forEach { asset ->
            val output = File(root, asset.targetPath)
            val marker = File(hashRoot, asset.targetPath.replace('/', '_') + ".sha1")
            marker.parentFile.mkdirs()
            if (output.isFile && marker.isFile && marker.readText().trim() == asset.expectedSha1) {
                return@forEach
            }
            output.parentFile.mkdirs()
            val original = File(output.parentFile, output.name + ".original.download")
            downloadMealPhotoWithRetry(asset, original)
            check(rawSha1(original) == asset.expectedSha1) {
                "Meal photograph failed its pinned SHA-1 integrity check: ${asset.sourceUrl}"
            }
            val decoded = ImageIO.read(original)
                ?: error("Meal photograph is not a supported image: ${asset.sourceUrl}")
            val maxDimension = 960
            val ratio = minOf(1.0, maxDimension.toDouble() / maxOf(decoded.width, decoded.height))
            val width = (decoded.width * ratio).toInt().coerceAtLeast(1)
            val height = (decoded.height * ratio).toInt().coerceAtLeast(1)
            val resized = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
            val graphics = resized.createGraphics()
            try {
                graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
                graphics.drawImage(decoded, 0, 0, width, height, null)
            } finally {
                graphics.dispose()
                decoded.flush()
            }
            check(ImageIO.write(resized, "jpg", output)) {
                "Could not encode resized meal photograph: ${asset.targetPath}"
            }
            resized.flush()
            marker.writeText(asset.expectedSha1)
            check(original.delete()) { "Could not remove temporary original meal photo." }
        }
    }
}

// Large licensed/model media assets are needed when packaging an APK, not for
// pure Kotlin unit tests or lint. Keeping them off preBuild avoids unnecessary
// network downloads and rate-limit retries during fast verification gates.
tasks.matching {
    it.name == "mergeDebugAssets" ||
        it.name == "mergeReleaseAssets" ||
        it.name == "generateReleaseLintVitalReportModel" ||
        it.name == "lintVitalAnalyzeRelease"
}.configureEach {
    dependsOn(prepareAiyFoodClassifierAssets, prepareExerciseMediaAssets, prepareMealSuggestionPhotoAssets)
}

dependencies {
    // Navigation for the six root sections and the expanded nested screen inventory.
    implementation("androidx.navigation:navigation-compose:2.9.6")
    // Firebase services for optional account-backed features and user-consented cloud sync.
    implementation(platform("com.google.firebase:firebase-bom:35.3.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")

    // Credential Manager is the supported Android sign-in entry point.
    implementation("androidx.credentials:credentials:1.6.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.6.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.2.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
    // LiteRT replaces the legacy TensorFlow Lite runtime with 16 KB-aligned native binaries.
    implementation("com.google.ai.edge.litert:litert:2.3.0")
    implementation("com.google.mlkit:genai-prompt:1.0.0")
    implementation("androidx.health.connect:connect-client:1.1.0")
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
    implementation("com.google.android.play:review-ktx:2.0.2")
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.exifinterface:exifinterface:1.4.2")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:core:1.7.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestUtil("androidx.test:orchestrator:1.6.1")
    androidTestImplementation("androidx.sqlite:sqlite-framework:2.4.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.compose.ui:ui-test")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
