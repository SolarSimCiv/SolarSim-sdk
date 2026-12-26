plugins { id("net.notaglitch.solarsim.mod") }

solarsim {
    modId.set("example_client_hud")
    modName.set("Telemetry HUD")
    modVersion.set("1.0.0")
    side.set("client")
    platforms.set(listOf("android", "desktop"))
    description.set("Adds a clean client-side telemetry widget showing current day and system count.")
    authors.set(listOf("SolarSim Team"))
    clientEntrypoint.set("com.example.hud.TelemetryHudMod")
    allowedPackages.set(listOf("com.example.hud"))
}
