plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.dagger.hilt.android")
    kotlin("kapt")
}

android {
    namespace = "com.example.myloveapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.myloveapp"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a")
        }

        javaCompileOptions {
            annotationProcessorOptions {
                arguments["room.schemaLocation"] = "$projectDir/schemas"
            }
        }
    }

    val ciDebugStore = System.getenv("CI_DEBUG_STORE_FILE")
    val ciDebugStorePassword = System.getenv("CI_DEBUG_STORE_PASSWORD")
    val ciDebugKeyAlias = System.getenv("CI_DEBUG_KEY_ALIAS")
    val ciDebugKeyPassword = System.getenv("CI_DEBUG_KEY_PASSWORD")

    signingConfigs {
        if (!ciDebugStore.isNullOrBlank()) {
            val storePath = ciDebugStore
            val storePassword = ciDebugStorePassword?.takeIf { it.isNotBlank() }
                ?: error("CI debug signing is incomplete. Refusing the runner debug keystore.")
            val alias = ciDebugKeyAlias?.takeIf { it.isNotBlank() }
                ?: error("CI debug signing is incomplete. Refusing the runner debug keystore.")
            val keyPassword = ciDebugKeyPassword?.takeIf { it.isNotBlank() }
                ?: error("CI debug signing is incomplete. Refusing the runner debug keystore.")
            create("ciDebug") {
                storeFile = file(storePath)
                this.storePassword = storePassword
                keyAlias = alias
                this.keyPassword = keyPassword
            }
        }
    }

    buildTypes {
        debug {
            if (!ciDebugStore.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("ciDebug")
            }
        }
        release {
            isMinifyEnabled = false
            // No release keystore is stored in the repo. This build stays unsigned.
            signingConfig = null
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/license.txt",
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt",
                "META-INF/notice.txt",
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
                "META-INF/INDEX.LIST"
            )
        }
    }
}

tasks.configureEach {
    if (name == "packageDebug" && System.getenv("CI") == "true") {
        doFirst {
            val path = System.getenv("CI_DEBUG_STORE_FILE")
            val store = path?.takeIf { it.isNotBlank() }?.let { file(it) }
            if (store == null || !store.isFile) {
                throw org.gradle.api.GradleException(
                    "CI debug builds require CI_DEBUG_STORE_FILE to point at the persistent debug keystore. The runner debug keystore is not used."
                )
            }
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.4")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    implementation("com.google.dagger:hilt-android:2.52")
    kapt("com.google.dagger:hilt-compiler:2.52")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("org.json:json:20240303")
    implementation("com.github.pemistahl:lingua:1.2.2")
    implementation("com.batoulapps.adhan:adhan2-jvm:0.0.5")
    implementation("com.google.mediapipe:tasks-genai:0.10.35")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("org.xerial:sqlite-jdbc:3.45.3.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
