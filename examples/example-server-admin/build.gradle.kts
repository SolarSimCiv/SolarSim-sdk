plugins {
    java
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}

dependencies {
    compileOnly(project(":solarsim-api"))
}

// Package using the SDK's own tasks directly when building inside the SDK monorepo
tasks.register("buildMod") {
    group = "solarsim"
    dependsOn("jar")
    doLast {
        println("Built example-server-admin jar; publishToMavenLocal enables standalone plugin usage.")
    }
}
