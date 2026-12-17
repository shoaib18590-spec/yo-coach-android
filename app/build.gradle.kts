import java.io.File
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import java.net.URL
import java.net.HttpURLConnection
import java.io.IOException
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

fun buildConfigString(environmentName: String): String {
    val escaped = System.getenv(environmentName).orEmpty()
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
    return "\"${escaped}\""
}

android {
    namespace = "com.yocoach.android"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.yocoach.android"
        minSdk = 28
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0"
        buildConfigField("String", "FIREBASE_API_KEY", buildConfigString("YOCOACH_FIREBASE_API_KEY"))
        buildConfigField("String", "FIREBASE_APP_ID", buildConfigString("YOCOACH_FIREBASE_APP_ID"))
        buildConfigField("String", "FIREBASE_PROJECT_ID", buildConfigString("YOCOACH_FIREBASE_PROJECT_ID"))
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", buildConfigString("YOCOACH_GOOGLE_WEB_CLIENT_ID"))
        buildConfigField("String", "PRIVACY_POLICY_URL", buildConfigString("YOCOACH_PRIVACY_POLICY_URL"))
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
            isMinifyEnabled = true
            isShrinkResources = true
            val signingConfigured = listOf(
                "YOCOACH_UPLOAD_STORE_FILE",
                "YOCOACH_UPLOAD_STORE_PASSWORD",
                "YOCOACH_UPLOAD_KEY_ALIAS",
                "YOCOACH_UPLOAD_KEY_PASSWORD"
            ).all { !System.getenv(it).isNullOrBlank() }
            if (signingConfigured) signingConfig = signingConfigs.getByName("release")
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

    kotlinOptions { jvmTarget = "17" }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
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
    ExerciseMediaDownload("images/calf-raises/start.webp", "exercise_media/media_standing_calf_raise_end.webp", "99dcf8c31f3c717d5e802b4c11f9e2bf93484c11")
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

tasks.named("preBuild").configure {
    dependsOn(prepareAiyFoodClassifierAssets, prepareExerciseMediaAssets, prepareMealSuggestionPhotoAssets)
}

dependencies {
    implementation("org.tensorflow:tensorflow-lite:2.17.0")
    implementation("com.google.mlkit:genai-prompt:1.0.0")
    implementation("androidx.health.connect:connect-client:1.1.0")
    implementation(platform("com.google.firebase:firebase-bom:34.0.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("androidx.credentials:credentials:1.5.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestUtil("androidx.test:orchestrator:1.5.1")
    androidTestImplementation("androidx.sqlite:sqlite-framework:2.4.0")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
}{System.getenv("YOCOACH_FIREBASE_API_KEY") ?: ""}\"")
        buildConfigField("String", "FIREBASE_APP_ID", "\"${'        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testInstrumentationRunnerArguments["clearPackageData"] = "true"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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

    kotlinOptions { jvmTarget = "17" }

    buildFeatures { compose = true }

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
    ExerciseMediaDownload("images/calf-raises/start.webp", "exercise_media/media_standing_calf_raise_end.webp", "99dcf8c31f3c717d5e802b4c11f9e2bf93484c11")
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

tasks.named("preBuild").configure {
    dependsOn(prepareAiyFoodClassifierAssets, prepareExerciseMediaAssets, prepareMealSuggestionPhotoAssets)
}

dependencies {
    implementation("org.tensorflow:tensorflow-lite:2.17.0")
    implementation("com.google.mlkit:genai-prompt:1.0.0")
    implementation("androidx.health.connect:connect-client:1.1.0")
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.sqlite:sqlite-framework:2.4.0")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
}{System.getenv("YOCOACH_FIREBASE_APP_ID") ?: ""}\"")
        buildConfigField("String", "FIREBASE_PROJECT_ID", "\"${'        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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

    kotlinOptions { jvmTarget = "17" }

    buildFeatures { compose = true }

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
    ExerciseMediaDownload("images/calf-raises/start.webp", "exercise_media/media_standing_calf_raise_end.webp", "99dcf8c31f3c717d5e802b4c11f9e2bf93484c11")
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

tasks.named("preBuild").configure {
    dependsOn(prepareAiyFoodClassifierAssets, prepareExerciseMediaAssets, prepareMealSuggestionPhotoAssets)
}

dependencies {
    implementation("org.tensorflow:tensorflow-lite:2.17.0")
    implementation("com.google.mlkit:genai-prompt:1.0.0")
    implementation("androidx.health.connect:connect-client:1.1.0")
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.sqlite:sqlite-framework:2.4.0")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
}{System.getenv("YOCOACH_FIREBASE_PROJECT_ID") ?: ""}\"")
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"${'        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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

    kotlinOptions { jvmTarget = "17" }

    buildFeatures { compose = true }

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
    ExerciseMediaDownload("images/calf-raises/start.webp", "exercise_media/media_standing_calf_raise_end.webp", "99dcf8c31f3c717d5e802b4c11f9e2bf93484c11")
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

tasks.named("preBuild").configure {
    dependsOn(prepareAiyFoodClassifierAssets, prepareExerciseMediaAssets, prepareMealSuggestionPhotoAssets)
}

dependencies {
    implementation("org.tensorflow:tensorflow-lite:2.17.0")
    implementation("com.google.mlkit:genai-prompt:1.0.0")
    implementation("androidx.health.connect:connect-client:1.1.0")
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.sqlite:sqlite-framework:2.4.0")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
}{System.getenv("YOCOACH_GOOGLE_WEB_CLIENT_ID") ?: ""}\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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

    kotlinOptions { jvmTarget = "17" }

    buildFeatures { compose = true }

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
    ExerciseMediaDownload("images/calf-raises/start.webp", "exercise_media/media_standing_calf_raise_end.webp", "99dcf8c31f3c717d5e802b4c11f9e2bf93484c11")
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

tasks.named("preBuild").configure {
    dependsOn(prepareAiyFoodClassifierAssets, prepareExerciseMediaAssets, prepareMealSuggestionPhotoAssets)
}

dependencies {
    implementation("org.tensorflow:tensorflow-lite:2.17.0")
    implementation("com.google.mlkit:genai-prompt:1.0.0")
    implementation("androidx.health.connect:connect-client:1.1.0")
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.sqlite:sqlite-framework:2.4.0")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
