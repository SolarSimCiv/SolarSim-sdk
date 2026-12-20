package net.notaglitch.solarsim.ide.run

import com.intellij.execution.Executor
import com.intellij.execution.configurations.CommandLineState
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.ConfigurationType
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.configurations.RunConfiguration
import com.intellij.execution.configurations.RunConfigurationBase
import com.intellij.execution.configurations.RunProfileState
import com.intellij.execution.process.OSProcessHandler
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.icons.AllIcons
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import net.notaglitch.solarsim.ide.settings.SolarSimSettingsState
import java.io.File
import javax.swing.Icon
import javax.swing.JComponent

abstract class BaseSolarSimRunConfig(
    project: Project,
    factory: ConfigurationFactory,
    name: String,
    val taskName: String
) : RunConfigurationBase<Any>(project, factory, name) {
    var extraArgs: String = ""

    override fun getConfigurationEditor(): SettingsEditor<out RunConfiguration> {
        return object : SettingsEditor<BaseSolarSimRunConfig>() {
            private val argsField = JBTextField()
            override fun resetEditorFrom(s: BaseSolarSimRunConfig) { argsField.text = s.extraArgs }
            override fun applyEditorTo(s: BaseSolarSimRunConfig) { s.extraArgs = argsField.text.trim() }
            override fun createEditor(): JComponent =
                FormBuilder.createFormBuilder()
                    .addLabeledComponent("Additional arguments:", argsField)
                    .panel
        }
    }

    override fun getState(executor: Executor, environment: ExecutionEnvironment): RunProfileState {
        return object : CommandLineState(environment) {
            override fun startProcess(): ProcessHandler {
                val base = project.basePath ?: "."
                val isWin = System.getProperty("os.name").lowercase().contains("win")
                val settings = SolarSimSettingsState.getInstance().state
                val cmd = GeneralCommandLine()
                cmd.withWorkDirectory(File(base))

                if (taskName == "deployDevAndroid" && settings.adbPath.isNotBlank()) {
                    cmd.exePath = if (isWin) "cmd.exe" else "sh"
                    val wrapper = if (isWin) "gradlew.bat" else "./gradlew"
                    if (isWin) cmd.addParameters("/c", wrapper, "deployDevAndroid")
                    else cmd.addParameters("-c", "$wrapper deployDevAndroid")
                } else {
                    cmd.exePath = if (isWin) "cmd.exe" else "sh"
                    val wrapper = if (isWin) "gradlew.bat" else "./gradlew"
                    if (isWin) cmd.addParameters("/c", wrapper, taskName)
                    else cmd.addParameters("-c", "$wrapper $taskName")
                }
                if (extraArgs.isNotBlank()) {
                    cmd.addParameters(extraArgs.split(Regex("\\s+")))
                }
                return OSProcessHandler(cmd)
            }
        }
    }
}

class SolarSimServerRunConfigurationType : ConfigurationType {
    override fun getDisplayName() = "SolarSim Server (Mod Dev)"
    override fun getConfigurationTypeDescription() = "Builds mod and launches Dedicated Server with --mod-dev-dir"
    override fun getIcon(): Icon = AllIcons.RunConfigurations.Application
    override fun getId() = "SolarSimServerModRunConfig"
    override fun getConfigurationFactories(): Array<ConfigurationFactory> = arrayOf(object : ConfigurationFactory(this) {
        override fun getId() = "SolarSimServerModRunConfigFactory"
        override fun createTemplateConfiguration(project: Project) =
            object : BaseSolarSimRunConfig(project, this, "SolarSim Server", "runDevServer") {}
    })
}

class SolarSimDesktopRunConfigurationType : ConfigurationType {
    override fun getDisplayName() = "SolarSim Desktop (Mod Dev)"
    override fun getConfigurationTypeDescription() = "Builds mod and launches Desktop client with --mod-dev-dir"
    override fun getIcon(): Icon = AllIcons.Nodes.Desktop
    override fun getId() = "SolarSimDesktopModRunConfig"
    override fun getConfigurationFactories(): Array<ConfigurationFactory> = arrayOf(object : ConfigurationFactory(this) {
        override fun getId() = "SolarSimDesktopModRunConfigFactory"
        override fun createTemplateConfiguration(project: Project) =
            object : BaseSolarSimRunConfig(project, this, "SolarSim Desktop", "runDevDesktop") {}
    })
}

class SolarSimAndroidRunConfigurationType : ConfigurationType {
    override fun getDisplayName() = "SolarSim Android ADB (Mod Dev)"
    override fun getConfigurationTypeDescription() = "Builds dual .class+.dex .ssmod, pushes via ADB, and launches SolarSim on Android"
    override fun getIcon(): Icon = AllIcons.Actions.Upload
    override fun getId() = "SolarSimAndroidModRunConfig"
    override fun getConfigurationFactories(): Array<ConfigurationFactory> = arrayOf(object : ConfigurationFactory(this) {
        override fun getId() = "SolarSimAndroidModRunConfigFactory"
        override fun createTemplateConfiguration(project: Project) =
            object : BaseSolarSimRunConfig(project, this, "SolarSim Android", "deployDevAndroid") {}
    })
}
