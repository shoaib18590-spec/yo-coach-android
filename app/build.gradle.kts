import java.io.File
import java.net.URL
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.yocoach.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.yocoach.android"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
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

tasks.named("preBuild").configure {
    dependsOn(prepareAiyFoodClassifierAssets)
}

dependencies {
    implementation("org.tensorflow:tensorflow-lite:2.17.0")
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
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
