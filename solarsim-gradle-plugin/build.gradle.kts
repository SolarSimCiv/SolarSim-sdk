plugins {
    `java-gradle-plugin`
    `kotlin-dsl`
    `maven-publish`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":solarsim-api"))
    implementation(project(":solarsim-sandbox"))
    implementation("com.android.tools:r8:8.7.18")
    implementation("org.ow2.asm:asm-tree:9.8")
    testImplementation("junit:junit:4.13.2")
}

tasks.withType<Test>().configureEach {
    systemProperty("solarsim.sdk.version", project.version.toString())
}

gradlePlugin {
    plugins {
        create("solarSimMod") {
            id = "net.notaglitch.solarsim.mod"
            implementationClass = "net.notaglitch.solarsim.gradle.SolarSimModPlugin"
            displayName = "SolarSim Modding Plugin"
            description = "Compiles, sandbox-verifies, DEX-packages (no Android SDK needed), and signs SolarSim Civ mods."
        }
    }
}
