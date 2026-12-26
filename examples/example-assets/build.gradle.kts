plugins { id("net.notaglitch.solarsim.mod") }

solarsim {
    modId.set("example_assets")
    modName.set("Example: Assets")
    modVersion.set("1.0.0")
    side.set("client") // it only changes how things look and sound, so a server needn't have it
    description.set("A new look for the survey ship, a new credits icon and a new launch sound. Works on every platform.")
    authors.set(listOf("SolarSim Team"))
    dataGenerator.set("com.example.assets.datagen.Art")
}
