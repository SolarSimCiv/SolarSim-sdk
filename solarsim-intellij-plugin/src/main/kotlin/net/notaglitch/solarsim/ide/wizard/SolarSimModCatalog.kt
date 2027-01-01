package net.notaglitch.solarsim.ide.wizard

/**
 * Game + SDK versions the New Project wizard may target.
 * Hybrid JSON (all 8 platforms) shipped with 0.8.8c8.7-snapshot1; older Civ
 * builds are omitted until the next snapshot that carries the same loader.
 */
object SolarSimModCatalog {
    const val API_VERSION = "0.3.0"
    const val GAME_090 = "0.9.0"
    const val SDK_090 = "0.3.0-0.9.0"
    const val GAME_C87 = "0.8.8c8.7"
    const val SDK_C87 = "0.2.0-0.8.8c8.7"
    const val GAME_C87_SNAPSHOT8 = "0.8.8c8.7-snapshot8"
    const val SDK_C87_SNAPSHOT8 = "0.2.0-0.8.8c8.7-snapshot8"
    const val GAME_C87_SNAPSHOT7 = "0.8.8c8.7-snapshot7"
    const val SDK_C87_SNAPSHOT7 = "0.2.0-0.8.8c8.7-snapshot7"
    const val GAME_C87_SNAPSHOT6 = "0.8.8c8.7-snapshot6"
    const val SDK_C87_SNAPSHOT6 = "0.2.0-0.8.8c8.7-snapshot6"
    const val GAME_C87_SNAPSHOT5 = "0.8.8c8.7-snapshot5"
    const val SDK_C87_SNAPSHOT5 = "0.2.0-0.8.8c8.7-snapshot5"
    const val GAME_C87_SNAPSHOT4 = "0.8.8c8.7-snapshot4"
    const val SDK_C87_SNAPSHOT4 = "0.2.0-0.8.8c8.7-snapshot4"
    const val GAME_C87_SNAPSHOT3 = "0.8.8c8.7-snapshot3"
    const val SDK_C87_SNAPSHOT3 = "0.1.2-0.8.8c8.7-snapshot3"
    const val GAME_C87_SNAPSHOT2 = "0.8.8c8.7-snapshot2"
    const val SDK_C87_SNAPSHOT2 = "0.1.2-0.8.8c8.7-snapshot2"
    const val GAME_C87_SNAPSHOT1 = "0.8.8c8.7-snapshot1"
    const val SDK_C87_SNAPSHOT1 = "0.1.1-0.8.8c8.7-snapshot1"

    data class GameTarget(val gameVersion: String, val sdkVersion: String, val label: String) {
        override fun toString(): String = label
    }

    val targets: List<GameTarget> = listOf(
        GameTarget(
            GAME_090,
            SDK_090,
            "0.9.0  (SDK 0.3.0, hybrid .ssmod)"
        ),
        GameTarget(
            GAME_C87,
            SDK_C87,
            "0.8.8c8.7  (SDK 0.2.0, hybrid .ssmod)"
        ),
        GameTarget(
            GAME_C87_SNAPSHOT8,
            SDK_C87_SNAPSHOT8,
            "0.8.8c8.7-snapshot8  (SDK 0.2.0, hybrid .ssmod)"
        ),
        GameTarget(
            GAME_C87_SNAPSHOT7,
            SDK_C87_SNAPSHOT7,
            "0.8.8c8.7-snapshot7  (SDK 0.2.0, hybrid .ssmod)"
        ),
        GameTarget(
            GAME_C87_SNAPSHOT6,
            SDK_C87_SNAPSHOT6,
            "0.8.8c8.7-snapshot6  (SDK 0.2.0, hybrid .ssmod)"
        ),
        GameTarget(
            GAME_C87_SNAPSHOT5,
            SDK_C87_SNAPSHOT5,
            "0.8.8c8.7-snapshot5  (SDK 0.2.0, hybrid .ssmod)"
        ),
        GameTarget(
            GAME_C87_SNAPSHOT4,
            SDK_C87_SNAPSHOT4,
            "0.8.8c8.7-snapshot4  (SDK 0.2.0, hybrid .ssmod)"
        ),
        GameTarget(
            GAME_C87_SNAPSHOT3,
            SDK_C87_SNAPSHOT3,
            "0.8.8c8.7-snapshot3  (SDK 0.1.2, hybrid .ssmod)"
        ),
        GameTarget(
            GAME_C87_SNAPSHOT2,
            SDK_C87_SNAPSHOT2,
            "0.8.8c8.7-snapshot2  (SDK 0.1.2, hybrid .ssmod)"
        ),
        GameTarget(
            GAME_C87_SNAPSHOT1,
            SDK_C87_SNAPSHOT1,
            "0.8.8c8.7-snapshot1  (SDK 0.1.1, hybrid .ssmod)"
        )
    )

    val default: GameTarget = targets.first()

    fun targetForGameVersion(gameVersion: String): GameTarget =
        targets.find { it.gameVersion == gameVersion } ?: default

    val allPlatforms: List<String> = listOf(
        "android", "desktop", "server", "ios", "tvos", "xbox", "vita", "wii"
    )

    val jvmPlatforms: List<String> = listOf("android", "desktop", "server")
    val nativePlatforms: List<String> = listOf("ios", "tvos", "xbox", "vita", "wii")

    fun defaultPlatformsForSide(side: String): List<String> = when (side.lowercase()) {
        "server" -> listOf("server")
        "client" -> listOf("android", "desktop", "ios", "tvos", "xbox", "vita", "wii")
        else -> allPlatforms
    }

    fun isJvmPlatform(id: String): Boolean = id in jvmPlatforms
}
