package net.notaglitch.solarsim.ide.lang

import com.intellij.json.psi.JsonProperty
import com.intellij.json.psi.JsonStringLiteral
import com.intellij.openapi.util.TextRange
import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiReference
import com.intellij.psi.PsiReferenceBase
import com.intellij.psi.PsiReferenceContributor
import com.intellij.psi.PsiReferenceProvider
import com.intellij.psi.PsiReferenceRegistrar
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.util.ProcessingContext

/** Enables Ctrl+Click navigation from mod.json entrypoint class strings to Java classes. */
class ModJsonEntrypointReferenceContributor : PsiReferenceContributor() {
    private val entryKeys = setOf("entrypoint", "clientEntrypoint", "serverEntrypoint")

    override fun registerReferenceProviders(registrar: PsiReferenceRegistrar) {
        registrar.registerReferenceProvider(
            PlatformPatterns.psiElement(JsonStringLiteral::class.java),
            object : PsiReferenceProvider() {
                override fun getReferencesByElement(element: PsiElement, context: ProcessingContext): Array<PsiReference> {
                    val file = element.containingFile?.name ?: return PsiReference.EMPTY_ARRAY
                    if (file != "mod.json") return PsiReference.EMPTY_ARRAY
                    val prop = element.parent as? JsonProperty ?: return PsiReference.EMPTY_ARRAY
                    if (prop.name !in entryKeys) return PsiReference.EMPTY_ARRAY
                    val lit = element as JsonStringLiteral
                    val fqn = lit.value
                    if (fqn.isBlank()) return PsiReference.EMPTY_ARRAY
                    val range = TextRange(1, (lit.textLength - 1).coerceAtLeast(1))
                    return arrayOf(object : PsiReferenceBase<JsonStringLiteral>(lit, range, false) {
                        override fun resolve(): PsiElement? =
                            JavaPsiFacade.getInstance(lit.project).findClass(fqn, GlobalSearchScope.projectScope(lit.project))
                    })
                }
            }
        )
    }
}
