pluginManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // Kotlin/Wasm adds the Binaryen distribution repository during task setup.
    // PREFER_PROJECT allows that tool-managed repository while keeping the
    // repositories declared here available as defaults.
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "ChessMindAI"
include(":app", ":shared", ":webApp")
