plugins { id("net.notaglitch.solarsim.mod") }

solarsim {
    modId.set("example_server_admin")
    modName.set("Example Server Admin")
    modVersion.set("1.0.0")
    side.set("server")
    platforms.set(listOf("server"))
    description.set("Adds /motd, /gift and a welcome message. Players can join without installing this mod.")
    authors.set(listOf("SolarSim Team"))
    serverEntrypoint.set("com.example.serveradmin.ServerAdminMod")
    allowedPackages.set(listOf("com.example.serveradmin"))
}
