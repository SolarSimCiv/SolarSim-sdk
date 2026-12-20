plugins {
    id("org.jetbrains.kotlin.jvm") version "2.1.20"
    id("org.jetbrains.intellij.platform") version "2.5.0"
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    implementation(project(":solarsim-api"))
    implementation(project(":solarsim-sandbox"))
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.opentest4j:opentest4j:1.3.0")

    intellijPlatform {
        intellijIdeaCommunity("2024.2.5")
        bundledPlugin("com.intellij.java")
        bundledPlugin("org.jetbrains.plugins.gradle")
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Plugin.Java)
    }
}

intellijPlatform {
    pluginConfiguration {
        id = "net.notaglitch.solarsim.intellij"
        name = "SolarSim Modding SDK"
        version = project.version.toString()
        description = """
            Official IntelliJ IDEA & Android Studio plugin for developing SolarSim Civ mods across
            Android, Desktop, and Dedicated Server. Features a New Project Wizard, live anti-RCE
            Sandbox Violation Inspector with quick-fixes, mod.json schema & entrypoint navigation,
            Server/Desktop/Android ADB run configurations, and visual Tech/Craft/Species/Resource/Event designers.
        """.trimIndent()
        vendor {
            name = "Not a Glitch Games"
            url = "https://github.com/SolarSimCiv"
        }
        ideaVersion {
            sinceBuild = "242"
            untilBuild = provider { null }
        }
    }
    buildSearchableOptions = false
}
