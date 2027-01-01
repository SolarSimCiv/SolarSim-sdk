package net.notaglitch.solarsim.ide.lang

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.jetbrains.jsonSchema.extension.JsonSchemaFileProvider
import com.jetbrains.jsonSchema.extension.JsonSchemaProviderFactory
import com.jetbrains.jsonSchema.extension.SchemaType

class SolarSimJsonSchemaProviderFactory : JsonSchemaProviderFactory {
    override fun getProviders(project: Project): List<JsonSchemaFileProvider> = listOf(
        schemaProvider("SolarSim mod.json", "/schemas/mod.schema.json") { it.name == "mod.json" },
        schemaProvider("SolarSim Tech", "/schemas/tech.schema.json") { it.path.contains("/data/techs/") && it.extension == "json" },
        schemaProvider("SolarSim Craft", "/schemas/craft.schema.json") { it.path.contains("/data/craft/") && it.extension == "json" },
        schemaProvider("SolarSim Species", "/schemas/species.schema.json") { it.path.contains("/data/species/") && it.extension == "json" },
        schemaProvider("SolarSim Resource", "/schemas/resource.schema.json") { it.path.contains("/data/resources/") && it.extension == "json" },
        schemaProvider("SolarSim Event", "/schemas/event.schema.json") { it.path.contains("/data/events/") && it.extension == "json" },
        schemaProvider("SolarSim Rule", "/schemas/rule.schema.json") { it.path.contains("/data/rules/") && it.extension == "json" },
        schemaProvider("SolarSim Game Mode", "/schemas/gamemode.schema.json") { it.path.contains("/data/gamemodes/") && it.extension == "json" },
        schemaProvider("SolarSim World Generation", "/schemas/worldgen.schema.json") { it.path.contains("/data/worldgen/") && it.extension == "json" },
        schemaProvider("SolarSim Role", "/schemas/role.schema.json") { it.path.contains("/data/roles/") && it.extension == "json" },
        schemaProvider("SolarSim Civilization", "/schemas/civilization.schema.json") { it.path.contains("/data/civilizations/") && it.extension == "json" },
        schemaProvider("SolarSim Native People", "/schemas/native.schema.json") { it.path.contains("/data/natives/") && it.extension == "json" },
        schemaProvider("SolarSim Age", "/schemas/age.schema.json") { it.path.contains("/data/ages/") && it.extension == "json" },
        schemaProvider("SolarSim Choice", "/schemas/choice.schema.json") { it.path.contains("/data/choices/") && it.extension == "json" },
        schemaProvider("SolarSim Technology Atlas", "/schemas/atlas.schema.json") { it.path.contains("/data/atlas/") && it.extension == "json" },
        schemaProvider("SolarSim Quest", "/schemas/quest.schema.json") { it.path.contains("/data/quests/") && it.extension == "json" },
        schemaProvider("SolarSim Research Galaxy", "/schemas/research.schema.json") { it.path.contains("/data/research/") && it.extension == "json" },
        schemaProvider("SolarSim People", "/schemas/people.schema.json") { it.path.contains("/data/people/") && it.extension == "json" },
        schemaProvider("SolarSim Building", "/schemas/building.schema.json") { it.path.contains("/data/buildings/") && it.extension == "json" },
        schemaProvider("SolarSim Lore", "/schemas/lore.schema.json") { it.path.contains("/data/lore/") && it.extension == "json" },
        schemaProvider("SolarSim Art and Sound", "/schemas/visual.schema.json") { it.path.contains("/data/visuals/") && it.extension == "json" },
        schemaProvider("SolarSim Override", "/schemas/override.schema.json") { it.path.contains("/data/overrides/") && it.extension == "json" }
    )

    private fun schemaProvider(
        displayName: String,
        resourcePath: String,
        matcher: (VirtualFile) -> Boolean
    ): JsonSchemaFileProvider = object : JsonSchemaFileProvider {
        override fun isAvailable(file: VirtualFile): Boolean = matcher(file)
        override fun getName(): String = displayName
        override fun getSchemaFile(): VirtualFile? = JsonSchemaProviderFactory.getResourceFile(javaClass, resourcePath)
        override fun getSchemaType(): SchemaType = SchemaType.embeddedSchema
    }
}
