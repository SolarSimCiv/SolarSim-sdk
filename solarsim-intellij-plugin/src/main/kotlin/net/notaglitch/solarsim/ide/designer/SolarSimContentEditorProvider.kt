package net.notaglitch.solarsim.ide.designer

import com.intellij.openapi.application.WriteAction
import com.intellij.openapi.fileEditor.FileEditor
import com.intellij.openapi.fileEditor.FileEditorPolicy
import com.intellij.openapi.fileEditor.FileEditorProvider
import com.intellij.openapi.fileEditor.FileEditorState
import com.intellij.openapi.fileEditor.TextEditorWithPreview
import com.intellij.openapi.fileEditor.impl.text.TextEditorProvider
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.UserDataHolderBase
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import com.intellij.util.ui.JBUI
import net.notaglitch.solarsim.api.json.ModJson
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.beans.PropertyChangeListener
import java.io.File
import java.nio.charset.StandardCharsets
import javax.swing.JButton
import javax.swing.JCheckBox
import javax.swing.JColorChooser
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JSlider
import javax.swing.JSpinner
import javax.swing.SpinnerNumberModel

/**
 * Split Visual + JSON editor for SolarSim mod content files:
 * {@code data/techs}, {@code data/craft}, {@code data/species},
 * {@code data/resources}, and {@code data/events} JSON definitions.
 */
class SolarSimContentEditorProvider : FileEditorProvider, DumbAware {
    override fun accept(project: Project, file: VirtualFile): Boolean {
        if (file.extension?.lowercase() != "json") return false
        val p = file.path.replace('\\', '/')
        return p.contains("/data/techs/")
            || p.contains("/data/craft/")
            || p.contains("/data/species/")
            || p.contains("/data/resources/")
            || p.contains("/data/events/")
    }

    override fun createEditor(project: Project, file: VirtualFile): FileEditor {
        val textEditor = TextEditorProvider.getInstance().createEditor(project, file) as com.intellij.openapi.fileEditor.TextEditor
        val visualEditor = SolarSimVisualFileEditor(project, file)
        return TextEditorWithPreview(textEditor, visualEditor, "SolarSim Designer", TextEditorWithPreview.Layout.SHOW_EDITOR_AND_PREVIEW)
    }

    override fun getEditorTypeId(): String = "solarsim-content-designer"
    override fun getPolicy(): FileEditorPolicy = FileEditorPolicy.HIDE_DEFAULT_EDITOR
}

class SolarSimVisualFileEditor(
    private val project: Project,
    private val file: VirtualFile
) : UserDataHolderBase(), FileEditor {
    private val panel: JPanel = createPanel()

    private fun readJsonMap(): MutableMap<String, Any?> {
        return try {
            LinkedHashMap(ModJson.parseObject(String(file.contentsToByteArray(), StandardCharsets.UTF_8)))
        } catch (_: Exception) {
            LinkedHashMap()
        }
    }

    private fun writeJsonMap(map: Map<String, Any?>) {
        val content = ModJson.stringifyPretty(map) + "\n"
        WriteAction.run<Exception> {
            file.setBinaryContent(content.toByteArray(StandardCharsets.UTF_8))
        }
    }

    private fun createPanel(): JPanel {
        val path = file.path.replace('\\', '/')
        val root = JPanel(BorderLayout(8, 8)).apply { border = JBUI.Borders.empty(12) }
        val inner = when {
            path.contains("/data/techs/") -> buildTechDesigner()
            path.contains("/data/craft/") -> buildCraftDesigner()
            path.contains("/data/species/") -> buildSpeciesDesigner()
            path.contains("/data/resources/") -> buildResourceDesigner()
            path.contains("/data/events/") -> buildEventDesigner()
            else -> JBLabel("Unsupported SolarSim content JSON")
        }
        root.add(JBScrollPane(inner), BorderLayout.CENTER)
        return root
    }

    private fun buildTechDesigner(): JComponent {
        val data = readJsonMap()
        val idField = JBTextField(data["id"]?.toString() ?: "")
        val nameField = JBTextField(data["name"]?.toString() ?: "")
        val descArea = JBTextArea(data["description"]?.toString() ?: "", 3, 28)
        val eraSpinner = JSpinner(SpinnerNumberModel((data["era"] as? Number)?.toInt() ?: 0, 0, 12, 1))
        val costSpinner = JSpinner(SpinnerNumberModel((data["scienceCost"] as? Number)?.toDouble() ?: 50.0, 1.0, 1_000_000.0, 10.0))
        val prereqField = JBTextField((data["prerequisites"] as? List<*>)?.joinToString(", ") ?: "")
        val unlockField = JBTextField((data["unlocksCraft"] as? List<*>)?.joinToString(", ") ?: "")

        val graphPanel = TechTreeGraphCanvas(file.parent?.path?.let(::File))
        val saveBtn = JButton("Save Tech JSON").apply {
            addActionListener {
                val updated = readJsonMap()
                updated["id"] = idField.text.trim()
                updated["name"] = nameField.text.trim()
                updated["description"] = descArea.text
                updated["era"] = (eraSpinner.value as Number).toInt()
                updated["scienceCost"] = (costSpinner.value as Number).toDouble()
                updated["prerequisites"] = prereqField.text.split(",").map(String::trim).filter(String::isNotEmpty)
                updated["unlocksCraft"] = unlockField.text.split(",").map(String::trim).filter(String::isNotEmpty)
                writeJsonMap(updated)
                graphPanel.repaint()
            }
        }
        val form = FormBuilder.createFormBuilder()
            .addLabeledComponent("Tech ID:", idField)
            .addLabeledComponent("Display Name:", nameField)
            .addLabeledComponent("Description:", JBScrollPane(descArea))
            .addLabeledComponent("Era:", eraSpinner)
            .addLabeledComponent("Science Cost:", costSpinner)
            .addLabeledComponent("Prerequisites (comma-separated):", prereqField)
            .addLabeledComponent("Unlocks Craft:", unlockField)
            .addComponent(saveBtn)
            .panel
        return JPanel(BorderLayout(8, 12)).apply {
            add(form, BorderLayout.NORTH)
            add(graphPanel, BorderLayout.CENTER)
        }
    }

    private fun buildCraftDesigner(): JComponent {
        val data = readJsonMap()
        val idField = JBTextField(data["id"]?.toString() ?: "")
        val nameField = JBTextField(data["name"]?.toString() ?: "")
        val descArea = JBTextArea(data["description"]?.toString() ?: "", 3, 28)
        val reqTechField = JBTextField(data["requiredTech"]?.toString() ?: "")
        val hullSpinner = JSpinner(SpinnerNumberModel((data["hull"] as? Number)?.toDouble() ?: 100.0, 1.0, 100_000.0, 10.0))
        val speedSpinner = JSpinner(SpinnerNumberModel((data["speed"] as? Number)?.toDouble() ?: 1.0, 0.1, 100.0, 0.1))
        val stationCheck = JCheckBox("Orbital Station", data["orbitalStation"] == true)
        val saveBtn = JButton("Save Craft JSON").apply {
            addActionListener {
                val updated = readJsonMap()
                updated["id"] = idField.text.trim()
                updated["name"] = nameField.text.trim()
                updated["description"] = descArea.text
                updated["requiredTech"] = reqTechField.text.trim()
                updated["hull"] = (hullSpinner.value as Number).toDouble()
                updated["speed"] = (speedSpinner.value as Number).toDouble()
                updated["orbitalStation"] = stationCheck.isSelected
                writeJsonMap(updated)
            }
        }
        return FormBuilder.createFormBuilder()
            .addLabeledComponent("Craft ID:", idField)
            .addLabeledComponent("Name:", nameField)
            .addLabeledComponent("Description:", JBScrollPane(descArea))
            .addLabeledComponent("Required Tech:", reqTechField)
            .addLabeledComponent("Hull:", hullSpinner)
            .addLabeledComponent("Speed:", speedSpinner)
            .addComponent(stationCheck)
            .addComponent(saveBtn)
            .panel
    }

    private fun buildSpeciesDesigner(): JComponent {
        val data = readJsonMap()
        val zones = (data["zoneFit"] as? Map<*, *>) ?: emptyMap<Any, Any>()
        val idField = JBTextField(data["id"]?.toString() ?: "")
        val nameField = JBTextField(data["name"]?.toString() ?: "")
        val descArea = JBTextArea(data["description"]?.toString() ?: "", 3, 28)
        val oceanSlider = JSlider(0, 100, (((zones["ocean"] as? Number)?.toDouble() ?: 0.5) * 100).toInt())
        val landSlider = JSlider(0, 100, (((zones["land"] as? Number)?.toDouble() ?: 0.5) * 100).toInt())
        val rockSlider = JSlider(0, 100, (((zones["rock"] as? Number)?.toDouble() ?: 0.5) * 100).toInt())
        val saveBtn = JButton("Save Species JSON").apply {
            addActionListener {
                val updated = readJsonMap()
                updated["id"] = idField.text.trim()
                updated["name"] = nameField.text.trim()
                updated["description"] = descArea.text
                updated["zoneFit"] = linkedMapOf(
                    "ocean" to oceanSlider.value / 100.0,
                    "land" to landSlider.value / 100.0,
                    "rock" to rockSlider.value / 100.0
                )
                writeJsonMap(updated)
            }
        }
        return FormBuilder.createFormBuilder()
            .addLabeledComponent("Species ID:", idField)
            .addLabeledComponent("Name:", nameField)
            .addLabeledComponent("Description:", JBScrollPane(descArea))
            .addLabeledComponent("Ocean Fitness (%):", oceanSlider)
            .addLabeledComponent("Land Fitness (%):", landSlider)
            .addLabeledComponent("Rock Fitness (%):", rockSlider)
            .addComponent(saveBtn)
            .panel
    }

    private fun buildResourceDesigner(): JComponent {
        val data = readJsonMap()
        val idField = JBTextField(data["id"]?.toString() ?: "")
        val nameField = JBTextField(data["name"]?.toString() ?: "")
        val shortField = JBTextField(data["shortCode"]?.toString() ?: "")
        val colorField = JBTextField(data["color"]?.toString() ?: "#FF66C8FF")
        val startSpinner = JSpinner(SpinnerNumberModel((data["startingAmount"] as? Number)?.toDouble() ?: 0.0, 0.0, 1_000_000.0, 1.0))
        val dailySpinner = JSpinner(SpinnerNumberModel((data["defaultDailyPerColony"] as? Number)?.toDouble() ?: 0.0, -1000.0, 10_000.0, 0.25))
        val hudCheck = JCheckBox("Visible in top HUD resource bar", data["hudVisible"] != false)
        val pickColor = JButton("Pick Color").apply {
            addActionListener {
                val chosen = JColorChooser.showDialog(panel, "Resource HUD Color", Color.CYAN) ?: return@addActionListener
                colorField.text = String.format("#FF%02X%02X%02X", chosen.red, chosen.green, chosen.blue)
            }
        }
        val saveBtn = JButton("Save Resource JSON").apply {
            addActionListener {
                val updated = readJsonMap()
                updated["id"] = idField.text.trim()
                updated["name"] = nameField.text.trim()
                updated["shortCode"] = shortField.text.trim().uppercase()
                updated["color"] = colorField.text.trim()
                updated["startingAmount"] = (startSpinner.value as Number).toDouble()
                updated["defaultDailyPerColony"] = (dailySpinner.value as Number).toDouble()
                updated["hudVisible"] = hudCheck.isSelected
                writeJsonMap(updated)
            }
        }
        return FormBuilder.createFormBuilder()
            .addLabeledComponent("Resource ID:", idField)
            .addLabeledComponent("Display Name:", nameField)
            .addLabeledComponent("HUD Short Code:", shortField)
            .addLabeledComponent("ARGB Hex Color:", JPanel(BorderLayout(4, 0)).apply { add(colorField, BorderLayout.CENTER); add(pickColor, BorderLayout.EAST) })
            .addLabeledComponent("Starting Amount:", startSpinner)
            .addLabeledComponent("Default Daily / Colony:", dailySpinner)
            .addComponent(hudCheck)
            .addComponent(saveBtn)
            .panel
    }

    private fun buildEventDesigner(): JComponent {
        val data = readJsonMap()
        val idField = JBTextField(data["id"]?.toString() ?: "")
        val titleField = JBTextField(data["title"]?.toString() ?: "")
        val bodyArea = JBTextArea(data["body"]?.toString() ?: "", 5, 30)
        val weightSpinner = JSpinner(SpinnerNumberModel((data["weight"] as? Number)?.toDouble() ?: 1.0, 0.0, 100.0, 0.5))
        val minDaySpinner = JSpinner(SpinnerNumberModel((data["minDay"] as? Number)?.toInt() ?: 0, 0, 100_000, 1))
        val saveBtn = JButton("Save Event JSON").apply {
            addActionListener {
                val updated = readJsonMap()
                updated["id"] = idField.text.trim()
                updated["title"] = titleField.text.trim()
                updated["body"] = bodyArea.text
                updated["weight"] = (weightSpinner.value as Number).toDouble()
                updated["minDay"] = (minDaySpinner.value as Number).toInt()
                writeJsonMap(updated)
            }
        }
        return FormBuilder.createFormBuilder()
            .addLabeledComponent("Event ID:", idField)
            .addLabeledComponent("Title:", titleField)
            .addLabeledComponent("Narrative Body:", JBScrollPane(bodyArea))
            .addLabeledComponent("Spawn Weight:", weightSpinner)
            .addLabeledComponent("Min Day:", minDaySpinner)
            .addComponent(saveBtn)
            .panel
    }

    override fun getComponent(): JComponent = panel
    override fun getPreferredFocusedComponent(): JComponent = panel
    override fun getName(): String = "SolarSim Designer"
    override fun setState(state: FileEditorState) {}
    override fun isModified(): Boolean = false
    override fun isValid(): Boolean = file.isValid
    override fun addPropertyChangeListener(listener: PropertyChangeListener) {}
    override fun removePropertyChangeListener(listener: PropertyChangeListener) {}
    override fun dispose() {}
    override fun getFile(): VirtualFile = file
}

/** Interactive node-and-edge Tech Tree preview rendering all techs in data/techs/. */
class TechTreeGraphCanvas(private val techsDir: File?) : JPanel() {
    init {
        preferredSize = Dimension(420, 240)
        background = Color(12, 20, 34)
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        val g2 = g as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        val files = techsDir?.listFiles { f -> f.isFile && f.extension == "json" }.orEmpty()
        if (files.isEmpty()) {
            g2.color = Color(140, 175, 215)
            g2.drawString("Tech Tree Preview (add JSON files in data/techs/)", 16, 28)
            return
        }
        data class Node(val id: String, val name: String, val era: Int, val prereqs: List<String>, var x: Int = 0, var y: Int = 0)
        val nodes = files.mapNotNull { f ->
            try {
                val m = ModJson.parseObject(f.readText())
                Node(
                    ModJson.getString(m, "id", f.nameWithoutExtension),
                    ModJson.getString(m, "name", f.nameWithoutExtension),
                    ModJson.getInt(m, "era", 0),
                    ModJson.getStringList(m, "prerequisites")
                )
            } catch (_: Exception) { null }
        }
        val byEra = nodes.groupBy { it.era }.toSortedMap()
        val pos = mutableMapOf<String, Node>()
        var col = 0
        for ((_, list) in byEra) {
            list.forEachIndexed { row, n ->
                n.x = 24 + col * 170
                n.y = 32 + row * 68
                pos[n.id] = n
            }
            col++
        }
        // Edges
        g2.color = Color(80, 160, 255)
        for (n in nodes) {
            for (pr in n.prereqs) {
                val parent = pos[pr] ?: continue
                g2.drawLine(parent.x + 140, parent.y + 22, n.x, n.y + 22)
            }
        }
        // Nodes
        for (n in nodes) {
            g2.color = Color(24, 42, 68)
            g2.fillRoundRect(n.x, n.y, 140, 44, 10, 10)
            g2.color = Color(72, 168, 255)
            g2.drawRoundRect(n.x, n.y, 140, 44, 10, 10)
            g2.color = Color(230, 244, 255)
            g2.drawString(n.name.take(18), n.x + 10, n.y + 20)
            g2.color = Color(130, 185, 235)
            g2.drawString("Era ${n.era}", n.x + 10, n.y + 35)
        }
    }
}
