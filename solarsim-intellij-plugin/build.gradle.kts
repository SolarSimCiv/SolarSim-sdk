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
        id = "net.notaglitch.solarsim.plugin"
        name = "SolarSim Modding SDK"
        version = project.version.toString()
        description = """
            Official IntelliJ IDEA & Android Studio plugin for hybrid SolarSim Civ .ssmod projects.
            New Project Wizard chooses game version (0.8.8c8.7-snapshot4), side (universal / client / server),
            and all eight platforms, and always scaffolds JSON content plus an optional Java entrypoint for
            Android, Desktop, and Dedicated Server. Includes live anti-RCE sandbox inspection, JSON schemas,
            Server/Desktop/Android ADB run configurations, and visual content designers.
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
