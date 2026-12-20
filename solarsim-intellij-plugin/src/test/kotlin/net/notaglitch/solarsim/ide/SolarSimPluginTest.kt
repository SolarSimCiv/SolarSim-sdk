package net.notaglitch.solarsim.ide

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import net.notaglitch.solarsim.ide.inspection.SolarSimSandboxInspection
import net.notaglitch.solarsim.ide.wizard.SolarSimModModuleBuilder
import java.io.File
import java.nio.file.Files

class SolarSimPluginTest : BasePlatformTestCase() {

    fun testSandboxInspectionFlagsForbiddenApis() {
        myFixture.addFileToProject("mod.json", "{\"id\":\"test_mod\",\"name\":\"Test\",\"version\":\"1.0.0\"}")
        myFixture.addFileToProject("java/io/File.java", "package java.io; public class File { public File(String p) {} }")
        myFixture.enableInspections(SolarSimSandboxInspection())
        myFixture.configureByText(
            "EvilMod.java",
            """
            <error descr="SolarSim Sandbox: 'java.io.File' is forbidden. Use ctx.storage() (ModStorage) instead of direct filesystem access.">import java.io.File;</error>

            public class EvilMod {
                public <error descr="SolarSim Sandbox: 'native' (JNI) methods are strictly forbidden in SolarSim mods.">native</error> void pwn();
                public <error descr="SolarSim Sandbox: type 'java.io.File' is blocked. Use ctx.storage() (ModStorage) instead of direct filesystem access.">File</error> bad() {
                    return new <error descr="SolarSim Sandbox: constructing 'java.io.File' is blocked. Use ctx.storage() (ModStorage) instead of direct filesystem access.">File</error>("secret");
                }
            }
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }

    fun testWizardScaffoldsValidModProject() {
        val dir = Files.createTempDirectory("solarsim-wizard-test").toFile()
        try {
            SolarSimModModuleBuilder.scaffoldProject(
                dir, "Orbital Test", "orbital_test", "com.example.orbital", "1.0.0", "universal", true, true
            )
            assertTrue(File(dir, "build.gradle.kts").isFile)
            assertTrue(File(dir, "src/main/resources/mod.json").isFile)
            assertTrue(File(dir, "src/main/java/com/example/orbital/OrbitalTestMod.java").isFile)
            assertTrue(File(dir, "src/main/resources/data/resources/sample_alloy.json").isFile)
            assertTrue(File(dir, "src/main/resources/data/rules/daily_alloy_bonus.json").isFile)
            val manifestText = File(dir, "src/main/resources/mod.json").readText()
            assertTrue(manifestText.contains("\"id\": \"orbital_test\""))
        } finally {
            dir.deleteRecursively()
        }
    }
}
