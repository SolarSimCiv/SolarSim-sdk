package net.notaglitch.solarsim.gradle

import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.Diagnostic
import com.android.tools.r8.DiagnosticsHandler
import com.android.tools.r8.OutputMode
import com.android.tools.r8.errors.InterfaceDesugarMissingTypeDiagnostic
import com.android.tools.r8.origin.PathOrigin
import net.notaglitch.solarsim.api.ModCapability
import net.notaglitch.solarsim.api.ModDependency
import net.notaglitch.solarsim.api.ModManifest
import net.notaglitch.solarsim.api.ModPlatform
import net.notaglitch.solarsim.api.ModSide
import net.notaglitch.solarsim.api.asset.AssetRules
import net.notaglitch.solarsim.api.asset.VisualDef
import net.notaglitch.solarsim.api.contract.ApiCompatibility
import net.notaglitch.solarsim.api.registry.RegistryJsonLoader
import net.notaglitch.solarsim.api.script.Script
import net.notaglitch.solarsim.api.script.ScriptException
import net.notaglitch.solarsim.sandbox.DexBytecodeVerifier
import net.notaglitch.solarsim.sandbox.Ed25519Signer
import net.notaglitch.solarsim.sandbox.JvmClassVerifier
import net.notaglitch.solarsim.sandbox.ModArchiveInspector
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault
import java.io.File
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.util.LinkedHashMap
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@DisableCachingByDefault(because = "Mod manifest generation is fast and always kept in sync with DSL inputs")
abstract class GenerateModJsonTask : DefaultTask() {
    @get:Input abstract val modId: Property<String>
    @get:Input abstract val modName: Property<String>
    @get:Input abstract val modVersion: Property<String>
    @get:Input abstract val apiVersion: Property<String>
    @get:Input abstract val minGameVersion: Property<String>
    @get:Input abstract val side: Property<String>
    @get:Input @get:Optional abstract val platforms: ListProperty<String>
    @get:Input @get:Optional abstract val modDescription: Property<String>
    @get:Input @get:Optional abstract val authors: ListProperty<String>
    @get:Input @get:Optional abstract val entrypoint: Property<String>
    @get:Input @get:Optional abstract val clientEntrypoint: Property<String>
    @get:Input @get:Optional abstract val serverEntrypoint: Property<String>
    @get:Input @get:Optional abstract val allowedPackages: ListProperty<String>
    @get:Input @get:Optional abstract val downloadUrl: Property<String>
    @get:Input @get:Optional abstract val capabilities: ListProperty<String>
    @get:Input @get:Optional abstract val modDependencies: ListProperty<String>
    @get:OutputFile abstract val outputFile: RegularFileProperty

    @TaskAction
    fun generate() {
        val out = outputFile.get().asFile
        out.parentFile.mkdirs()
        val parsedSide = ModSide.parse(side.get())
        val rawPlatforms = platforms.orNull?.filter { it.isNotBlank() } ?: emptyList()
        val parsedPlatforms = if (rawPlatforms.isEmpty()) {
            ModPlatform.defaultForSide(parsedSide)
        } else {
            rawPlatforms.map { ModPlatform.parse(it) }
        }
        val wanted = checkedCapabilities(capabilities.orNull, parsedPlatforms)
        val api = try {
            ApiCompatibility.Version.parse(apiVersion.get())
        } catch (e: IllegalArgumentException) {
            throw GradleException("apiVersion must look like 0.1.0, not '${apiVersion.get()}'", e)
        }
        if (ApiCompatibility.IMPLEMENTED.none { ApiCompatibility.supports(it, api) })
            throw GradleException("No game this SDK knows runs mod API $api (it knows ${ApiCompatibility.IMPLEMENTED.joinToString()}). The game would refuse the mod.")
        val hasConsoleOrApple = parsedPlatforms.any { it.isConsoleOrApple() }
        if (hasConsoleOrApple && (!entrypoint.orNull.isNullOrBlank() || !clientEntrypoint.orNull.isNullOrBlank())) {
            logger.lifecycle(
                "[SolarSim] Note: Console/Apple targets (${parsedPlatforms.filter { it.isConsoleOrApple() }.joinToString(",") { it.id() }}) " +
                    "run the mod's data, scripts/*.solar and assets. Its Java entrypoints are skipped there: name \"java\" in capabilities if it can't do without them."
            )
        }
        val manifest = ModManifest(
            modId.get(),
            modName.get(),
            modVersion.get(),
            apiVersion.get(),
            parsedSide,
            modDescription.orNull ?: "",
            authors.orNull ?: emptyList(),
            entrypoint.orNull,
            clientEntrypoint.orNull,
            serverEntrypoint.orNull,
            allowedPackages.orNull ?: emptyList(),
            parsedDependencies(modId.get(), modDependencies.orNull),
            downloadUrl.orNull,
            wanted,
            parsedPlatforms,
            minGameVersion.get()
        )
        out.writeText(manifest.toJson(), StandardCharsets.UTF_8)
    }
}

/** Those declared with requires and optional in the DSL, as "id range" or "?id range". */
internal fun parsedDependencies(modId: String, raw: List<String>?): List<ModDependency> {
    val out = raw.orEmpty().map { line ->
        val optional = line.startsWith("?")
        val id = line.removePrefix("?").substringBefore(' ')
        try {
            ModDependency(id, line.substringAfter(' ', "*"), optional)
        } catch (e: IllegalArgumentException) {
            throw GradleException(e.message ?: "Bad dependency '$line'", e)
        }
    }
    out.groupBy { it.id() }.forEach { (id, same) -> if (same.size > 1) throw GradleException("The mod names its dependency '$id' twice") }
    if (out.any { it.id() == modId }) throw GradleException("The mod can't need itself")
    return out
}

/** Refuses names that don't exist, and targets that would refuse the mod anyway. */
internal fun checkedCapabilities(raw: List<String>?, platforms: List<ModPlatform>): List<String> {
    val wanted = raw.orEmpty().filter { it.isNotBlank() }.map { it.trim().lowercase() }.distinct()
    for (c in wanted) if (ModCapability.find(c) == null)
        throw GradleException("Unknown capability '$c' (expected: ${ModCapability.values().joinToString { it.id() }})")
    for (p in platforms) {
        val missing = ModCapability.missing(wanted, p)
        if (missing.isNotEmpty()) throw GradleException("The mod needs ${missing.joinToString(" and ")}, which ${p.id()} doesn't have. " +
            "Drop that platform from solarsim { platforms }, or the capability if the mod can do without it.")
    }
    return wanted
}

private val SCREENS_USED = Regex("""(?m)^\s*(?:[^/\n]*[^\w./])?screens\s*\.|^\s*(?:screen|display)\s+\w+\s*["(]""")
private val ASKS_FOR_SCREENS = Regex("""supports\s*\(\s*"screens"\s*\)""")

/** A mod's data files by folder. Buildings, visuals and overrides have rules of their own. */
private val DATA: Map<String, (String, String) -> Any> = mapOf(
    "resources" to RegistryJsonLoader::parseResource, "techs" to RegistryJsonLoader::parseTech, "craft" to RegistryJsonLoader::parseCraft,
    "species" to RegistryJsonLoader::parseSpecies, "events" to RegistryJsonLoader::parseRandomEvent, "lore" to RegistryJsonLoader::parseLore,
    "gamemodes" to RegistryJsonLoader::parseGameMode, "worldgen" to RegistryJsonLoader::parseWorldGen, "roles" to RegistryJsonLoader::parseRole,
    "civilizations" to RegistryJsonLoader::parseCivilization, "natives" to RegistryJsonLoader::parseNative, "quests" to RegistryJsonLoader::parseQuest,
    "ages" to RegistryJsonLoader::parseAge, "choices" to RegistryJsonLoader::parseChoice, "atlas" to RegistryJsonLoader::parseAtlas,
    "research" to RegistryJsonLoader::parseResearchGalaxy)

@DisableCachingByDefault(because = "Static sandbox verification must always inspect current compiled classes")
abstract class VerifyModSandboxTask : DefaultTask() {
    @get:Input @get:Optional abstract val classesDirPath: Property<String>
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val resourceDirs: ConfigurableFileCollection
    @get:Input @get:Optional abstract val modId: Property<String>
    @get:Input @get:Optional abstract val allowedPackages: ListProperty<String>
    @get:Input @get:Optional abstract val platforms: ListProperty<String>
    @get:Input @get:Optional abstract val side: Property<String>
    @get:Input @get:Optional abstract val capabilities: ListProperty<String>

    @TaskAction
    fun verify() {
        val root = classesDirPath.orNull?.let(::File)
        val classFiles = if (root != null && root.isDirectory) {
            root.walkTopDown().filter { it.isFile && it.extension == "class" }.toList()
        } else emptyList()
        val modClasses = classFiles.mapNotNull { JvmClassVerifier.readClassName(it.readBytes()) }.toSet()
        val pkgs = allowedPackages.orNull ?: emptyList()

        val allViolations = mutableListOf<String>()
        for (f in classFiles) {
            val violations = JvmClassVerifier.verify(f.relativeTo(root!!).path, f.readBytes(), modClasses, pkgs)
            for (v in violations) allViolations.add(v.toString())
        }
        if (allViolations.isNotEmpty()) {
            throw GradleException(
                "SolarSim Sandbox Verification FAILED with ${allViolations.size} violation(s):\n" +
                    allViolations.joinToString("\n  - ", prefix = "  - ")
            )
        }

        val ns = modId.orNull?.takeIf { it.isNotBlank() } ?: "mod"
        var rulesChecked = 0
        var dataJsonCount = 0
        for (resDir in resourceDirs.files) {
            val dataDir = File(resDir, "data")
            if (dataDir.isDirectory) {
                dataDir.walkTopDown().filter { it.isFile && it.extension == "json" }.forEach { _ -> dataJsonCount++ }
            }
            val rulesDir = File(resDir, "data/rules")
            if (!rulesDir.isDirectory) continue
            rulesDir.walkTopDown().filter { it.isFile && it.extension == "json" }.forEach { rf ->
                try {
                    RegistryJsonLoader.parseRule(rf.readText(StandardCharsets.UTF_8), ns)
                    rulesChecked++
                } catch (e: Exception) {
                    throw GradleException("Invalid declarative rule file '${rf.relativeTo(resDir).invariantSeparatorsPath}': ${e.message}", e)
                }
            }
        }
        val owners = HashMap<String, File>()
        val scripts = java.util.TreeMap<String, String>()
        for (resDir in resourceDirs.files) if (resDir.isDirectory) resDir.walkTopDown().filter { it.isFile }.forEach { f ->
            val path = f.relativeTo(resDir).invariantSeparatorsPath
            val other = owners.put(path, resDir)
            if (other != null) throw GradleException("'$path' is in both $other and $resDir")
            val parse = if (path.startsWith("data/") && path.endsWith(".json")) DATA[path.split("/")[1]] else null
            if (parse != null) try {
                parse(f.readText(StandardCharsets.UTF_8), ns)
            } catch (e: Exception) {
                throw GradleException("Invalid data file '$path': ${e.message}", e)
            }
            if (Script.isScript(path)) scripts[path] = f.readText(StandardCharsets.UTF_8)
            else if (path.startsWith(Script.FOLDER)) throw GradleException("'$path' isn't a script: they end in ${Script.SUFFIX}")
        }
        if (scripts.isNotEmpty()) try {
            Script.compile(scripts)
        } catch (e: ScriptException) {
            throw GradleException("Script error: ${e.message}", e)
        }
        var assetsChecked = 0
        for (resDir in resourceDirs.files) {
            val assetsDir = File(resDir, "assets")
            if (assetsDir.isDirectory) assetsDir.walkTopDown().filter { it.isFile }.forEach { af ->
                val path = af.relativeTo(assetsDir).invariantSeparatorsPath
                val problem = AssetRules.problem(path, af.readBytes())
                if (problem != null) throw GradleException("Asset 'assets/$path' can't be used by the game: $problem")
                assetsChecked++
            }
            val visualsDir = File(resDir, "data/visuals")
            if (visualsDir.isDirectory) visualsDir.walkTopDown().filter { it.isFile && it.extension == "json" }.forEach { vf ->
                val name = vf.relativeTo(resDir).invariantSeparatorsPath
                val visuals = try {
                    VisualDef.parse(vf.readText(StandardCharsets.UTF_8), ns)
                } catch (e: IllegalArgumentException) {
                    throw GradleException("Invalid visuals file '$name': ${e.message}", e)
                }
                for (v in visuals) for (path in v.files()) {
                    if (resourceDirs.files.none { File(it, "assets/$path").isFile }) throw GradleException("'$name' uses 'assets/$path', which doesn't exist")
                }
            }
        }
        val rawPlatforms = platforms.orNull?.filter { it.isNotBlank() } ?: emptyList()
        val parsedSide = side.orNull?.takeIf { it.isNotBlank() }?.let(ModSide::parse) ?: ModSide.UNIVERSAL
        val parsedPlatforms = if (rawPlatforms.isEmpty()) {
            ModPlatform.defaultForSide(parsedSide)
        } else {
            rawPlatforms.map { ModPlatform.parse(it) }
        }
        checkedCapabilities(capabilities.orNull, parsedPlatforms)
        val noScreens = parsedPlatforms.filter { it != ModPlatform.SERVER && !ModCapability.SCREENS.on(it) }
        if (noScreens.isNotEmpty() && scripts.values.any { SCREENS_USED.containsMatchIn(it) } && scripts.values.none { ASKS_FOR_SCREENS.containsMatchIn(it) })
            throw GradleException("The scripts use screens, which ${noScreens.joinToString { it.id() }} don't have. Put what uses them inside if supports(\"screens\") { ... }, or drop those platforms.")
        val nativeTargets = parsedPlatforms.filter { it.isConsoleOrApple() }
        if (nativeTargets.isNotEmpty() && dataJsonCount == 0 && scripts.isEmpty()) {
            throw GradleException(
                "Platforms ${nativeTargets.joinToString { it.id() }} cannot run JVM/DEX bytecode. " +
                    "Add JSON under src/main/resources/data/ or scripts under src/main/resources/scripts/, by hand or with a data generator, " +
                    "or drop those platforms from solarsim { platforms }."
            )
        }
        logger.lifecycle("[SolarSim] Sandbox verified ${classFiles.size} JVM class file(s), $rulesChecked rule file(s), ${scripts.size} script(s) and $assetsChecked asset(s) with 0 violations.")
    }
}

@DisableCachingByDefault(because = "In-process D8 DEX compilation depends on bundled R8 runtime state")
abstract class CompileModDexTask : DefaultTask() {
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val classesDir: DirectoryProperty
    @get:Input abstract val minAndroidApi: Property<Int>
    @get:Input @get:Optional abstract val allowedPackages: ListProperty<String>
    @get:OutputDirectory abstract val dexOutputDir: DirectoryProperty

    @TaskAction
    fun compileDex() {
        val outDir = dexOutputDir.get().asFile
        outDir.deleteRecursively()
        outDir.mkdirs()

        val root = classesDir.get().asFile
        val classFiles = if (root.isDirectory) {
            root.walkTopDown().filter { it.isFile && it.extension == "class" }.map(File::toPath).toList()
        } else emptyList()
        if (classFiles.isEmpty()) return

        val quieter = object : DiagnosticsHandler {
            // SdkDefaults has done what this warns of
            override fun warning(d: Diagnostic) =
                if (d is InterfaceDesugarMissingTypeDiagnostic) logger.info(d.diagnosticMessage) else super.warning(d)
        }
        val command = D8Command.builder(quieter)
            .setMinApiLevel(minAndroidApi.get())
            .setOutput(outDir.toPath(), OutputMode.DexIndexed)
        SdkDefaults.fill(classFiles.map(Files::readAllBytes)).forEachIndexed { i, bytes ->
            command.addClassProgramData(bytes, PathOrigin(classFiles[i]))
        }
        D8.run(command.build())

        val pkgs = allowedPackages.orNull ?: emptyList()
        val dexFiles = outDir.walkTopDown().filter { it.isFile && it.extension == "dex" }.toList()
        val violations = mutableListOf<String>()
        for (dex in dexFiles) {
            val v = DexBytecodeVerifier.verify(dex.name, dex.readBytes(), emptySet(), pkgs)
            for (item in v) violations.add(item.toString())
        }
        if (violations.isNotEmpty()) {
            throw GradleException(
                "SolarSim Android DEX Sandbox Verification FAILED:\n" +
                    violations.joinToString("\n  - ", prefix = "  - ")
            )
        }
        logger.lifecycle("[SolarSim] Compiled & sandbox-verified ${dexFiles.size} Android DEX file(s) (no Android SDK required).")
    }
}

@DisableCachingByDefault(because = "Packages archive with optional Ed25519 signature")
abstract class PackageModTask : DefaultTask() {
    @get:Input @get:Optional abstract val classesDirPath: Property<String>
    /** what is in the folders and files given by path here: a path alone stays the same when a class changes */
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val packagedFiles: ConfigurableFileCollection
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val resourceDirs: ConfigurableFileCollection
    @get:Input @get:Optional abstract val dexDirPath: Property<String>
    @get:Input @get:Optional abstract val generatedModJsonPath: Property<String>
    @get:Input @get:Optional abstract val signingKeyFile: Property<String>
    @get:Input @get:Optional abstract val signerLabel: Property<String>
    @get:Input abstract val archiveExtension: Property<String>
    @get:Input abstract val archiveBaseName: Property<String>
    @get:OutputFile abstract val outputFile: RegularFileProperty

    @TaskAction
    fun pack() {
        val entries = LinkedHashMap<String, ByteArray>()

        // 1. Compiled JVM classes
        val clsRoot = classesDirPath.orNull?.let(::File)
        if (clsRoot != null && clsRoot.isDirectory) {
            clsRoot.walkTopDown().filter { it.isFile }.forEach { f ->
                val rel = f.relativeTo(clsRoot).invariantSeparatorsPath
                entries[rel] = f.readBytes()
            }
        }

        // 2. Resources (data/, assets/, custom mod.json)
        for (resDir in resourceDirs.files) {
            if (!resDir.isDirectory) continue
            resDir.walkTopDown().filter { it.isFile }.forEach { f ->
                val rel = f.relativeTo(resDir).invariantSeparatorsPath
                entries[rel] = f.readBytes()
            }
        }

        // 3. Generated mod.json fallback if user didn't supply one in src/main/resources
        val genModJson = generatedModJsonPath.orNull?.let(::File)
        if (!entries.containsKey("mod.json") && genModJson != null && genModJson.isFile) {
            entries["mod.json"] = genModJson.readBytes()
        }

        // 4. Android classes*.dex
        val dexDir = dexDirPath.orNull?.let(::File)
        if (dexDir != null && dexDir.isDirectory) {
            dexDir.walkTopDown().filter { it.isFile && it.extension == "dex" }.forEach { f ->
                entries[f.name] = f.readBytes()
            }
        }

        // 5. Canonical SHA-256 manifest
        val manifestBytes = ModArchiveInspector.buildDigestManifest(entries)
        entries[ModArchiveInspector.MANIFEST_PATH] = manifestBytes

        // 6. Optional Ed25519 signature
        val keyPath = signingKeyFile.orNull?.trim().orEmpty()
        if (keyPath.isNotEmpty()) {
            val keyFile = File(keyPath)
            if (!keyFile.isFile) {
                throw GradleException("SolarSim signing key file not found: $keyFile")
            }
            val seed = Ed25519Signer.decodePrivateSeed(keyFile.readText(StandardCharsets.UTF_8))
            val kp = Ed25519Signer.fromSeed(seed)
            entries[ModArchiveInspector.SIG_PATH] = ModArchiveInspector.buildSignatureFile(
                manifestBytes, kp, signerLabel.orNull ?: ""
            )
            logger.lifecycle("[SolarSim] Signed mod with Ed25519 key fingerprint: ${kp.fingerprint()}")
        }

        val outFile = outputFile.get().asFile
        outFile.parentFile.mkdirs()
        ZipOutputStream(outFile.outputStream().buffered()).use { zos ->
            for ((path, bytes) in entries) {
                zos.putNextEntry(ZipEntry(path))
                zos.write(bytes)
                zos.closeEntry()
            }
        }
        logger.lifecycle("[SolarSim] Built ${outFile.absolutePath} (${outFile.length()} bytes)")
    }
}

@DisableCachingByDefault(because = "Generates a fresh random Ed25519 signing keypair")
abstract class GenerateSigningKeyTask : DefaultTask() {
    @get:Input abstract val keyOutputPath: Property<String>

    @TaskAction
    fun generate() {
        val kp = Ed25519Signer.generateKeyPair()
        val priv = File(keyOutputPath.get())
        priv.parentFile?.mkdirs()
        priv.writeText(kp.encodePrivate() + "\n", StandardCharsets.UTF_8)
        val pub = File(priv.path + ".pub")
        pub.writeText(kp.encodePublic() + "\n", StandardCharsets.UTF_8)
        logger.lifecycle("[SolarSim] Generated Ed25519 keypair:")
        logger.lifecycle("  Private: ${priv.absolutePath} (KEEP SECRET — never commit!)")
        logger.lifecycle("  Public:  ${pub.absolutePath}")
        logger.lifecycle("  Fingerprint: ${kp.fingerprint()}")
    }
}

@DisableCachingByDefault(because = "Launches an interactive local dedicated server process")
abstract class RunDevServerTask : DefaultTask() {
    @get:Input @get:Optional abstract val serverJar: Property<String>
    @get:Input abstract val serverDataDir: Property<String>
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val modOutputDir: DirectoryProperty

    @TaskAction
    fun runServer() {
        val jar = serverJar.orNull?.trim().orEmpty()
        if (jar.isEmpty() || !File(jar).isFile) {
            throw GradleException("Configure solarsim.dev.serverJar to point to SolarSimServer.jar")
        }
        val cmd = listOf(
            "java", "-Djava.awt.headless=true", "-Xmx1g",
            "-jar", File(jar).absolutePath,
            "--game",
            "--data", File(serverDataDir.get()).absolutePath,
            "--mod-dev-dir", modOutputDir.get().asFile.absolutePath
        )
        logger.lifecycle("[SolarSim] Launching dev server: ${cmd.joinToString(" ")}")
        val exit = ProcessBuilder(cmd).inheritIO().start().waitFor()
        if (exit != 0) throw GradleException("Dev server exited with code $exit")
    }
}

@DisableCachingByDefault(because = "Launches an interactive local desktop game process")
abstract class RunDevDesktopTask : DefaultTask() {
    @get:Input @get:Optional abstract val desktopCommand: Property<String>
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val modOutputDir: DirectoryProperty

    @TaskAction
    fun runDesktop() {
        val exe = desktopCommand.orNull?.trim().orEmpty()
        if (exe.isEmpty()) {
            throw GradleException("Configure solarsim.dev.desktopCommand to point to SolarSimCiv.exe or desktop jar")
        }
        val cmd = if (exe.endsWith(".jar")) {
            listOf("java", "-jar", File(exe).absolutePath, "--mod-dev-dir", modOutputDir.get().asFile.absolutePath)
        } else {
            listOf(File(exe).absolutePath, "--mod-dev-dir", modOutputDir.get().asFile.absolutePath)
        }
        val exit = ProcessBuilder(cmd).inheritIO().start().waitFor()
        if (exit != 0) throw GradleException("Dev desktop exited with code $exit")
    }
}

@DisableCachingByDefault(because = "Deploys mod archive to an external Android device via ADB")
abstract class DeployDevAndroidTask : DefaultTask() {
    @get:Input abstract val adbPath: Property<String>
    @get:Input abstract val androidPackage: Property<String>
    @get:InputFileCompat @get:PathSensitive(PathSensitivity.NAME_ONLY) abstract val modArchive: RegularFileProperty

    @TaskAction
    fun deploy() {
        val modFile = modArchive.get().asFile
        val pkg = androidPackage.get()
        val adb = adbPath.get()
        val remoteDir = "/sdcard/Android/data/$pkg/files/mod-dev"
        fun runAdb(vararg args: String) {
            val cmd = listOf(adb) + args
            logger.lifecycle("> ${cmd.joinToString(" ")}")
            val code = ProcessBuilder(cmd).inheritIO().start().waitFor()
            if (code != 0) throw GradleException("adb command failed ($code): ${cmd.joinToString(" ")}")
        }
        runAdb("shell", "mkdir", "-p", remoteDir)
        runAdb("push", modFile.absolutePath, "$remoteDir/${modFile.name}")
        runAdb("shell", "am", "start", "-n", "$pkg/.MainActivity", "--ez", "solarsim_mod_dev_reload", "true")
        logger.lifecycle("[SolarSim] Deployed ${modFile.name} to Android dev folder.")
    }
}

typealias InputFileCompat = org.gradle.api.tasks.InputFile
