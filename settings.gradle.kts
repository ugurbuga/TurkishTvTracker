import java.io.File

rootProject.name = "TurkishTvTracker"

val homeDir = System.getProperty("user.home")
val defaultSharedLibsPath = "$homeDir/shared-libs"
val sharedLibsPath = providers.gradleProperty("sharedLibsPath").orNull ?: defaultSharedLibsPath
val sharedLibsDir = File(sharedLibsPath)
val sharedLibsVersionFile = File(sharedLibsDir, "libs.versions.toml")
val projectLibsVersionFile = file("gradle/libs.versions.toml")

if (sharedLibsVersionFile.exists()) {
    sharedLibsVersionFile.copyTo(projectLibsVersionFile, true)
}

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        mavenLocal()
        maven {
            url = uri("https://maven.pkg.github.com/ugurbuga/inspecto")
            credentials {
                username = "ugurbuga"
                password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN") ?: ""
            }
        }
        maven {
            url = uri("https://maven.pkg.github.com/ugurbuga/previo")
            credentials {
                username = "ugurbuga"
                password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN") ?: ""
            }
        }
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":androidApp")
include(":desktopApp")
include(":shared")
include(":webApp")
//includeBuild("../Previo")
//includeBuild("../Inspecto")