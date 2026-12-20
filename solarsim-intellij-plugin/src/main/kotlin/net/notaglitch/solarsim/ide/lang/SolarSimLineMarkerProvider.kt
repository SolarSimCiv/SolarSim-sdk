package net.notaglitch.solarsim.ide.lang

import com.intellij.codeInsight.daemon.LineMarkerInfo
import com.intellij.codeInsight.daemon.LineMarkerProvider
import com.intellij.icons.AllIcons
import com.intellij.openapi.editor.markup.GutterIconRenderer
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiMethod

/** Adds gutter icons for {@code @SubscribeEvent} and {@code @Command} methods. */
class SolarSimLineMarkerProvider : LineMarkerProvider {
    override fun getLineMarkerInfo(element: PsiElement): LineMarkerInfo<*>? {
        val method = element as? PsiMethod ?: return null
        val id = method.nameIdentifier ?: return null
        if (method.hasAnnotation("net.notaglitch.solarsim.api.event.SubscribeEvent")) {
            return LineMarkerInfo(
                id,
                id.textRange,
                AllIcons.Nodes.MethodReference,
                { "SolarSim Event Handler: ${method.name}" },
                null,
                GutterIconRenderer.Alignment.LEFT
            ) { "SolarSim Event Handler" }
        }
        if (method.hasAnnotation("net.notaglitch.solarsim.api.server.Command")) {
            return LineMarkerInfo(
                id,
                id.textRange,
                AllIcons.Actions.Execute,
                { "SolarSim Slash Command: ${method.name}" },
                null,
                GutterIconRenderer.Alignment.LEFT
            ) { "SolarSim Slash Command" }
        }
        return null
    }
}
