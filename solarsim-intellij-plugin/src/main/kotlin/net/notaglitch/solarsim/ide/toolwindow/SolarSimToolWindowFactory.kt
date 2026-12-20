package net.notaglitch.solarsim.ide.toolwindow

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.content.ContentFactory
import com.intellij.util.ui.JBUI
import net.notaglitch.solarsim.api.ModManifest
import java.awt.BorderLayout
import java.awt.GridLayout
import java.io.File
import javax.swing.JButton
import javax.swing.JPanel
import javax.swing.JTextArea

class SolarSimToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val root = JPanel(BorderLayout(8, 8)).apply { border = JBUI.Borders.empty(10) }

        val infoLabel = JBLabel("Scanning mod.json...")
        val outputArea = JTextArea(12, 30).apply { isEditable = false }

        val modJsonFile = project.basePath?.let { File(it, "src/main/resources/mod.json") }
        if (modJsonFile != null && modJsonFile.isFile) {
            try {
                val m = ModManifest.fromJson(modJsonFile.readText())
                infoLabel.text = "<html><b>${m.name()}</b> (${m.id()} v${m.version()})<br/>Side: ${m.side()} | API: ${m.apiVersion()}</html>"
            } catch (e: Exception) {
                infoLabel.text = "Invalid mod.json: ${e.message}"
            }
        } else {
            infoLabel.text = "No src/main/resources/mod.json found in project."
        }

        fun runGradleTask(task: String) {
            outputArea.text = "Running $task...\n"
            ApplicationManager.getApplication().executeOnPooledThread {
                val base = project.basePath ?: return@executeOnPooledThread
                val isWin = System.getProperty("os.name").lowercase().contains("win")
                val cmd = GeneralCommandLine().withWorkDirectory(File(base))
                if (isWin) cmd.apply { exePath = "cmd.exe"; addParameters("/c", "gradlew.bat", task) }
                else cmd.apply { exePath = "sh"; addParameters("-c", "./gradlew $task") }
                val out = try {
                    CapturingProcessHandler(cmd).runProcess(180_000).let { "${it.stdout}\n${it.stderr}\nExit code: ${it.exitCode}" }
                } catch (e: Exception) {
                    "Failed to run $task: ${e.message}"
                }
                ApplicationManager.getApplication().invokeLater {
                    outputArea.text = out
                }
            }
        }

        val buttons = JPanel(GridLayout(0, 1, 4, 4)).apply {
            add(JButton("Build .ssmod (Dual JVM + DEX)").apply { addActionListener { runGradleTask("buildMod") } })
            add(JButton("Build .jar Archive").apply { addActionListener { runGradleTask("buildModJar") } })
            add(JButton("Verify Sandbox Bytecode").apply { addActionListener { runGradleTask("verifyModSandbox") } })
            add(JButton("Generate Ed25519 Signing Key").apply { addActionListener { runGradleTask("generateSigningKey") } })
            add(JButton("Run Dedicated Server").apply { addActionListener { runGradleTask("runDevServer") } })
            add(JButton("Run Desktop Client").apply { addActionListener { runGradleTask("runDevDesktop") } })
            add(JButton("Deploy to Android (ADB)").apply { addActionListener { runGradleTask("deployDevAndroid") } })
        }

        val top = JPanel(BorderLayout(0, 8))
        top.add(infoLabel, BorderLayout.NORTH)
        top.add(buttons, BorderLayout.CENTER)

        root.add(top, BorderLayout.NORTH)
        root.add(JBScrollPane(outputArea), BorderLayout.CENTER)

        val content = ContentFactory.getInstance().createContent(root, "Mod SDK", false)
        toolWindow.contentManager.addContent(content)
    }
}
