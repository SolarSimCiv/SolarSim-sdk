package net.notaglitch.solarsim.ide.wizard

import java.io.File

/**
 * Declarative JSON that every new .ssmod ships. JVM/Android run this plus an
 * optional Java entrypoint; TeaVM consoles run this pack only.
 */
object HybridContentPack {
    fun write(resDir: File, modId: String) {
        writeJson(
            File(resDir, "data/resources/sample_alloy.json"),
            """
            {
              "id": "$modId:sample_alloy",
              "name": "Sample Alloy",
              "shortCode": "ALY",
              "color": "#FF66C8FF",
              "startingAmount": 10.0,
              "tradeValue": 2.0,
              "hudVisible": true,
              "defaultDailyPerColony": 0.25
            }
            """.trimIndent()
        )
        writeJson(
            File(resDir, "data/techs/sample_alloy_forging.json"),
            """
            {
              "id": "$modId:sample_alloy_forging",
              "name": "Sample Alloy Forging",
              "description": "Unlocks the sample survey craft. Runs on every platform from this JSON.",
              "era": 1,
              "scienceCost": 40,
              "prerequisites": [],
              "unlocksCraft": ["$modId:sample_surveyor"],
              "modifiers": {
                "SCIENCE_RATE_MULT": 1.05
              }
            }
            """.trimIndent()
        )
        writeJson(
            File(resDir, "data/craft/sample_surveyor.json"),
            """
            {
              "id": "$modId:sample_surveyor",
              "name": "Sample Surveyor",
              "description": "Starter survey craft defined entirely in JSON.",
              "requiredTech": "$modId:sample_alloy_forging",
              "hull": 80,
              "speed": 1.4,
              "orbitalStation": false,
              "costs": {
                "solarsim:structurals": 40,
                "$modId:sample_alloy": 5
              },
              "upkeep": {
                "solarsim:credits": 1
              },
              "dailyProduction": {
                "solarsim:science": 1
              }
            }
            """.trimIndent()
        )
        writeJson(
            File(resDir, "data/species/sample_colonists.json"),
            """
            {
              "id": "$modId:sample_colonists",
              "name": "Sample Colonists",
              "description": "Hybrid-pack species so consoles and JVM hosts share the same start.",
              "accentColor": "#FF66C8FF",
              "zoneFit": {
                "ocean": 0.4,
                "land": 0.8,
                "rock": 0.5
              },
              "worldTypeFit": {
                "terran": 0.9,
                "desert": 0.6,
                "ocean": 0.45,
                "rocky": 0.5
              },
              "modifiers": {
                "SCIENCE_RATE_MULT": 1.02
              }
            }
            """.trimIndent()
        )
        writeJson(
            File(resDir, "data/events/sample_signal.json"),
            """
            {
              "id": "$modId:sample_signal",
              "title": "Sample Signal",
              "body": "A faint carrier from the outer system. This event is data-only and loads on TeaVM consoles.",
              "weight": 1.0,
              "minDay": 5,
              "choices": [
                {
                  "id": "log",
                  "label": "Log it",
                  "outcomeText": "You archive the carrier.",
                  "resourceDeltas": { "$modId:sample_alloy": 1.0 }
                },
                {
                  "id": "ignore",
                  "label": "Ignore",
                  "outcomeText": "The signal fades."
                }
              ]
            }
            """.trimIndent()
        )
        writeJson(
            File(resDir, "data/rules/daily_alloy_bonus.json"),
            """
            {
              "id": "$modId:daily_alloy_bonus",
              "name": "Daily Alloy Stipend",
              "trigger": "day_elapsed",
              "condition": { "everyDays": 10, "minDay": 10 },
              "actions": [
                { "type": "add_resource", "targetId": "$modId:sample_alloy", "amount": 5.0 },
                { "type": "toast", "message": "Received +5 Sample Alloy stipend!" }
              ]
            }
            """.trimIndent()
        )
        writeJson(
            File(resDir, "data/lore/sample_briefing.json"),
            """
            {
              "id": "$modId:sample_briefing",
              "category": "Briefing",
              "title": "Hybrid Pack",
              "body": "This .ssmod is JSON-first. Java entrypoints run only on Android, Desktop, and Dedicated Server."
            }
            """.trimIndent()
        )
    }

    private fun writeJson(file: File, body: String) {
        file.parentFile.mkdirs()
        file.writeText(body + "\n")
    }
}
