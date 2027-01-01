package net.notaglitch.solarsim.ide

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import net.notaglitch.solarsim.ide.inspection.SolarSimSandboxInspection
import net.notaglitch.solarsim.ide.wizard.SolarSimModModuleBuilder
import net.notaglitch.solarsim.api.sim.ModifierKey
import net.notaglitch.solarsim.api.json.ModJson
import net.notaglitch.solarsim.api.registry.*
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

    fun testWizardScaffoldsHybridModForAllEightPlatforms() {
        val dir = Files.createTempDirectory("solarsim-wizard-test").toFile()
        try {
            SolarSimModModuleBuilder.scaffoldProject(
                dir, "Orbital Test", "orbital_test", "com.example.orbital", "1.0.0", "universal", true
            )
            assertTrue(File(dir, "build.gradle.kts").isFile)
            val gradle = File(dir, "build.gradle.kts").readText()
            assertTrue(gradle.contains("version \"0.3.0-0.9.0\""))
            assertTrue(gradle.contains("minGameVersion.set(\"0.9.0\")"))
            assertTrue(gradle.contains("\"ios\", \"tvos\", \"xbox\", \"vita\", \"wii\""))
            assertTrue(File(dir, "src/main/resources/mod.json").isFile)
            assertTrue(File(dir, "src/main/java/com/example/orbital/OrbitalTestMod.java").isFile)
            assertTrue(File(dir, "src/main/resources/data/resources/sample_alloy.json").isFile)
            assertTrue(File(dir, "src/main/resources/data/techs/sample_alloy_forging.json").isFile)
            assertTrue(File(dir, "src/main/resources/data/craft/sample_surveyor.json").isFile)
            assertTrue(File(dir, "src/main/resources/data/species/sample_colonists.json").isFile)
            assertTrue(File(dir, "src/main/resources/data/events/sample_signal.json").isFile)
            assertTrue(File(dir, "src/main/resources/data/rules/daily_alloy_bonus.json").isFile)
            assertTrue(File(dir, "src/main/resources/data/lore/sample_briefing.json").isFile)
            val manifestText = File(dir, "src/main/resources/mod.json").readText()
            assertTrue(manifestText.contains("\"id\": \"orbital_test\""))
            assertTrue(manifestText.contains("\"minGameVersion\": \"0.9.0\""))
            assertTrue(manifestText.contains("\"entrypoint\": \"com.example.orbital.OrbitalTestMod\""))
        } finally {
            dir.deleteRecursively()
        }
    }

    fun testWizardSkipsJavaForNativeOnlyHybridPack() {
        val dir = Files.createTempDirectory("solarsim-wizard-native").toFile()
        try {
            SolarSimModModuleBuilder.scaffoldProject(
                dir, "Vita Pack", "vita_pack", "com.example.vita", "1.0.0", "client", false, true,
                listOf("ios", "tvos", "xbox", "vita", "wii"),
                "0.8.8c8.7",
                "0.2.0-0.8.8c8.7",
                includeJvmEntrypoint = false
            )
            assertFalse(File(dir, "src/main/java").exists())
            val manifestText = File(dir, "src/main/resources/mod.json").readText()
            assertFalse(manifestText.contains("entrypoint"))
            assertTrue(File(dir, "src/main/resources/data/rules/daily_alloy_bonus.json").isFile)
            val gradle = File(dir, "build.gradle.kts").readText()
            assertFalse(gradle.contains("entrypoint.set"))
            assertTrue(gradle.contains("platforms.set(listOf(\"ios\", \"tvos\", \"xbox\", \"vita\", \"wii\"))"))
        } finally {
            dir.deleteRecursively()
        }
    }

    /** Every definition in the examples and in a new project is right by the schemas, which list what the SDK itself takes. */
    fun testSchemasMatchTheSdk() {
        val dir = Files.createTempDirectory("solarsim-schemas").toFile()
        try {
            SolarSimModModuleBuilder.scaffoldProject(dir, "Orbital Test", "orbital_test", "com.example.orbital", "1.0.0", "universal", true)
            val examples = generateSequence(File("").absoluteFile) { it.parentFile }.map { File(it, "examples") }.first { it.isDirectory }
            var checked = 0
            for (root in listOf(dir, examples)) for (f in root.walkTopDown().onEnter { it.name != "build" }) {
                val path = f.invariantSeparatorsPath
                val kind = Regex("/data/(\\w+)/(?:.*/)?[^/]+\\.json$").find(path)?.groupValues?.get(1) ?: continue
                assertEquals(path, emptyList<String>(), problems(schema(SCHEMAS.getValue(kind)), ModJson.parse(f.readText()), ""))
                checked++
            }
            assertTrue("only $checked", checked >= 15)
        } finally {
            dir.deleteRecursively()
        }
        val mode = schema("gamemode")
        assertEquals(GameModeDef.CONDITIONS, allowed(mode, "victory", "type"))
        assertEquals(GameModeDef.SWITCHES, allowed(mode, "rules", "off"))
        assertEquals(WorldGenDef.STARS.toSet(), allowed(schema("worldgen"), "systems", "star"))
        assertEquals(WorldGenDef.WHERE, allowed(schema("worldgen"), "systems", "where"))
        assertEquals(Effect.types(), allowed(schema("quest"), "stages", "effects", "type"))
        assertEquals(Effect.types(), allowed(schema("event"), "choices", "effects", "type"))
        assertEquals(ModifierKey.values().map { it.name }.toSet(), allowed(schema("quest"), "stages", "effects", "key"))
        assertEquals(RuleDef.VALID_TRIGGERS, allowed(schema("rule"), "trigger"))
        assertEquals(RuleDef.VALID_ACTIONS, allowed(schema("rule"), "actions", "type"))
        val interior = at(schema("building"), "map", "interior")
        assertTrue("every room of the SDK is in the editor", InteriorDef.ROOMS.all { "\"$it\"" in ModJson.stringify(interior) })
        val policy = at(schema("role"), "policy").getValue("properties") as Map<*, *>
        assertEquals(RoleDef.POLICIES.keys, policy.keys)
        for ((k, p) in RoleDef.POLICIES) assertEquals(k, listOf(p.min(), p.max()), (policy[k] as Map<*, *>).let { listOf((it["minimum"] as Number).toDouble(), (it["maximum"] as Number).toDouble()) })
    }

    fun testSchemasPointOutMistakes() {
        fun wrong(kind: String, json: String) = assertFalse(json, problems(schema(kind), ModJson.parse(json), "").isEmpty())
        wrong("gamemode", """{"id":"x","victry":[]}""")
        wrong("gamemode", """{"id":"x","setup":{"stars":5}}""")
        wrong("quest", """{"id":"x"}""")
        wrong("worldgen", """{"id":"x","stars":{"green":2}}""")
        wrong("visual", """{"type":"picture"}""")
        wrong("age", """{"id":"x"}""")
        wrong("choice", """{"id":"x","group":"government"}""")
        wrong("atlas", """{"id":"x","layout":"spiral","parts":[]}""")
    }

    @Suppress("UNCHECKED_CAST")
    private fun schema(name: String): Map<String, Any?> =
        ModJson.parse(javaClass.getResource("/schemas/$name.schema.json")!!.readText()) as Map<String, Any?>

    @Suppress("UNCHECKED_CAST")
    private fun at(schema: Map<String, Any?>, vararg path: String): Map<String, Any?> = path.fold(schema) { s, key ->
        val v = (s.getValue("properties") as Map<String, Any?>).getValue(key) as Map<String, Any?>
        (v["items"] ?: v) as Map<String, Any?>
    }

    private fun allowed(schema: Map<String, Any?>, vararg path: String): Set<Any?> = (at(schema, *path).getValue("enum") as List<*>).toSet()

    /** the parts of JSON Schema that ours use */
    @Suppress("UNCHECKED_CAST")
    private fun problems(s: Map<String, Any?>, v: Any?, where: String): List<String> {
        val out = mutableListOf<String>()
        (s["anyOf"] as List<Map<String, Any?>>?)?.let { any -> if (any.none { problems(it, v, where).isEmpty() }) out += "$where fits none: " + any.map { problems(it, v, where) } }
        (s["enum"] as List<*>?)?.let { if (v !in it) out += "$where can't be $v" }
        when (s["type"]) {
            "string" -> if (v !is String) out += "$where must be text" else {
                (s["pattern"] as String?)?.let { if (!Regex(it).containsMatchIn(v)) out += "$where doesn't look right: $v" }
                (s["maxLength"] as Number?)?.let { if (v.length > it.toInt()) out += "$where is too long" }
            }
            "boolean" -> if (v !is Boolean) out += "$where must be true or false"
            "number", "integer" -> if (v !is Number || s["type"] == "integer" && v.toDouble() % 1 != 0.0) out += "$where must be a number" else {
                (s["minimum"] as Number?)?.let { if (v.toDouble() < it.toDouble()) out += "$where is below $it" }
                (s["maximum"] as Number?)?.let { if (v.toDouble() > it.toDouble()) out += "$where is above $it" }
            }
            "array" -> if (v !is List<*>) out += "$where must be a list" else v.forEachIndexed { i, x -> (s["items"] as Map<String, Any?>?)?.let { out += problems(it, x, "$where[$i]") } }
            "object" -> if (v !is Map<*, *>) out += "$where must be an object" else {
                (s["required"] as List<*>?)?.forEach { if (it !in v) out += "$where needs $it" }
                val known = s["properties"] as Map<String, Any?>? ?: emptyMap()
                val names = (s["propertyNames"] as Map<String, Any?>?)?.get("enum") as List<*>?
                for ((k, x) in v) {
                    val rest = s["additionalProperties"]
                    if (names != null && k !in names) out += "$where has no $k"
                    if (k in known) out += problems(known[k] as Map<String, Any?>, x, "$where.$k")
                    else if (rest == false) out += "$where has no $k"
                    else if (rest is Map<*, *>) out += problems(rest as Map<String, Any?>, x, "$where.$k")
                }
            }
        }
        return out
    }

    private companion object {
        /** by folder in data/ */
        val SCHEMAS = mapOf("resources" to "resource", "techs" to "tech", "craft" to "craft", "people" to "people", "species" to "species", "events" to "event", "rules" to "rule",
            "gamemodes" to "gamemode", "worldgen" to "worldgen", "roles" to "role", "civilizations" to "civilization", "natives" to "native", "ages" to "age", "choices" to "choice", "atlas" to "atlas", "quests" to "quest",
            "buildings" to "building", "lore" to "lore", "visuals" to "visual", "overrides" to "override", "research" to "research")
    }
}
