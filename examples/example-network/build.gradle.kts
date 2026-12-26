plugins { id("net.notaglitch.solarsim.mod") }

solarsim {
    modId.set("example_network")
    modName.set("Example: Beacons")
    modVersion.set("1.0.0")
    platforms.set(listOf("android", "desktop", "server")) // packets need Java
    capabilities.set(listOf("network"))
    description.set("Players point each other to star systems. Shows packets, commands, tasks, and what belongs on the host.")
    authors.set(listOf("SolarSim Team"))
    entrypoint.set("com.example.network.Beacons")
    allowedPackages.set(listOf("com.example.network"))
}
