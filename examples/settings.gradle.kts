// Every folder here is a complete mod. They build with the plugin and API of this checkout:
//   ./gradlew -p examples buildMod      (from the folder above; the mods are in example-*/build/libs)
// To start a mod of your own, copy a folder and give it the settings.gradle.kts in README.md.
pluginManagement {
    includeBuild("..")
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
includeBuild("..")
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "solarsim-examples"
file(".").listFiles()!!.filter { File(it, "build.gradle.kts").isFile }.sorted().forEach { include(it.name) }
