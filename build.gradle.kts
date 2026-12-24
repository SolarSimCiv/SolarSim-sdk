val resolvedSdkVersion = providers.gradleProperty("sdkVersion")
    .orNull
    ?.trim()
    ?.removePrefix("v")
    ?.takeIf { it.isNotEmpty() }
    ?: "0.1.2-0.8.8c8.7-snapshot3"

allprojects {
    group = "net.notaglitch.solarsim"
    version = resolvedSdkVersion
}

subprojects {
    pluginManager.withPlugin("maven-publish") {
        extensions.configure<org.gradle.api.publish.PublishingExtension> {
            repositories {
                maven {
                    name = "SolarSimCdnStaging"
                    url = rootProject.layout.buildDirectory.dir("maven-repository").get().asFile.toURI()
                }
            }
            val ghRepo = (findProperty("githubRepo") as String?)
                ?: System.getenv("GITHUB_REPOSITORY")
            val ghUser = (findProperty("gpr.user") as String?)
                ?: System.getenv("GITHUB_ACTOR")
            val ghToken = (findProperty("gpr.key") as String?)
                ?: System.getenv("GITHUB_TOKEN")

            if (!ghRepo.isNullOrBlank() && !ghUser.isNullOrBlank() && !ghToken.isNullOrBlank()) {
                repositories {
                    maven {
                        name = "GitHubPackages"
                        url = uri("https://maven.pkg.github.com/$ghRepo")
                        credentials {
                            username = ghUser
                            password = ghToken
                        }
                    }
                }
            }
        }
    }
}
