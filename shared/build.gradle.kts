import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.ksp)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    jvm()
    js {
        browser()
        binaries.executable()
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }
    android {
       namespace = "com.ugurbuga.turkishtvtracker.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
       withDeviceTestBuilder {
           sourceSetTreeName = "test"
       }.configure {
           instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
       }
    }
    sourceSets {
        commonMain {
            kotlin.srcDir("build/generated/ksp/metadata/commonMain/kotlin")
            dependencies {
                // Compose Multiplatform UI
                api(libs.compose.runtime)
                api(libs.compose.foundation)
                api(libs.compose.material3)
                api(libs.compose.material.icons.extended)
                api(libs.compose.ui)
                api(libs.compose.components.resources)
                api(libs.compose.uiToolingPreview)

                // Inspecto & Previo Tools
                api(libs.inspecto.core)
                api(libs.inspecto.ktor)
                api(libs.previo.runtime)

                // Lifecycle & State
                api(libs.androidx.lifecycle.viewmodelCompose)
                api(libs.androidx.lifecycle.runtimeCompose)
                api(libs.kotlinx.serialization.json)
                api(libs.kotlinx.datetime)

                // Ktor Client
                api(libs.ktor.client.core)
                api(libs.ktor.client.content.negotiation)
                api(libs.ktor.serialization.kotlinx.json)

                // Coil Image Loading
                api(libs.coil.compose)
                api(libs.coil.network.ktor3)
                api(libs.coil.svg)
            }
        }

        androidMain.dependencies {
            api(libs.compose.uiTooling)
            api(libs.compose.uiToolingPreview)
            api(libs.androidx.activity.compose)
            api(libs.ktor.client.cio)
        }
        iosMain.dependencies {
            api(libs.ktor.client.darwin)
        }
        jvmMain.dependencies {
            api(libs.compose.uiTooling)
            api(libs.compose.uiToolingPreview)
            api(libs.ktor.client.cio)
        }
        jsMain.dependencies {
            api(libs.wrappers.browser)
            api(libs.ktor.client.js)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        //getByName("androidDeviceTest").dependencies {
        //    implementation(libs.androidx.testRunner)
        //}
    }
}

ksp {
    arg("previo.enabled", "true")
    arg("previo.collectHierarchyTree", "true")
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
    add("kspCommonMainMetadata", libs.previo.processor.get().toString())
}

tasks.matching { it.name.startsWith("ksp") && it.name != "kspCommonMainKotlinMetadata" }.configureEach {
    dependsOn("kspCommonMainKotlinMetadata")
}
