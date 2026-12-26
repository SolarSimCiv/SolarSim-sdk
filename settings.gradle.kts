pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        mavenLocal()
        google()
        mavenCentral()
    }
}

rootProject.name = "SolarSim-sdk"

// the mods in examples/ are a build of their own: ./gradlew -p examples buildMod
listOf(
    "solarsim-api",
    "solarsim-sandbox",
    "solarsim-gradle-plugin"
).forEach { path ->
    val dir = file(path.replace(':', '/'))
    if (dir.isDirectory) include(":$path")
}
if (providers.gradleProperty("skipIntellijPlugin").orNull != "true" && file("solarsim-intellij-plugin").isDirectory) {
    include(":solarsim-intellij-plugin")
}
