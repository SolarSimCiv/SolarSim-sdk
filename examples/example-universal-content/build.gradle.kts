plugins { id("net.notaglitch.solarsim.mod") }

solarsim {
    modId.set("example_content")
    modName.set("Example: Content")
    modVersion.set("1.0.0")
    side.set("universal")
    platforms.set(listOf("android", "desktop", "server", "ios", "tvos", "xbox", "vita", "wii"))
    description.set("Adds an Antimatter resource, technology and cruiser, the Crystalline species, and rules that work on every platform.")
    authors.set(listOf("SolarSim Team"))
    entrypoint.set("com.example.content.AntimatterMod")
    allowedPackages.set(listOf("com.example.content"))
}
