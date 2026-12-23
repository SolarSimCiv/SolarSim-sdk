package net.notaglitch.solarsim.ide.wizard

import com.intellij.icons.AllIcons
import com.intellij.ide.util.projectWizard.ModuleBuilder
import com.intellij.ide.util.projectWizard.ModuleWizardStep
import com.intellij.ide.util.projectWizard.WizardContext
import com.intellij.openapi.Disposable
import com.intellij.openapi.module.ModuleType
import com.intellij.openapi.module.ModuleTypeManager
import com.intellij.openapi.options.ConfigurationException
import com.intellij.openapi.roots.ModifiableRootModel
import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import java.awt.GridLayout
import java.io.File
import javax.swing.Icon
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.border.EmptyBorder

class SolarSimModuleType : ModuleType<SolarSimModModuleBuilder>(ID) {
    override fun createModuleBuilder(): SolarSimModModuleBuilder = SolarSimModModuleBuilder()
    override fun getName(): String = "SolarSim Mod"
    override fun getDescription(): String =
        "Create a hybrid .ssmod: JSON content for all eight platforms, optional Java on Android / Desktop / Server."
    override fun getNodeIcon(isOpened: Boolean): Icon = AllIcons.Nodes.Plugin

    companion object {
        const val ID = "SOLARSIM_MOD_MODULE"
        val instance: SolarSimModuleType
            get() = ModuleTypeManager.getInstance().findByID(ID) as SolarSimModuleType
    }
}

private data class SideChoice(val id: String, val label: String) {
    override fun toString(): String = label
}

private data class PlatformPreset(val id: String, val label: String) {
    override fun toString(): String = label
}

class SolarSimModModuleBuilder : ModuleBuilder() {
    var modName: String = "My SolarSim Mod"
    var modId: String = "my_solarsim_mod"
    var groupId: String = "com.example.mysolarsimmod"
    var modVersion: String = "0.1.0"
    var minGameVersion: String = SolarSimModCatalog.GAME_C87_SNAPSHOT2
    var sdkVersion: String = SolarSimModCatalog.SDK_C87_SNAPSHOT2
    var modSide: String = "universal"
    var targetAndroid: Boolean = true
    var targetDesktop: Boolean = true
    var targetServer: Boolean = true
    var targetIos: Boolean = true
    var targetTvos: Boolean = true
    var targetXbox: Boolean = true
    var targetVita: Boolean = true
    var targetWii: Boolean = true
    var alsoBuildJar: Boolean = false
    var includeJvmEntrypoint: Boolean = true

    override fun getModuleType(): ModuleType<*> = SolarSimModuleType.instance

    override fun getCustomOptionsStep(context: WizardContext?, parentDisposable: Disposable?): ModuleWizardStep {
        return object : ModuleWizardStep() {
            private val nameField = JBTextField(modName)
            private val idField = JBTextField(modId)
            private val groupField = JBTextField(groupId)
            private val versionField = JBTextField(modVersion)
            private val gameVersionCombo = ComboBox(SolarSimModCatalog.targets.toTypedArray())
            private val sideCombo = ComboBox(
                arrayOf(
                    SideChoice("universal", "Universal (client + dedicated server)"),
                    SideChoice("client", "Client (players only)"),
                    SideChoice("server", "Dedicated server")
                )
            )
            private val presetCombo = ComboBox(
                arrayOf(
                    PlatformPreset("all8", "All 8 platforms (hybrid JSON + optional Java)"),
                    PlatformPreset("jvm", "Android, Desktop, Dedicated Server"),
                    PlatformPreset("native", "Consoles & Apple (JSON / assets only)"),
                    PlatformPreset("custom", "Custom")
                )
            )
            private val androidCheck = JBCheckBox("Android (DEX + JSON)", targetAndroid)
            private val desktopCheck = JBCheckBox("Desktop (JVM + JSON)", targetDesktop)
            private val serverCheck = JBCheckBox("Dedicated Server (JVM + JSON)", targetServer)
            private val iosCheck = JBCheckBox("iOS / iPadOS", targetIos)
            private val tvosCheck = JBCheckBox("tvOS", targetTvos)
            private val xboxCheck = JBCheckBox("Xbox", targetXbox)
            private val vitaCheck = JBCheckBox("PS Vita", targetVita)
            private val wiiCheck = JBCheckBox("Nintendo Wii", targetWii)
            private val javaCheck = JBCheckBox("Java entrypoint (Android / Desktop / Server only)", includeJvmEntrypoint)
            private val jarCheck = JBCheckBox("Also emit .jar alongside .ssmod", alsoBuildJar)
            private val hint = JBLabel(
                "<html>New mods always include a hybrid JSON pack (resources, techs, craft, species, events, lore, rules). " +
                    "TeaVM consoles skip Java bytecode.</html>"
            )
            private var applyingPreset = false

            private val platformChecks = listOf(
                androidCheck, desktopCheck, serverCheck, iosCheck, tvosCheck, xboxCheck, vitaCheck, wiiCheck
            )

            override fun getComponent(): JComponent {
                gameVersionCombo.selectedItem = SolarSimModCatalog.targetForGameVersion(minGameVersion)
                sideCombo.selectedItem = (0 until sideCombo.itemCount)
                    .map { sideCombo.getItemAt(it) }
                    .firstOrNull { it.id == modSide }
                    ?: sideCombo.getItemAt(0)
                presetCombo.selectedItem = presetCombo.getItemAt(0)

                sideCombo.addActionListener { applySideDefaults() }
                presetCombo.addActionListener {
                    val preset = presetCombo.selectedItem as? PlatformPreset ?: return@addActionListener
                    if (preset.id != "custom") applyPreset(preset.id)
                    syncJavaCheckbox()
                }
                platformChecks.forEach { box ->
                    box.addActionListener {
                        if (!applyingPreset) markCustomPreset()
                        syncJavaCheckbox()
                    }
                }

                val jvmPanel = checkboxGrid(androidCheck, desktopCheck, serverCheck)
                val nativePanel = checkboxGrid(iosCheck, tvosCheck, xboxCheck, vitaCheck, wiiCheck)

                applyPreset("all8")
                syncJavaCheckbox()

                return FormBuilder.createFormBuilder()
                    .addLabeledComponent("Mod name:", nameField)
                    .addLabeledComponent("Mod ID (lowercase):", idField)
                    .addLabeledComponent("Maven group / package:", groupField)
                    .addLabeledComponent("Mod version:", versionField)
                    .addLabeledComponent("Game version:", gameVersionCombo)
                    .addLabeledComponent("Target side:", sideCombo)
                    .addLabeledComponent("Platform preset:", presetCombo)
                    .addLabeledComponent("JVM / Android:", jvmPanel)
                    .addLabeledComponent("Consoles & Apple:", nativePanel)
                    .addComponent(javaCheck)
                    .addComponent(jarCheck)
                    .addComponent(hint)
                    .panel
            }

            override fun validate(): Boolean {
                if (platformChecks.none { it.isSelected }) {
                    throw ConfigurationException("Select at least one compatible platform.")
                }
                val side = selectedSideId()
                if (side == "server" && !serverCheck.isSelected) {
                    throw ConfigurationException("Dedicated-server mods must include the server platform.")
                }
                if (side == "client" && serverCheck.isSelected) {
                    throw ConfigurationException("Client-side mods cannot target the dedicated server.")
                }
                return true
            }

            override fun updateDataModel() {
                modName = nameField.text.trim().ifEmpty { "My SolarSim Mod" }
                modId = idField.text.trim().lowercase().replace(Regex("[^a-z0-9_.-]"), "_").ifEmpty { "my_mod" }
                groupId = groupField.text.trim().ifEmpty { "com.example.$modId" }
                modVersion = versionField.text.trim().ifEmpty { "0.1.0" }
                val target = (gameVersionCombo.selectedItem as? SolarSimModCatalog.GameTarget)
                    ?: SolarSimModCatalog.default
                minGameVersion = target.gameVersion
                sdkVersion = target.sdkVersion
                modSide = selectedSideId()
                targetAndroid = androidCheck.isSelected
                targetDesktop = desktopCheck.isSelected
                targetServer = serverCheck.isSelected
                targetIos = iosCheck.isSelected
                targetTvos = tvosCheck.isSelected
                targetXbox = xboxCheck.isSelected
                targetVita = vitaCheck.isSelected
                targetWii = wiiCheck.isSelected
                alsoBuildJar = jarCheck.isSelected
                includeJvmEntrypoint = javaCheck.isSelected && selectedPlatforms().any { SolarSimModCatalog.isJvmPlatform(it) }
            }

            private fun selectedSideId(): String =
                (sideCombo.selectedItem as? SideChoice)?.id ?: "universal"

            private fun selectedPlatforms(): List<String> = buildList {
                if (androidCheck.isSelected) add("android")
                if (desktopCheck.isSelected) add("desktop")
                if (serverCheck.isSelected) add("server")
                if (iosCheck.isSelected) add("ios")
                if (tvosCheck.isSelected) add("tvos")
                if (xboxCheck.isSelected) add("xbox")
                if (vitaCheck.isSelected) add("vita")
                if (wiiCheck.isSelected) add("wii")
            }

            private fun applySideDefaults() {
                val side = selectedSideId()
                applyingPreset = true
                setPlatforms(SolarSimModCatalog.defaultPlatformsForSide(side))
                applyingPreset = false
                presetCombo.selectedItem = when (side) {
                    "server" -> presetForId("custom")
                    "client" -> presetForId("custom")
                    else -> presetForId("all8")
                }
                if (side == "universal") applyPreset("all8")
                syncJavaCheckbox()
            }

            private fun applyPreset(id: String) {
                applyingPreset = true
                when (id) {
                    "all8" -> setPlatforms(SolarSimModCatalog.defaultPlatformsForSide(selectedSideId()).let {
                        if (selectedSideId() == "universal") SolarSimModCatalog.allPlatforms else it
                    })
                    "jvm" -> {
                        val side = selectedSideId()
                        val wanted = when (side) {
                            "server" -> listOf("server")
                            "client" -> listOf("android", "desktop")
                            else -> SolarSimModCatalog.jvmPlatforms
                        }
                        setPlatforms(wanted)
                    }
                    "native" -> {
                        val natives = SolarSimModCatalog.nativePlatforms
                        setPlatforms(if (selectedSideId() == "server") emptyList() else natives)
                    }
                }
                applyingPreset = false
            }

            private fun setPlatforms(ids: List<String>) {
                androidCheck.isSelected = "android" in ids
                desktopCheck.isSelected = "desktop" in ids
                serverCheck.isSelected = "server" in ids
                iosCheck.isSelected = "ios" in ids
                tvosCheck.isSelected = "tvos" in ids
                xboxCheck.isSelected = "xbox" in ids
                vitaCheck.isSelected = "vita" in ids
                wiiCheck.isSelected = "wii" in ids
            }

            private fun markCustomPreset() {
                presetCombo.selectedItem = presetForId("custom")
            }

            private fun presetForId(id: String): PlatformPreset =
                (0 until presetCombo.itemCount).map { presetCombo.getItemAt(it) }.first { it.id == id }

            private fun syncJavaCheckbox() {
                val jvm = androidCheck.isSelected || desktopCheck.isSelected || serverCheck.isSelected
                if (!jvm) {
                    javaCheck.isEnabled = false
                    javaCheck.isSelected = false
                } else {
                    val wasDisabled = !javaCheck.isEnabled
                    javaCheck.isEnabled = true
                    if (wasDisabled) javaCheck.isSelected = true
                }
            }

            private fun checkboxGrid(vararg boxes: JBCheckBox): JPanel {
                val cols = if (boxes.size <= 3) boxes.size else 3
                return JPanel(GridLayout(0, cols, 8, 4)).apply {
                    border = EmptyBorder(0, 0, 4, 0)
                    boxes.forEach(::add)
                }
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
            if (targetIos) add("ios")
            if (targetTvos) add("tvos")
            if (targetXbox) add("xbox")
            if (targetVita) add("vita")
            if (targetWii) add("wii")
        }.ifEmpty { SolarSimModCatalog.defaultPlatformsForSide(modSide) }
        scaffoldProject(
            baseDir, modName, modId, groupId, modVersion, modSide, alsoBuildJar,
            true, platforms, minGameVersion, sdkVersion, includeJvmEntrypoint
        )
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
            includeExampleContent: Boolean = true,
            platforms: List<String> = SolarSimModCatalog.defaultPlatformsForSide(modSide),
            minGameVersion: String = SolarSimModCatalog.GAME_C87_SNAPSHOT2,
            sdkVersion: String = SolarSimModCatalog.targetForGameVersion(minGameVersion).sdkVersion,
            includeJvmEntrypoint: Boolean = platforms.any { SolarSimModCatalog.isJvmPlatform(it) }
        ) {
            val resolvedPlatforms = platforms.ifEmpty { SolarSimModCatalog.defaultPlatformsForSide(modSide) }
            val platformKotlinList = resolvedPlatforms.joinToString(", ") { "\"$it\"" }
            val platformJsonList = resolvedPlatforms.joinToString(", ") { "\"$it\"" }
            val pkgPath = groupId.replace('.', '/')
            val className = modId.split('_', '-', '.').filter { it.isNotEmpty() }
                .joinToString("") { it.replaceFirstChar(Char::uppercase) } + "Mod"
            val emitJava = includeJvmEntrypoint && resolvedPlatforms.any { SolarSimModCatalog.isJvmPlatform(it) }
            val entrypointLineGradle = if (emitJava) {
                """                    entrypoint.set("$groupId.$className")
                    allowedPackages.set(listOf("$groupId"))
"""
            } else ""
            val entrypointJson = if (emitJava) {
                """
                  "entrypoint": "$groupId.$className",
                  "packages": ["$groupId"],"""
            } else ""

            File(baseDir, "settings.gradle.kts").writeText(
                """
                pluginManagement {
                    repositories {
                        mavenLocal()
                        maven("https://solarsim.fun/cdn/maven/")
                        google()
                        mavenCentral()
                        gradlePluginPortal()
                    }
                }
                dependencyResolutionManagement {
                    repositories {
                        mavenLocal()
                        maven("https://solarsim.fun/cdn/maven/")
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
                    id("net.notaglitch.solarsim.mod") version "$sdkVersion"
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
$entrypointLineGradle                    alsoBuildJar.set($alsoBuildJar)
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
                  "apiVersion": "${SolarSimModCatalog.API_VERSION}",
                  "minGameVersion": "$minGameVersion",
                  "side": "$modSide",
                  "platforms": [$platformJsonList],
                  "description": "Hybrid .ssmod created with SolarSim Modding SDK $sdkVersion",$entrypointJson
                  "authors": ["Author"]
                }
                """.trimIndent() + "\n"
            )

            if (emitJava) {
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
                                // JVM / Android only. Consoles already loaded the hybrid JSON pack.
                            });
                        }
                    }
                    """.trimIndent() + "\n"
                )
            }

            if (includeExampleContent) {
                HybridContentPack.write(resDir, modId)
            }
        }
    }
}
