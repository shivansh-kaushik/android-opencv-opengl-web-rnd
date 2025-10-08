pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // ✅ This allows both settings + project repos safely
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)

    repositories {
        google()
        mavenCentral()
        flatDir {
            dirs("app/libs") // optional if you store .aar here
        }
    }
}

rootProject.name = "EdgeDetectionViewer"

include(":app")

// ✅ OpenCV module (correct relative path)
include(":opencv")
project(":opencv").projectDir = file("../OpenCV-android-sdk/sdk/java")
