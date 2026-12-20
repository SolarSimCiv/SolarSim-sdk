package net.notaglitch.solarsim.ide.lang

import com.intellij.codeInsight.completion.CompletionContributor
import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.completion.CompletionProvider
import com.intellij.codeInsight.completion.CompletionResultSet
import com.intellij.codeInsight.completion.CompletionType
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.PsiLiteralExpression
import com.intellij.util.ProcessingContext

/** Provides autocomplete for canonical {@code solarsim:*} resource, species, and craft IDs. */
class SolarSimIdCompletionContributor : CompletionContributor() {
    private val vanillaIds = listOf(
        "solarsim:credits" to "Resource (CR)",
        "solarsim:food" to "Resource (FOOD/NRG)",
        "solarsim:structurals" to "Resource (STRUCT)",
        "solarsim:volatiles" to "Resource (VOLAT)",
        "solarsim:exotics" to "Resource (EXO)",
        "solarsim:science" to "Resource (SCI)",
        "solarsim:aquatic" to "Species",
        "solarsim:terrestrial" to "Species",
        "solarsim:robotic" to "Species",
        "solarsim:station" to "Craft (Orbital Station)",
        "solarsim:survey" to "Craft (Survey Satellite)",
        "solarsim:lab" to "Craft (Orbital Lab)",
        "solarsim:relay" to "Craft (Comm Relay)",
        "solarsim:harvester" to "Craft (Gas Harvester)",
        "solarsim:ring_habitat" to "Craft (Ring Habitat)",
        "solarsim:starship" to "Craft (Colony Starship)",
        "solarsim:starbase" to "Craft (Star Base)",
        "solarsim:defense_platform" to "Craft (Defense Platform)"
    )

    init {
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement().inside(PsiLiteralExpression::class.java),
            object : CompletionProvider<CompletionParameters>() {
                override fun addCompletions(
                    parameters: CompletionParameters,
                    context: ProcessingContext,
                    result: CompletionResultSet
                ) {
                    val text = parameters.position.text
                    if (!text.contains("solarsim") && !text.contains(":")) return
                    for ((id, type) in vanillaIds) {
                        result.addElement(LookupElementBuilder.create(id).withTypeText(type))
                    }
                }
            }
        )
    }
}
