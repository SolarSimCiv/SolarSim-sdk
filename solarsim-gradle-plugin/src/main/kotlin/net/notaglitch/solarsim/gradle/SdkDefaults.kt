package net.notaglitch.solarsim.gradle

import net.notaglitch.solarsim.api.SolarSimMod
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.MethodNode

/**
 * Writes the methods of SDK interfaces that a mod left out, such as SolarSimMod.onEnable, into the mod's classes.
 *
 * Below Android 7 an interface can't hold code. So the game's build for it has these methods without a body, and calling
 * one that a mod left out fails with an AbstractMethodError. The builds for Android 7 and later do hold the code, but
 * not the helper classes that D8 would call instead. With the code in the mod itself, both work.
 */
internal object SdkDefaults {
    private const val SDK = "net/notaglitch/solarsim/api/"
    private val sdk = HashMap<String, ClassNode?>()

    fun fill(classes: List<ByteArray>): List<ByteArray> {
        val own = classes.map(::read).associateBy { it.name }
        return classes.map { bytes ->
            val c = read(bytes)
            val missing = if (c.access and Opcodes.ACC_INTERFACE != 0) emptyList() else missing(c, own)
            if (missing.isEmpty()) bytes else {
                c.methods.addAll(missing)
                ClassWriter(0).also(c::accept).toByteArray()
            }
        }
    }

    private fun missing(c: ClassNode, own: Map<String, ClassNode>): List<MethodNode> {
        val has = HashSet<String>()
        val interfaces = LinkedHashSet<String>()
        fun visit(name: String?) {
            val n = own[name] ?: return
            n.methods.filter { it.access and Opcodes.ACC_ABSTRACT == 0 }.forEach { has += it.name + it.desc }
            n.interfaces.forEach { if (interfaces.add(it)) visit(it) }
            visit(n.superName)
        }
        visit(c.name)
        val out = ArrayList<MethodNode>()
        val queue = ArrayDeque(interfaces)
        while (queue.isNotEmpty()) {
            val from = sdk(queue.removeFirst()) ?: continue
            queue += from.interfaces
            for (m in from.methods) {
                val code = Opcodes.ACC_ABSTRACT or Opcodes.ACC_STATIC or Opcodes.ACC_PRIVATE or Opcodes.ACC_SYNTHETIC
                if (m.access and code != 0 || !has.add(m.name + m.desc)) continue
                // code that needs something private to the SDK can't be moved
                if (m.instructions.any { it is MethodInsnNode && it.owner == from.name && hidden(from, it) || it.opcode == Opcodes.INVOKEDYNAMIC }) continue
                out += m
            }
        }
        return out
    }

    private fun hidden(c: ClassNode, call: MethodInsnNode) =
        c.methods.any { it.name == call.name && it.desc == call.desc && it.access and (Opcodes.ACC_PRIVATE or Opcodes.ACC_STATIC) != 0 }

    private fun sdk(name: String): ClassNode? = if (!name.startsWith(SDK)) null else sdk.getOrPut(name) {
        SolarSimMod::class.java.classLoader.getResourceAsStream("$name.class")?.use { read(it.readBytes()) }
    }

    private fun read(bytes: ByteArray) = ClassNode().also { ClassReader(bytes).accept(it, 0) }
}
