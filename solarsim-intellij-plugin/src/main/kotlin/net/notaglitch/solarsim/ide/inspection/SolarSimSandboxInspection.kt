package net.notaglitch.solarsim.ide.inspection

import com.intellij.codeInspection.AbstractBaseJavaLocalInspectionTool
import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.project.Project
import com.intellij.psi.JavaElementVisitor
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.PsiImportStatement
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiModifier
import com.intellij.psi.PsiNewExpression
import com.intellij.psi.PsiTypeElement
import net.notaglitch.solarsim.sandbox.SandboxPolicy

/**
 * Real-time Java editor inspection powered by the exact same {@link SandboxPolicy} enforced at
 * build time and runtime across Desktop, Dedicated Server, and Android.
 */
class SolarSimSandboxInspection : AbstractBaseJavaLocalInspectionTool() {
    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        val project = holder.project
        if (!isSolarSimModProject(project)) {
            return PsiElementVisitor.EMPTY_VISITOR
        }
        return object : JavaElementVisitor() {
            override fun visitImportStatement(statement: PsiImportStatement) {
                if (statement.isOnDemand) return
                val qname = statement.qualifiedName ?: return
                if (!isSdkAllowed(qname, project)) {
                    holder.registerProblem(
                        statement,
                        "SolarSim Sandbox: '$qname' is forbidden. ${SandboxPolicy.replacementHint(qname)}",
                        SdkHintQuickFix("See SolarSim SDK replacement hint", SandboxPolicy.replacementHint(qname))
                    )
                }
            }

            override fun visitNewExpression(expression: PsiNewExpression) {
                val cls = expression.classReference?.resolve() as? com.intellij.psi.PsiClass ?: return
                val qname = cls.qualifiedName ?: return
                if (!isSdkAllowed(qname, project)) {
                    holder.registerProblem(
                        expression.classReference ?: expression,
                        "SolarSim Sandbox: constructing '$qname' is blocked. ${SandboxPolicy.replacementHint(qname)}",
                        SdkHintQuickFix("Replace with safe SolarSim API", SandboxPolicy.replacementHint(qname))
                    )
                }
            }

            override fun visitMethodCallExpression(expression: PsiMethodCallExpression) {
                val method = expression.resolveMethod() ?: return
                val owner = method.containingClass?.qualifiedName ?: return
                val methodName = method.name
                if (owner.startsWith("java.") || owner.startsWith("javax.") || owner.startsWith("android.")
                    || owner.startsWith("androidx.") || owner.startsWith("sun.") || owner.startsWith("com.sun.")
                    || owner.startsWith("jdk.")
                ) {
                    val internal = owner.replace('.', '/')
                    if (!SandboxPolicy.isMethodAllowed(internal, methodName, emptySet(), emptySet())) {
                        holder.registerProblem(
                            expression.methodExpression,
                            "SolarSim Sandbox: '$owner.$methodName()' is blocked. ${SandboxPolicy.replacementHint(internal)}",
                            SdkHintQuickFix("View SDK alternative", SandboxPolicy.replacementHint(internal))
                        )
                    }
                }
            }

            override fun visitMethod(method: PsiMethod) {
                if (method.hasModifierProperty(PsiModifier.NATIVE)) {
                    val modifier = method.modifierList.findModifier(PsiModifier.NATIVE) ?: method.nameIdentifier ?: method
                    holder.registerProblem(
                        modifier,
                        "SolarSim Sandbox: 'native' (JNI) methods are strictly forbidden in SolarSim mods.",
                        RemoveNativeModifierQuickFix()
                    )
                }
            }

            override fun visitTypeElement(type: PsiTypeElement) {
                val qname = type.type.canonicalText.substringBefore('<').removeSuffix("[]")
                if (qname.startsWith("java.io.File") || qname.startsWith("java.nio.file.")
                    || qname.startsWith("java.net.") || qname.startsWith("javax.net.")
                    || qname.startsWith("android.") || qname.startsWith("java.awt.") || qname.startsWith("javax.swing.")
                ) {
                    if (!isSdkAllowed(qname, project)) {
                        holder.registerProblem(
                            type,
                            "SolarSim Sandbox: type '$qname' is blocked. ${SandboxPolicy.replacementHint(qname)}"
                        )
                    }
                }
            }
        }
    }

    private fun isSdkAllowed(dotClassName: String, project: Project): Boolean {
        if (!dotClassName.startsWith("java.") && !dotClassName.startsWith("javax.")
            && !dotClassName.startsWith("android.") && !dotClassName.startsWith("androidx.")
            && !dotClassName.startsWith("sun.") && !dotClassName.startsWith("com.sun.")
            && !dotClassName.startsWith("jdk.")
        ) {
            return true
        }
        return SandboxPolicy.isClassAllowed(dotClassName, emptySet(), emptySet())
    }

    private fun isSolarSimModProject(project: Project): Boolean {
        val base = project.basePath ?: return true
        val dir = java.io.File(base)
        if (java.io.File(dir, "src/main/resources/mod.json").isFile
            || java.io.File(dir, "build.gradle.kts").takeIf { it.isFile }?.readText()?.contains("solarsim") == true
            || java.io.File(dir, "build.gradle").takeIf { it.isFile }?.readText()?.contains("solarsim") == true
        ) {
            return true
        }
        return com.intellij.psi.search.FilenameIndex.getVirtualFilesByName(
            "mod.json", com.intellij.psi.search.GlobalSearchScope.projectScope(project)
        ).isNotEmpty()
    }
}

private fun com.intellij.psi.PsiModifierList.findModifier(modifier: String): PsiElement? {
    for (child in children) {
        if (child.text == modifier) return child
    }
    return null
}

class RemoveNativeModifierQuickFix : LocalQuickFix {
    override fun getFamilyName(): String = "Remove forbidden 'native' modifier"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val el = descriptor.psiElement
        val method = com.intellij.psi.util.PsiTreeUtil.getParentOfType(el, PsiMethod::class.java) ?: return
        method.modifierList.setModifierProperty(PsiModifier.NATIVE, false)
    }
}

class SdkHintQuickFix(
    private val title: String,
    private val hint: String
) : LocalQuickFix {
    override fun getFamilyName(): String = title
    override fun getName(): String = "$title ($hint)"
    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        // Displays actionable guidance; automatic refactoring depends on target mod context.
        com.intellij.notification.NotificationGroupManager.getInstance()
            .getNotificationGroup("SolarSim")
            ?.createNotification("SolarSim Sandbox Hint", hint, com.intellij.notification.NotificationType.INFORMATION)
            ?.notify(project)
    }
}
