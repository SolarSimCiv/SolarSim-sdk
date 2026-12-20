package net.notaglitch.solarsim.ide.wizard

import com.intellij.icons.AllIcons
import com.intellij.ide.util.projectWizard.ModuleBuilder
import com.intellij.ide.util.projectWizard.ModuleWizardStep
import com.intellij.ide.util.projectWizard.WizardContext
import com.intellij.openapi.Disposable
import com.intellij.openapi.module.ModuleType
import com.intellij.openapi.module.ModuleTypeManager
import com.intellij.openapi.roots.ModifiableRootModel
import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import java.io.File
import javax.swing.Icon
import javax.swing.JComponent

class SolarSimModuleType : ModuleType<SolarSimModModuleBuilder>(ID) {
    override fun createModuleBuilder(): SolarSimModModuleBuilder = SolarSimModModuleBuilder()
    override fun getName(): String = "SolarSim Mod"
    override fun getDescription(): String = "Create a cross-platform SolarSim Civ mod (Android, Desktop, Server) with anti-RCE sandbox verification and D8 packaging."
    override fun getNodeIcon(isOpened: Boolean): Icon = AllIcons.Nodes.Plugin

    companion object {
        const val ID = "SOLARSIM_MOD_MODULE"
        val instance: SolarSimModuleType
            get() = ModuleTypeManager.getInstance().findByID(ID) as SolarSimModuleType
    }
}

class SolarSimModModuleBuilder : ModuleBuilder() {
    var modName: String = "My SolarSim Mod"
    var modId: String = "my_solarsim_mod"
    var groupId: String = "com.example.mysolarsimmod"
    var modVersion: String = "0.1.0"
    var minGameVersion: String = "0.8.8c8.6"
    var modSide: String = "universal"
    var targetAndroid: Boolean = true
    var targetDesktop: Boolean = true
    var targetServer: Boolean = true
    var alsoBuildJar: Boolean = false
    var includeExampleContent: Boolean = true

    override fun getModuleType(): ModuleType<*> = SolarSimModuleType.instance

    override fun getCustomOptionsStep(context: WizardContext?, parentDisposable: Disposable?): ModuleWizardStep {
        return object : ModuleWizardStep() {
            private val nameField = JBTextField(modName)
            private val idField = JBTextField(modId)
            private val groupField = JBTextField(groupId)
            private val versionField = JBTextField(modVersion)
            private val minGameField = JBTextField(minGameVersion)
            private val sideCombo = ComboBox(arrayOf("universal", "server", "client"))
            private val androidCheck = JBCheckBox("Android (.dex)", targetAndroid)
            private val desktopCheck = JBCheckBox("Desktop (.class)", targetDesktop)
            private val serverCheck = JBCheckBox("Dedicated Server (.class)", targetServer)
            private val jarCheck = JBCheckBox("Also emit .jar alongside .ssmod", alsoBuildJar)
            private val contentCheck = JBCheckBox("Include sample custom content JSON (tech/resource)", includeExampleContent)

            override fun getComponent(): JComponent {
                sideCombo.selectedItem = modSide
                sideCombo.addActionListener {
                    when (sideCombo.selectedItem as? String) {
                        "server" -> {
                            androidCheck.isSelected = false
                            desktopCheck.isSelected = false
                            serverCheck.isSelected = true
                        }
                        "client" -> {
                            androidCheck.isSelected = true
                            desktopCheck.isSelected = true
                            serverCheck.isSelected = false
                        }
                        else -> {
                            androidCheck.isSelected = true
                            desktopCheck.isSelected = true
                            serverCheck.isSelected = true
                        }
                    }
                }
                val platformsPanel = javax.swing.JPanel().apply {
                    layout = javax.swing.BoxLayout(this, javax.swing.BoxLayout.X_AXIS)
                    add(androidCheck)
                    add(desktopCheck)
                    add(serverCheck)
                }
                return FormBuilder.createFormBuilder()
                    .addLabeledComponent("Mod name:", nameField)
                    .addLabeledComponent("Mod ID (lowercase):", idField)
                    .addLabeledComponent("Maven group / package:", groupField)
                    .addLabeledComponent("Version:", versionField)
                    .addLabeledComponent("Min game version:", minGameField)
                    .addLabeledComponent("Target side:", sideCombo)
                    .addLabeledComponent("Compatible platforms:", platformsPanel)
                    .addComponent(jarCheck)
                    .addComponent(contentCheck)
                    .panel
            }

            override fun validate(): Boolean {
                if (!androidCheck.isSelected && !desktopCheck.isSelected && !serverCheck.isSelected) {
                    throw com.intellij.openapi.options.ConfigurationException("Select at least one compatible platform (Android, Desktop, or Dedicated Server).")
                }
                return true
            }

            override fun updateDataModel() {
                modName = nameField.text.trim().ifEmpty { "My SolarSim Mod" }
                modId = idField.text.trim().lowercase().replace(Regex("[^a-z0-9_.-]"), "_").ifEmpty { "my_mod" }
                groupId = groupField.text.trim().ifEmpty { "com.example.$modId" }
                modVersion = versionField.text.trim().ifEmpty { "0.1.0" }
                minGameVersion = minGameField.text.trim().ifEmpty { "0.8.8c8.6" }
                modSide = (sideCombo.selectedItem as? String) ?: "universal"
                targetAndroid = androidCheck.isSelected
                targetDesktop = desktopCheck.isSelected
                targetServer = serverCheck.isSelected
                alsoBuildJar = jarCheck.isSelected
                includeExampleContent = contentCheck.isSelected
            }
        }
    }

    override fun setupRootModel(modifiableRootModel: ModifiableRootModel) {
        val contentEntry = doAddContentEntry(modifiableRootModel) ?: return
        val baseDir = contentEntry.file?.let { File(it.path) } ?: return
        val platforms = buildList {
            if (targetAndroid) add("android")
            if (targetDesktop) add("desktop")
            if (targetServer) add("server")
        }.ifEmpty { listOf("android", "desktop", "server") }
        scaffoldProject(baseDir, modName, modId, groupId, modVersion, modSide, alsoBuildJar, includeExampleContent, platforms, minGameVersion)
    }

    companion object {
        fun scaffoldProject(
            baseDir: File,
            modName: String,
            modId: String,
            groupId: String,
            modVersion: String,
            modSide: String,
            alsoBuildJar: Boolean,
            includeExampleContent: Boolean,
            platforms: List<String> = when (modSide.lowercase()) {
                "server" -> listOf("server")
                "client" -> listOf("android", "desktop")
                else -> listOf("android", "desktop", "server")
            },
            minGameVersion: String = "0.8.8c8.6"
        ) {
            val platformKotlinList = platforms.joinToString(", ") { "\"$it\"" }
            val platformJsonList = platforms.joinToString(", ") { "\"$it\"" }
            val pkgPath = groupId.replace('.', '/')
            val className = modId.split('_', '-', '.').filter { it.isNotEmpty() }
                .joinToString("") { it.replaceFirstChar(Char::uppercase) } + "Mod"

            File(baseDir, "settings.gradle.kts").writeText(
                """
                pluginManagement {
                    repositories {
                        mavenLocal()
                        google()
                        mavenCentral()
                        gradlePluginPortal()
                    }
                }
                dependencyResolutionManagement {
                    repositories {
                        mavenLocal()
                        google()
                        mavenCentral()
                    }
                }
                rootProject.name = "$modId"
                """.trimIndent() + "\n"
            )

            File(baseDir, "build.gradle.kts").writeText(
                """
                plugins {
                    id("net.notaglitch.solarsim.mod") version "0.1.0"
                }

                group = "$groupId"
                version = "$modVersion"

                solarsim {
                    modId.set("$modId")
                    modName.set("$modName")
                    modVersion.set("$modVersion")
                    minGameVersion.set("$minGameVersion")
                    side.set("$modSide")
                    platforms.set(listOf($platformKotlinList))
                    entrypoint.set("$groupId.$className")
                    allowedPackages.set(listOf("$groupId"))
                    alsoBuildJar.set($alsoBuildJar)
                }

                dependencies {
                    testImplementation("junit:junit:4.13.2")
                }
                """.trimIndent() + "\n"
            )

            val resDir = File(baseDir, "src/main/resources")
            resDir.mkdirs()
            File(resDir, "mod.json").writeText(
                """
                {
                  "id": "$modId",
                  "name": "$modName",
                  "version": "$modVersion",
                  "apiVersion": "0.1.0",
                  "minGameVersion": "$minGameVersion",
                  "side": "$modSide",
                  "platforms": [$platformJsonList],
                  "description": "Created with SolarSim Modding SDK",
                  "authors": ["Author"],
                  "entrypoint": "$groupId.$className",
                  "packages": ["$groupId"]
                }
                """.trimIndent() + "\n"
            )

            val srcDir = File(baseDir, "src/main/java/$pkgPath")
            srcDir.mkdirs()
            File(srcDir, "$className.java").writeText(
                """
                package $groupId;

                import net.notaglitch.solarsim.api.ModContext;
                import net.notaglitch.solarsim.api.SolarSimMod;
                import net.notaglitch.solarsim.api.event.SimulationEvents;

                public class $className implements SolarSimMod {
                    @Override
                    public void onLoad(ModContext ctx) {
                        ctx.logger().info("$modName loaded on " + ctx.platform());
                        ctx.events().subscribe(SimulationEvents.DayElapsedEvent.class, e -> {
                            // Runs every simulated day
                        });
                    }
                }
                """.trimIndent() + "\n"
            )

            if (includeExampleContent) {
                val resDataDir = File(resDir, "data/resources")
                resDataDir.mkdirs()
                File(resDataDir, "sample_alloy.json").writeText(
                    """
                    {
                      "id": "$modId:sample_alloy",
                      "name": "Sample Alloy",
                      "shortCode": "ALY",
                      "color": "#FF66C8FF",
                      "startingAmount": 10.0,
                      "hudVisible": true,
                      "defaultDailyPerColony": 0.25
                    }
                    """.trimIndent() + "\n"
                )
            }
        }
    }
}
