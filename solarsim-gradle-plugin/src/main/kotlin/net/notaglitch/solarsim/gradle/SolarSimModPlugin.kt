package net.notaglitch.solarsim.gradle

import net.notaglitch.solarsim.api.ModCapability
import net.notaglitch.solarsim.api.ModPlatform
import net.notaglitch.solarsim.api.ModSide
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.JavaExec
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.toolchain.JavaLanguageVersion

class SolarSimModPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.apply(JavaPlugin::class.java)

        val ext = project.extensions.create("solarsim", SolarSimModExtension::class.java)
        ext.modId.convention(project.name.lowercase().replace(Regex("[^a-z0-9_.-]"), "_"))
        ext.modName.convention(project.name)
        ext.modVersion.convention(project.version.toString().takeIf { it != "unspecified" } ?: "0.1.0")

        val javaExt = project.extensions.getByType(JavaPluginExtension::class.java)
        javaExt.toolchain.languageVersion.set(JavaLanguageVersion.of(17))
        project.tasks.withType(JavaCompile::class.java).configureEach {
            options.release.set(17)
            options.encoding = "UTF-8"
        }

        val sourceSets = project.extensions.getByType(SourceSetContainer::class.java)
        val mainSourceSet = sourceSets.getByName("main")

        // without Java a mod runs everywhere, so it needn't say so; one with a mod.json of its own says it there
        ext.platforms.convention(project.provider {
            val side = ModSide.parse(ext.side.get())
            val java = !mainSourceSet.allJava.isEmpty || listOf(ext.entrypoint, ext.clientEntrypoint, ext.serverEntrypoint).any { !it.orNull.isNullOrBlank() }
            if (java || side == ModSide.SERVER || project.file("src/main/resources/mod.json").exists()) emptyList()
            else ModPlatform.values().filter { (it != ModPlatform.SERVER || side != ModSide.CLIENT) && ModCapability.missing(ext.capabilities.get(), it).isEmpty() }.map { it.id() }
        })

        // Data generators are kept apart from the mod's own classes, so they never ship with it.
        val datagen = sourceSets.create("datagen") {
            compileClasspath += mainSourceSet.output.classesDirs + project.configurations.getByName("compileClasspath")
            runtimeClasspath += mainSourceSet.output.classesDirs + project.configurations.getByName("compileClasspath")
        }
        val generatedDir = project.layout.buildDirectory.dir("solarsim/generated/resources")
        val generateModData = project.tasks.register("generateModData", JavaExec::class.java) {
            group = "solarsim"
            description = "Runs the mod's data generators from src/datagen/java and writes their JSON, scripts and assets."
            onlyIf { !ext.dataGenerator.orNull.isNullOrBlank() }
            classpath = datagen.runtimeClasspath + project.files(
                net.notaglitch.solarsim.gradle.data.GenerateData::class.java.protectionDomain.codeSource.location,
                net.notaglitch.solarsim.api.ModId::class.java.protectionDomain.codeSource.location)
            mainClass.set("net.notaglitch.solarsim.gradle.data.GenerateData")
            inputs.property("modId", ext.modId)
            inputs.property("dataGenerator", ext.dataGenerator.orElse(""))
            outputs.dir(generatedDir)
            doFirst {
                val out = generatedDir.get().asFile
                out.deleteRecursively()
                out.mkdirs()
                (this as JavaExec).setArgs(listOf(ext.dataGenerator.get().replace(" ", ""), ext.modId.get(), out.absolutePath))
            }
        }
        mainSourceSet.resources.srcDir(project.files(generatedDir).builtBy(generateModData))

        project.afterEvaluate {
            if (ext.addApiDependency.get()) {
                val apiDep = project.dependencies.create("net.notaglitch.solarsim:solarsim-api:${ext.sdkVersion.get()}")
                if (project.configurations.getByName("compileOnly").dependencies.none { it.name == "solarsim-api" }) {
                    project.dependencies.add("compileOnly", apiDep)
                }
            }
        }

        val classesDirProvider = project.layout.buildDirectory.dir("classes/java/main")
        val genModJsonFile = project.layout.buildDirectory.file("solarsim/generated/mod.json")
        val dexDir = project.layout.buildDirectory.dir("solarsim/dex")
        val libsDir = project.layout.buildDirectory.dir("libs")

        fun resolvedPlatforms(ext: SolarSimModExtension): List<ModPlatform> {
            val raw = ext.platforms.orNull?.filter { it.isNotBlank() } ?: emptyList()
            return if (raw.isEmpty()) {
                ModPlatform.defaultForSide(ModSide.parse(ext.side.get()))
            } else {
                raw.map { ModPlatform.parse(it) }
            }
        }

        val generateModJson = project.tasks.register("generateModJson", GenerateModJsonTask::class.java) {
            group = "solarsim"
            description = "Generates mod.json from the solarsim { ... } DSL."
            modId.set(ext.modId)
            modName.set(ext.modName)
            modVersion.set(ext.modVersion)
            apiVersion.set(ext.apiVersion)
            minGameVersion.set(ext.minGameVersion)
            side.set(ext.side)
            platforms.set(ext.platforms)
            modDescription.set(ext.description)
            authors.set(ext.authors)
            entrypoint.set(ext.entrypoint)
            clientEntrypoint.set(ext.clientEntrypoint)
            serverEntrypoint.set(ext.serverEntrypoint)
            allowedPackages.set(ext.allowedPackages)
            downloadUrl.set(ext.downloadUrl)
            capabilities.set(ext.capabilities)
            modDependencies.set(ext.modDependencies)
            outputFile.set(genModJsonFile)
        }

        val verifyModSandbox = project.tasks.register("verifyModSandbox", VerifyModSandboxTask::class.java) {
            group = "solarsim"
            description = "Statically verifies compiled JVM bytecode and declarative data/rules JSON against SolarSim's anti-RCE sandbox allowlist."
            dependsOn(project.tasks.named("compileJava"), project.tasks.named("processResources"))
            classesDirPath.set(classesDirProvider.map { it.asFile.absolutePath })
            resourceDirs.from(mainSourceSet.resources.srcDirs)
            modId.set(ext.modId)
            allowedPackages.set(ext.allowedPackages)
            platforms.set(ext.platforms)
            side.set(ext.side)
            capabilities.set(ext.capabilities)
        }

        val compileModDex = project.tasks.register("compileModDex", CompileModDexTask::class.java) {
            group = "solarsim"
            description = "Compiles JVM classes into Android classes.dex using in-process D8 (no Android SDK needed) and verifies DEX bytecode."
            dependsOn(verifyModSandbox)
            onlyIf { ext.dexEnabled.get() && resolvedPlatforms(ext).contains(ModPlatform.ANDROID) && classesDirProvider.get().asFile.isDirectory }
            classesDir.set(classesDirProvider)
            minAndroidApi.set(ext.minAndroidApi)
            allowedPackages.set(ext.allowedPackages)
            dexOutputDir.set(dexDir)
        }

        fun registerPackageTask(taskName: String, extName: String): org.gradle.api.tasks.TaskProvider<PackageModTask> {
            return project.tasks.register(taskName, PackageModTask::class.java) {
                group = "solarsim"
                description = "Packages the verified SolarSim mod archive (.$extName)."
                dependsOn(generateModJson, verifyModSandbox, compileModDex, project.tasks.named("processResources"))
                classesDirPath.set(classesDirProvider.map { it.asFile.absolutePath })
                resourceDirs.from(mainSourceSet.resources.srcDirs)
                generatedModJsonPath.set(genModJsonFile.map { it.asFile.absolutePath })
                dexDirPath.set(project.provider {
                    if (ext.dexEnabled.get() && resolvedPlatforms(ext).contains(ModPlatform.ANDROID)) {
                        dexDir.get().asFile.absolutePath
                    } else null
                })
                packagedFiles.from(classesDirProvider, genModJsonFile, dexDir, ext.signing.keyFile.map { if (it.isBlank()) emptyList<String>() else listOf(it) }.orElse(emptyList()))
                signingKeyFile.set(ext.signing.keyFile)
                signerLabel.set(ext.signing.signerLabel)
                archiveExtension.set(extName)
                archiveBaseName.set(project.provider { "${ext.modId.get()}-${ext.modVersion.get()}.$extName" })
                outputFile.set(libsDir.map { it.file("${ext.modId.get()}-${ext.modVersion.get()}.$extName") })
            }
        }

        val buildMod = registerPackageTask("buildMod", "ssmod")
        val buildModJar = registerPackageTask("buildModJar", "jar")

        buildMod.configure {
            onlyIf { true }
            if (ext.alsoBuildJar.orNull == true) {
                finalizedBy(buildModJar)
            }
        }

        project.afterEvaluate {
            if (ext.alsoBuildJar.get()) {
                buildMod.configure { finalizedBy(buildModJar) }
            }
            if (ext.archiveFormat.get().equals("jar", ignoreCase = true)) {
                project.tasks.named("build") { dependsOn(buildModJar) }
            } else {
                project.tasks.named("build") { dependsOn(buildMod) }
            }
        }

        project.tasks.register("generateSigningKey", GenerateSigningKeyTask::class.java) {
            group = "solarsim"
            description = "Generates an Ed25519 author signing keypair (solarsim-author.key + .pub)."
            keyOutputPath.set(project.layout.projectDirectory.file("solarsim-author.key").asFile.absolutePath)
        }

        project.tasks.register("runDevServer", RunDevServerTask::class.java) {
            group = "solarsim"
            description = "Builds the mod and runs a local Dedicated Server with --mod-dev-dir."
            dependsOn(buildMod)
            serverJar.set(ext.dev.serverJar)
            serverDataDir.set(ext.dev.serverDataDir)
            modOutputDir.set(libsDir)
        }

        project.tasks.register("runDevDesktop", RunDevDesktopTask::class.java) {
            group = "solarsim"
            description = "Builds the mod and launches SolarSim Desktop with --mod-dev-dir."
            dependsOn(buildMod)
            desktopCommand.set(ext.dev.desktopCommand)
            modOutputDir.set(libsDir)
        }

        project.tasks.register("deployDevAndroid", DeployDevAndroidTask::class.java) {
            group = "solarsim"
            description = "Builds the dual .class+.dex .ssmod and pushes it to Android mod-dev/ via ADB."
            dependsOn(buildMod)
            adbPath.set(ext.dev.adbPath)
            androidPackage.set(ext.dev.androidPackage)
            modArchive.set(buildMod.flatMap { it.outputFile })
        }
    }
}
