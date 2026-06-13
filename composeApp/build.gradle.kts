import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

val ktorVersion = "2.3.7"

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.sqldelight)
}

kotlin {

    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    jvm()

    sourceSets {

        val commonMain by getting {
            dependencies {

                // ✅ COMPOSE CORE
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.materialIconsExtended)

                // ✅ COMPOSE RESOURCES (FIX ERROR Res & painterResource)
                implementation(compose.components.resources)

                // lifecycle
                implementation(libs.androidx.lifecycle.viewmodelCompose)
                implementation(libs.androidx.lifecycle.runtimeCompose)

                // ✅ KTOR CORE
                implementation("io.ktor:ktor-client-core:$ktorVersion")
                implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion")
                implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
                implementation("io.ktor:ktor-client-logging:$ktorVersion")

                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.2")

                // ✅ DB & PREFS
                implementation(libs.sqldelight.coroutines.extensions)
                implementation(libs.multiplatform.settings)
                implementation(libs.multiplatform.settings.coroutines)
                implementation(libs.kotlinx.datetime)

                // ✅ KOIN
                implementation(libs.koin.core)
                implementation(libs.koin.compose)
            }
        }

        val androidMain by getting {
            dependencies {

                implementation(libs.androidx.activity.compose)
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")

                // ✅ KTOR ANDROID ENGINE
                implementation("io.ktor:ktor-client-android:$ktorVersion")

                // ✅ SQLDELIGHT ANDROID DRIVER
                implementation(libs.sqldelight.android.driver)

                // ✅ KOIN ANDROID
                implementation(libs.koin.android)
                implementation(libs.koin.androidx.compose)
            }
        }

        val jvmMain by getting {
            dependencies {

                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutinesSwing)
                
                // ✅ SQLDELIGHT EXPERIMENTAL JVM DRIVER
                implementation(libs.sqldelight.sqlite.driver)
            }
        }

        val commonTest by getting {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.kotlinx.coroutines.test)
                implementation(libs.turbine)
                // MapSettings untuk FakeSettingsManager
                implementation(libs.multiplatform.settings.test)
            }
        }

        val jvmTest by getting {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.mockk)
                implementation(libs.kotlinx.coroutines.test)
                implementation(libs.turbine)
                // Compose Desktop UI Test (menggunakan compose accessor, bukan libs catalog)
                implementation(compose.desktop.uiTestJUnit4)
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlin.testJunit)
                // MapSettings untuk FakeSettingsManager di jvmTest
                implementation(libs.multiplatform.settings.test)
                // kotlinx-datetime untuk NoteItem rendering
                implementation(libs.kotlinx.datetime)
            }
        }


    }
}

sqldelight {
    databases {
        create("AppDatabase") {
            packageName.set("com.newsreader.database")
        }
    }
}

android {
    namespace = "org.example.project"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "org.example.project"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}

compose.desktop {
    application {
        mainClass = "org.example.project.MainKt"

        nativeDistributions {
            targetFormats(
                TargetFormat.Dmg,
                TargetFormat.Msi,
                TargetFormat.Deb
            )
            packageName = "org.example.project"
            packageVersion = "1.0.0"
        }
    }
}