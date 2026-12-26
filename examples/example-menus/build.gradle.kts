plugins { id("net.notaglitch.solarsim.mod") }

solarsim {
    modId.set("example_menus")
    modName.set("Example: Menus")
    modVersion.set("1.0.0")
    side.set("client")
    platforms.set(listOf("android", "desktop")) // Java; for screens on Apple devices and Xbox, write them as a script
    description.set("A captain's log: a button on the title screen, a screen of its own, a display over the game, a key and a dialog.")
    authors.set(listOf("SolarSim Team"))
    clientEntrypoint.set("com.example.menus.CaptainsLog")
    allowedPackages.set(listOf("com.example.menus"))
}
