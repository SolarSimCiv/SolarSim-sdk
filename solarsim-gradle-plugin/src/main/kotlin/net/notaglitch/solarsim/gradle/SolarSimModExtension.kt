package net.notaglitch.solarsim.gradle

import org.gradle.api.Action
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import javax.inject.Inject

abstract class SolarSimSigningExtension @Inject constructor() {
    abstract val keyFile: Property<String>
    abstract val signerLabel: Property<String>
}

abstract class SolarSimDevExtension @Inject constructor() {
    abstract val serverJar: Property<String>
    abstract val serverDataDir: Property<String>
    abstract val desktopCommand: Property<String>
    abstract val adbPath: Property<String>
    abstract val androidPackage: Property<String>

    init {
        androidPackage.convention("net.notaglitch.SolarSim")
        serverDataDir.convention("build/solarsim-dev-server")
        adbPath.convention("adb")
    }
}

abstract class SolarSimModExtension @Inject constructor(objects: ObjectFactory) {
    abstract val modId: Property<String>
    abstract val modName: Property<String>
    abstract val modVersion: Property<String>
    abstract val sdkVersion: Property<String>
    abstract val apiVersion: Property<String>
    abstract val minGameVersion: Property<String>
    abstract val side: Property<String>
    /** where it runs. A mod without Java runs everywhere it can unless this says otherwise; one with Java on Android, desktop and servers */
    abstract val platforms: ListProperty<String>
    abstract val description: Property<String>
    abstract val authors: ListProperty<String>
    abstract val entrypoint: Property<String>
    abstract val clientEntrypoint: Property<String>
    abstract val serverEntrypoint: Property<String>
    abstract val allowedPackages: ListProperty<String>
    abstract val downloadUrl: Property<String>
    /** what the mod can't do without, such as "screens" or "heavy_scripts": platforms that lack it refuse the mod and say why */
    abstract val capabilities: ListProperty<String>
    /** other mods this one builds on, as [requires] and [optional] write them down */
    abstract val modDependencies: ListProperty<String>
    /** classes in src/datagen/java that write the mod's files at build time, separated by commas */
    abstract val dataGenerator: Property<String>
    abstract val archiveFormat: Property<String>
    abstract val alsoBuildJar: Property<Boolean>
    abstract val dexEnabled: Property<Boolean>
    abstract val minAndroidApi: Property<Int>
    abstract val addApiDependency: Property<Boolean>

    val signing: SolarSimSigningExtension = objects.newInstance(SolarSimSigningExtension::class.java)
    val dev: SolarSimDevExtension = objects.newInstance(SolarSimDevExtension::class.java)

    init {
        sdkVersion.convention("0.2.0-0.8.8c8.7-snapshot6")
        apiVersion.convention("0.2.0")
        minGameVersion.convention("0.8.8c8.7-snapshot6")
        side.convention("universal")
        description.convention("")
        archiveFormat.convention("ssmod")
        alsoBuildJar.convention(false)
        dexEnabled.convention(true)
        minAndroidApi.convention(21)
        addApiDependency.convention(true)
    }

    /** The mod starts after this one, and not without it. [versions] is a range: "*", "1.2.0", ">=1.0.0 <2.0.0" or "^1.2.0". */
    @JvmOverloads fun requires(modId: String, versions: String = "*") = modDependencies.add("$modId $versions")
    /** The mod starts after this one if it is there. */
    @JvmOverloads fun optional(modId: String, versions: String = "*") = modDependencies.add("?$modId $versions")

    fun signing(action: Action<SolarSimSigningExtension>) = action.execute(signing)
    fun dev(action: Action<SolarSimDevExtension>) = action.execute(dev)
}
