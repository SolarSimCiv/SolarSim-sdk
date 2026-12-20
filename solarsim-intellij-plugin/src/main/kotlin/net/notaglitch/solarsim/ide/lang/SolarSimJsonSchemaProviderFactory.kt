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
        schemaProvider("SolarSim Rule", "/schemas/rule.schema.json") { it.path.contains("/data/rules/") && it.extension == "json" }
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
