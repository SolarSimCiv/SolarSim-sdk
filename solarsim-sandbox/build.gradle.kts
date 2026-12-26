plugins {
    `java-library`
    `maven-publish`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
    options.encoding = "UTF-8"
}

dependencies {
    api(project(":solarsim-api"))
    testImplementation("junit:junit:4.13.2")
    testImplementation("com.android.tools:r8:8.7.18")
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            artifactId = "solarsim-sandbox"
        }
    }
}

// The check the mod site runs on every upload, as one file to copy next to the site.
tasks.register<Jar>("checkerJar") {
    description = "Builds mods-platform/checker/mod-check.jar."
    group = "build"
    archiveFileName.set("mod-check.jar")
    destinationDirectory.set(rootProject.layout.projectDirectory.dir("mods-platform/checker"))
    manifest { attributes("Main-Class" to "net.notaglitch.solarsim.sandbox.ModCheck") }
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    dependsOn(configurations.runtimeClasspath)
    from(sourceSets.main.get().output)
    from(configurations.runtimeClasspath.map { files -> files.map { if (it.isDirectory) it else zipTree(it) } })
}
