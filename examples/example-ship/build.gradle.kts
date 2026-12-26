plugins { id("net.notaglitch.solarsim.mod") }

solarsim {
    modId.set("example_ship")
    modName.set("Example: Ice Hauler")
    modVersion.set("1.0.0")
    description.set("A technology, and the ship it unlocks: with its own model, and a hold of ice whenever it arrives somewhere. Works on every platform.")
    authors.set(listOf("SolarSim Team"))
    dataGenerator.set("com.example.ship.datagen.Hauler")
}
