package net.notaglitch.solarsim.ide.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.options.Configurable
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent

@State(name = "SolarSimModSettings", storages = [Storage("solarsim-mod-sdk.xml")])
class SolarSimSettingsState : PersistentStateComponent<SolarSimSettingsState.State> {
    data class State(
        var serverJarPath: String = "",
        var desktopAppPath: String = "",
        var adbPath: String = "adb",
        var androidPackage: String = "net.notaglitch.SolarSim",
        var signingKeyPath: String = ""
    )

    private var myState = State()

    override fun getState(): State = myState
    override fun loadState(state: State) { myState = state }

    companion object {
        fun getInstance(): SolarSimSettingsState =
            ApplicationManager.getApplication().getService(SolarSimSettingsState::class.java)
    }
}

class SolarSimSettingsConfigurable : Configurable {
    private val serverJarField = JBTextField()
    private val desktopAppField = JBTextField()
    private val adbField = JBTextField()
    private val androidPkgField = JBTextField()
    private val signingKeyField = JBTextField()

    override fun getDisplayName(): String = "SolarSim Modding SDK"

    override fun createComponent(): JComponent {
        reset()
        return FormBuilder.createFormBuilder()
            .addLabeledComponent("SolarSimServer.jar path:", serverJarField)
            .addLabeledComponent("Desktop SolarSim exe/jar path:", desktopAppField)
            .addLabeledComponent("ADB executable path:", adbField)
            .addLabeledComponent("Android package ID:", androidPkgField)
            .addLabeledComponent("Default Ed25519 key file:", signingKeyField)
            .panel
    }

    override fun isModified(): Boolean {
        val s = SolarSimSettingsState.getInstance().state
        return serverJarField.text != s.serverJarPath
            || desktopAppField.text != s.desktopAppPath
            || adbField.text != s.adbPath
            || androidPkgField.text != s.androidPackage
            || signingKeyField.text != s.signingKeyPath
    }

    override fun apply() {
        val s = SolarSimSettingsState.getInstance().state
        s.serverJarPath = serverJarField.text.trim()
        s.desktopAppPath = desktopAppField.text.trim()
        s.adbPath = adbField.text.trim().ifEmpty { "adb" }
        s.androidPackage = androidPkgField.text.trim().ifEmpty { "net.notaglitch.SolarSim" }
        s.signingKeyPath = signingKeyField.text.trim()
    }

    override fun reset() {
        val s = SolarSimSettingsState.getInstance().state
        serverJarField.text = s.serverJarPath
        desktopAppField.text = s.desktopAppPath
        adbField.text = s.adbPath
        androidPkgField.text = s.androidPackage
        signingKeyField.text = s.signingKeyPath
    }
}
