package net.notaglitch.solarsim.gradle

import net.notaglitch.solarsim.sandbox.Ed25519Signer
import net.notaglitch.solarsim.sandbox.ModArchiveInspector
import org.gradle.testkit.runner.GradleRunner
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.nio.charset.StandardCharsets

class SolarSimGradlePluginTest {
    @Rule
    @JvmField
    val tmp = TemporaryFolder()

    @Test
    fun buildsUniversalSsmodAndOptionalJarWithoutAndroidSdk() {
        val projectDir = tmp.newFolder("sample-mod")
        val apiJar = File(System.getProperty("user.dir")).parentFile
            .resolve("solarsim-api/build/libs/solarsim-api-${System.getProperty("solarsim.sdk.version")}.jar")
        val sandboxJar = File(System.getProperty("user.dir")).parentFile
            .resolve("solarsim-sandbox/build/libs/solarsim-sandbox-${System.getProperty("solarsim.sdk.version")}.jar")
        assertTrue("Expected built solarsim-api jar at $apiJar", apiJar.isFile)
        assertTrue("Expected built solarsim-sandbox jar at $sandboxJar", sandboxJar.isFile)

        val kp = Ed25519Signer.generateKeyPair()
        val keyFile = File(projectDir, "author.key")
        keyFile.writeText(kp.encodePrivate(), StandardCharsets.UTF_8)

        File(projectDir, "settings.gradle.kts").writeText("rootProject.name = \"sample-mod\"\n")
        File(projectDir, "build.gradle.kts").writeText(
            """
            plugins {
                id("net.notaglitch.solarsim.mod")
            }
            solarsim {
                modId.set("sample_mod")
                modName.set("Sample Mod")
                modVersion.set("1.0.0")
                side.set("universal")
                entrypoint.set("com.example.SampleMod")
                authors.set(listOf("Tester"))
                allowedPackages.set(listOf("com.example"))
                alsoBuildJar.set(true)
                addApiDependency.set(false)
                signing {
                    keyFile.set("${keyFile.absolutePath.replace("\\", "\\\\")}")
                    signerLabel.set("Test Author")
                }
            }
            dependencies {
                compileOnly(files("${apiJar.absolutePath.replace("\\", "\\\\")}"))
            }
            """.trimIndent()
        )
        val src = File(projectDir, "src/main/java/com/example/SampleMod.java")
        src.parentFile.mkdirs()
        src.writeText(
            """
            package com.example;
            import net.notaglitch.solarsim.api.ModContext;
            import net.notaglitch.solarsim.api.SolarSimMod;
            public class SampleMod implements SolarSimMod {
                @Override
                public void onLoad(ModContext ctx) {
                    ctx.logger().info("Sample mod loaded on " + ctx.platform());
                }
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments("buildMod", "--stacktrace")
            .build()
        assertTrue(result.output.contains("Compiled & sandbox-verified"))

        val ssmod = File(projectDir, "build/libs/sample_mod-1.0.0.ssmod")
        val jar = File(projectDir, "build/libs/sample_mod-1.0.0.jar")
        assertTrue("Expected .ssmod output", ssmod.isFile)
        assertTrue("Expected optional .jar output", jar.isFile)

        val inspection = ModArchiveInspector.inspect(ssmod.readBytes(), true, true)
        assertTrue("Violations: ${inspection.violations()}", inspection.passed())
        assertTrue("Must contain JVM classes", inspection.hasJvmClasses())
        assertTrue("Must contain Android classes.dex", inspection.hasDexBytecode())
        assertEquals("0.8.8c8.7-snapshot2", inspection.manifest().minGameVersion())
        assertTrue(inspection.manifest().supportsAndroid() && inspection.manifest().supportsDesktop() && inspection.manifest().supportsServer())
        assertEquals(ModArchiveInspector.SignatureStatus.VALID_SIGNED, inspection.signatureStatus())
        assertEquals(kp.fingerprint(), inspection.signerFingerprint())
    }

    @Test
    fun desktopOnlyModSkipsDexCompilation() {
        val projectDir = tmp.newFolder("desktop-only-mod")
        val apiJar = File(System.getProperty("user.dir")).parentFile
            .resolve("solarsim-api/build/libs/solarsim-api-${System.getProperty("solarsim.sdk.version")}.jar")
        assertTrue("Expected built solarsim-api jar at $apiJar", apiJar.isFile)

        File(projectDir, "settings.gradle.kts").writeText("rootProject.name = \"desktop-only-mod\"\n")
        File(projectDir, "build.gradle.kts").writeText(
            """
            plugins {
                id("net.notaglitch.solarsim.mod")
            }
            solarsim {
                modId.set("desk_only")
                modName.set("Desktop Only")
                modVersion.set("1.0.0")
                side.set("client")
                platforms.set(listOf("desktop"))
                entrypoint.set("com.example.DeskMod")
                allowedPackages.set(listOf("com.example"))
                addApiDependency.set(false)
            }
            dependencies {
                compileOnly(files("${apiJar.absolutePath.replace("\\", "\\\\")}"))
            }
            """.trimIndent()
        )
        val src = File(projectDir, "src/main/java/com/example/DeskMod.java")
        src.parentFile.mkdirs()
        src.writeText(
            """
            package com.example;
            import net.notaglitch.solarsim.api.ModContext;
            import net.notaglitch.solarsim.api.SolarSimMod;
            public class DeskMod implements SolarSimMod {
                @Override public void onLoad(ModContext ctx) {}
            }
            """.trimIndent()
        )

        GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments("buildMod", "--stacktrace")
            .build()

        val ssmod = File(projectDir, "build/libs/desk_only-1.0.0.ssmod")
        assertTrue(ssmod.isFile)
        val inspection = ModArchiveInspector.inspect(ssmod.readBytes(), true, true)
        assertTrue("Violations: ${inspection.violations()}", inspection.passed())
        assertTrue("Must contain JVM classes", inspection.hasJvmClasses())
        assertFalse("Desktop-only mod must skip Android classes.dex", inspection.hasDexBytecode())
        assertTrue(inspection.manifest().supportsDesktop())
        assertFalse(inspection.manifest().supportsAndroid())
        assertFalse(inspection.manifest().supportsServer())
        assertEquals("0.8.8c8.7-snapshot2", inspection.manifest().minGameVersion())
    }

    @Test
    fun consoleDataOnlyModBuildsAndValidatesRulesWithoutDex() {
        val projectDir = tmp.newFolder("console-data-mod")
        File(projectDir, "settings.gradle.kts").writeText("rootProject.name = \"console-data-mod\"\n")
        File(projectDir, "build.gradle.kts").writeText(
            """
            plugins {
                id("net.notaglitch.solarsim.mod")
            }
            solarsim {
                modId.set("console_pack")
                modName.set("Console Data Pack")
                modVersion.set("1.0.0")
                side.set("universal")
                platforms.set(listOf("ios", "tvos", "xbox", "vita", "wii"))
                addApiDependency.set(false)
            }
            """.trimIndent()
        )
        val ruleFile = File(projectDir, "src/main/resources/data/rules/bonus.json")
        ruleFile.parentFile.mkdirs()
        ruleFile.writeText(
            """
            {
              "id": "console_pack:bonus",
              "name": "Cycle Bonus",
              "trigger": "day_elapsed",
              "condition": { "everyDays": 5, "minDay": 5 },
              "actions": [
                { "type": "toast", "message": "Cycle bonus active!" }
              ]
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments("buildMod", "--stacktrace")
            .build()
        assertTrue(result.output.contains("1 rule file(s)"))

        val ssmod = File(projectDir, "build/libs/console_pack-1.0.0.ssmod")
        assertTrue(ssmod.isFile)
        val inspection = ModArchiveInspector.inspect(ssmod.readBytes(), true, true)
        assertTrue("Violations: ${inspection.violations()}", inspection.passed())
        assertFalse("Console data-only mod must not emit classes.dex", inspection.hasDexBytecode())
        assertTrue(inspection.manifest().supportsWii() && inspection.manifest().supportsVita()
            && inspection.manifest().supportsXbox() && inspection.manifest().supportsIos()
            && inspection.manifest().supportsTvos())
    }

    @Test
    fun nativePlatformsWithoutHybridJsonFailVerification() {
        val projectDir = tmp.newFolder("console-empty-mod")
        File(projectDir, "settings.gradle.kts").writeText("rootProject.name = \"console-empty-mod\"\n")
        File(projectDir, "build.gradle.kts").writeText(
            """
            plugins {
                id("net.notaglitch.solarsim.mod")
            }
            solarsim {
                modId.set("empty_pack")
                modName.set("Empty Pack")
                modVersion.set("1.0.0")
                side.set("client")
                platforms.set(listOf("wii", "vita"))
                addApiDependency.set(false)
            }
            """.trimIndent()
        )
        File(projectDir, "src/main/resources").mkdirs()

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments("buildMod", "--stacktrace")
            .buildAndFail()
        assertTrue(result.output.contains("cannot run JVM/DEX bytecode"))
    }

    @Test
    fun badAssetsAndVisualsStopTheBuild() {
        val dir = tmp.newFolder("art-mod")
        File(dir, "settings.gradle.kts").writeText("rootProject.name = \"art-mod\"\n")
        File(dir, "build.gradle.kts").writeText(
            """
            plugins {
                id("net.notaglitch.solarsim.mod")
            }
            solarsim {
                modId.set("art_mod")
                modName.set("Art Mod")
                modVersion.set("1.0.0")
                side.set("universal")
                platforms.set(listOf("ios", "wii"))
                addApiDependency.set(false)
            }
            """.trimIndent()
        )
        val res = File(dir, "src/main/resources")
        val visuals = File(res, "data/visuals/v.json")
        val icon = File(res, "assets/coin.png")
        visuals.parentFile.mkdirs()
        icon.parentFile.mkdirs()
        val png = java.io.ByteArrayOutputStream()
        javax.imageio.ImageIO.write(java.awt.image.BufferedImage(32, 32, java.awt.image.BufferedImage.TYPE_INT_ARGB), "png", png)
        fun run() = GradleRunner.create().withProjectDir(dir).withPluginClasspath().withArguments("verifyModSandbox")

        icon.writeBytes(png.toByteArray())
        visuals.writeText("""{"type":"icon","target":"solarsim:credits","image":"coin.png"}""")
        val good = run().build().output
        assertTrue(good, good.contains("1 asset(s)"))

        visuals.writeText("""{"type":"icon","target":"solarsim:credits","image":"gone.png"}""")
        val missing = run().buildAndFail().output
        assertTrue(missing, missing.contains("assets/gone.png', which doesn't exist"))

        visuals.writeText("""{"type":"hat","target":"solarsim:credits"}""")
        val wrong = run().buildAndFail().output
        assertTrue(wrong, wrong.contains("Invalid visuals file"))

        visuals.delete()
        icon.writeText("not a picture")
        val damaged = run().buildAndFail().output
        assertTrue(damaged, damaged.contains("assets/coin.png' can't be used"))
    }

    @Test
    fun javaOnlyChangeRebuildsThePackage() {
        val dir = tmp.newFolder("change-mod")
        File(dir, "settings.gradle.kts").writeText("rootProject.name = \"change-mod\"\n")
        File(dir, "build.gradle.kts").writeText(
            """
            plugins {
                id("net.notaglitch.solarsim.mod")
            }
            solarsim {
                modId.set("change_mod")
                modName.set("Change Mod")
                modVersion.set("1.0.0")
                side.set("universal")
                allowedPackages.set(listOf("com.example"))
                addApiDependency.set(false)
            }
            """.trimIndent()
        )
        val src = File(dir, "src/main/java/com/example/Greeting.java")
        src.parentFile.mkdirs()
        fun write(text: String) = src.writeText("package com.example;\npublic class Greeting { public String text() { return \"$text\"; } }\n")
        fun outcome() = GradleRunner.create().withProjectDir(dir).withPluginClasspath().withArguments("buildMod")
            .build().task(":buildMod")!!.outcome
        val pack = File(dir, "build/libs/change_mod-1.0.0.ssmod")
        fun classText(): String = java.util.zip.ZipFile(pack).use { z ->
            String(z.getInputStream(z.getEntry("com/example/Greeting.class")).readBytes(), StandardCharsets.ISO_8859_1)
        }

        write("before")
        assertEquals(org.gradle.testkit.runner.TaskOutcome.SUCCESS, outcome())
        assertTrue(classText().contains("before"))
        assertEquals(org.gradle.testkit.runner.TaskOutcome.UP_TO_DATE, outcome())

        write("after")
        assertEquals(org.gradle.testkit.runner.TaskOutcome.SUCCESS, outcome())
        assertTrue(classText().contains("after"))
    }
}
