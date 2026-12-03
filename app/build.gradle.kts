import java.io.File

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.sofraplan.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.sofraplan.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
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

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// Windows üzerinde Türkçe karakterli klasör yollarında (ör. Masaüstü) Gradle Test worker
// @argfile sınıf yolunu ANSI kod sayfasıyla okuduğu için 8.3 ASCII kısa yola çevrilir.
tasks.withType<Test>().configureEach {
    doFirst {
        val rootPath = rootProject.projectDir.absolutePath
        if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true) &&
            rootPath.any { it.code > 127 }
        ) {
            val proc = ProcessBuilder("cmd", "/c", "for %I in (\"$rootPath\") do @echo %~sI")
                .redirectErrorStream(true)
                .start()
            val shortRoot = proc.inputStream.bufferedReader().readText().trim()
            proc.waitFor()
            if (shortRoot.isNotEmpty() && File(shortRoot).exists()) {
                val remap: (File) -> File = { file ->
                    val abs = file.absolutePath
                    if (abs.startsWith(rootPath, ignoreCase = true)) {
                        File(shortRoot + abs.substring(rootPath.length))
                    } else {
                        file
                    }
                }
                testClassesDirs = project.files(testClassesDirs.files.map(remap))
                classpath = project.files(classpath.files.map(remap))
            }
        }
    }
}
