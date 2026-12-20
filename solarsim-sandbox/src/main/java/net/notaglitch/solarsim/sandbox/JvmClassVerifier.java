package net.notaglitch.solarsim.sandbox;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Pure-Java static bytecode verifier for JVM {@code .class} files (versions 45–69).
 * Rejects native methods, disallowed class/field/method references, and unsafe bootstrap handles
 * strictly before any class is defined by a {@link ClassLoader}.
 */
public final class JvmClassVerifier {
    private static final int MAGIC = 0xCAFEBABE;
    private static final int ACC_NATIVE = 0x0100;

    private JvmClassVerifier() {}

    /** Reads only the internal class name from a JVM classfile header, or null if invalid. */
    public static String readClassName(byte[] classBytes) {
        try {
            ParsedClass pc = parse(classBytes);
            return pc.thisClass;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    public static List<SandboxViolation> verify(
            String entryName,
            byte[] classBytes,
            Collection<String> modClassNames,
            Collection<String> allowedPackages
    ) {
        List<SandboxViolation> violations = new ArrayList<>();
        ParsedClass pc;
        try {
            pc = parse(classBytes);
        } catch (IOException | RuntimeException e) {
            violations.add(new SandboxViolation(
                    SandboxViolation.Severity.ERROR,
                    entryName,
                    "classfile",
                    "Invalid or corrupted JVM bytecode: " + e.getMessage(),
                    "Recompile the mod with Java 17."
            ));
            return violations;
        }

        if (pc.majorVersion < 45 || pc.majorVersion > 69) {
            violations.add(new SandboxViolation(
                    SandboxViolation.Severity.ERROR,
                    entryName,
                    "version=" + pc.majorVersion,
                    "Unsupported classfile version (expected Java 1.1..25 / major 45..69)",
                    "Compile mods targeting Java 17 (options.release = 17)."
            ));
        }

        String location = pc.thisClass != null ? pc.thisClass.replace('/', '.') : entryName;

        // Superclass & interfaces
        if (pc.superClass != null && !SandboxPolicy.isClassAllowed(pc.superClass, modClassNames, allowedPackages)) {
            addBlockedClass(violations, location, pc.superClass, "Disallowed superclass");
        }
        for (String iface : pc.interfaces) {
            if (!SandboxPolicy.isClassAllowed(iface, modClassNames, allowedPackages)) {
                addBlockedClass(violations, location, iface, "Disallowed implemented interface");
            }
        }

        // Field descriptors
        for (MemberInfo f : pc.fields) {
            for (String t : SandboxPolicy.extractDescriptorTypes(f.descriptor)) {
                if (!SandboxPolicy.isClassAllowed(t, modClassNames, allowedPackages)) {
                    addBlockedClass(violations, location + "#" + f.name, t, "Disallowed field type");
                }
            }
        }

        // Method flags (forbid JNI native methods) & descriptors
        for (MemberInfo m : pc.methods) {
            if ((m.accessFlags & ACC_NATIVE) != 0) {
                violations.add(new SandboxViolation(
                        SandboxViolation.Severity.ERROR,
                        location + "#" + m.name,
                        "native " + m.name + m.descriptor,
                        "Native (JNI) methods are strictly forbidden in SolarSim mods",
                        "Remove the 'native' modifier and implement logic in pure Java using net.notaglitch.solarsim.api.*."
                ));
            }
            for (String t : SandboxPolicy.extractDescriptorTypes(m.descriptor)) {
                if (!SandboxPolicy.isClassAllowed(t, modClassNames, allowedPackages)) {
                    addBlockedClass(violations, location + "#" + m.name, t, "Disallowed method parameter/return type");
                }
            }
        }

        // Identify bootstrap-only MethodHandle indices so javac lambdas & StringConcatFactory pass cleanly
        Set<Integer> allowedBootstrapHandleIndices = new HashSet<>();
        for (int handleIdx : pc.bootstrapMethodHandles) {
            if (handleIdx > 0 && handleIdx < pc.cp.length && pc.cp[handleIdx] instanceof MethodHandleEntry mh) {
                MemberRefEntry ref = pc.getMemberRef(mh.referenceIndex);
                if (ref != null && SandboxPolicy.isBootstrapAllowed(ref.owner, ref.name)) {
                    allowedBootstrapHandleIndices.add(handleIdx);
                } else if (ref != null) {
                    violations.add(new SandboxViolation(
                            SandboxViolation.Severity.ERROR,
                            location,
                            ref.owner.replace('/', '.') + "." + ref.name,
                            "Disallowed invokedynamic bootstrap method",
                            "Only standard Java lambdas, string concatenation, records, and switch bootstraps are allowed."
                    ));
                }
            }
        }

        // Constant pool class, field, method, and MethodHandle checks
        Set<String> reportedClasses = new HashSet<>();
        for (int i = 1; i < pc.cp.length; i++) {
            CpEntry entry = pc.cp[i];
            if (entry == null) continue;
            if (entry instanceof ClassEntry ce) {
                String cls = ce.name;
                if (cls.startsWith("[")) {
                    for (String t : SandboxPolicy.extractDescriptorTypes(cls)) {
                        if (!SandboxPolicy.isClassAllowed(t, modClassNames, allowedPackages) && reportedClasses.add(t)) {
                            addBlockedClass(violations, location, t, "Disallowed array element class reference");
                        }
                    }
                } else if (!SandboxPolicy.isClassAllowed(cls, modClassNames, allowedPackages)
                        && !isAllowedBootstrapOwner(cls, pc, allowedBootstrapHandleIndices)
                        && !(cls.equals("java/lang/invoke/MethodHandles") && !allowedBootstrapHandleIndices.isEmpty())) {
                    if (reportedClasses.add(cls)) {
                        addBlockedClass(violations, location, cls, "Disallowed class reference");
                    }
                }
            } else if (entry instanceof MemberRefEntry mr) {
                String owner = SandboxPolicy.normalizeInternalName(mr.owner);
                // Skip bootstrap-only ref if it is solely referenced via an approved BootstrapMethods handle
                if (isAllowedBootstrapMember(i, owner, mr.name, pc, allowedBootstrapHandleIndices)) {
                    continue;
                }
                if (mr.tag == 9) { // Fieldref
                    if (!SandboxPolicy.isFieldAllowed(owner, mr.name, modClassNames, allowedPackages)) {
                        violations.add(new SandboxViolation(
                                SandboxViolation.Severity.ERROR,
                                location,
                                owner.replace('/', '.') + "." + mr.name,
                                "Disallowed field access",
                                SandboxPolicy.replacementHint(owner)
                        ));
                    }
                } else { // Methodref (10) / InterfaceMethodref (11)
                    if (!SandboxPolicy.isMethodAllowed(owner, mr.name, modClassNames, allowedPackages)) {
                        violations.add(new SandboxViolation(
                                SandboxViolation.Severity.ERROR,
                                location,
                                owner.replace('/', '.') + "." + mr.name + "()",
                                "Disallowed method invocation",
                                SandboxPolicy.replacementHint(owner)
                        ));
                    }
                }
                for (String t : SandboxPolicy.extractDescriptorTypes(mr.descriptor)) {
                    if (!SandboxPolicy.isClassAllowed(t, modClassNames, allowedPackages) && reportedClasses.add(t)) {
                        addBlockedClass(violations, location, t, "Disallowed member descriptor class");
                    }
                }
            }
        }

        return violations;
    }

    private static boolean isAllowedBootstrapOwner(String owner, ParsedClass pc, Set<Integer> allowedHandles) {
        if (!SandboxPolicy.isBootstrapAllowed(owner, "metafactory")
                && !SandboxPolicy.isBootstrapAllowed(owner, "makeConcatWithConstants")
                && !SandboxPolicy.isBootstrapAllowed(owner, "bootstrap")
                && !SandboxPolicy.isBootstrapAllowed(owner, "typeSwitch")) {
            return false;
        }
        for (int handleIdx : allowedHandles) {
            if (pc.cp[handleIdx] instanceof MethodHandleEntry mh) {
                MemberRefEntry ref = pc.getMemberRef(mh.referenceIndex);
                if (ref != null && owner.equals(ref.owner)) return true;
            }
        }
        return false;
    }

    private static boolean isAllowedBootstrapMember(int refIndex, String owner, String name, ParsedClass pc, Set<Integer> allowedHandles) {
        if (!SandboxPolicy.isBootstrapAllowed(owner, name)) return false;
        for (int handleIdx : allowedHandles) {
            if (pc.cp[handleIdx] instanceof MethodHandleEntry mh && mh.referenceIndex == refIndex) {
                return true;
            }
        }
        return false;
    }

    private static void addBlockedClass(List<SandboxViolation> out, String location, String internalName, String reason) {
        out.add(new SandboxViolation(
                SandboxViolation.Severity.ERROR,
                location,
                internalName.replace('/', '.'),
                reason,
                SandboxPolicy.replacementHint(internalName)
        ));
    }

    private static ParsedClass parse(byte[] bytes) throws IOException {
        if (bytes == null || bytes.length < 10) throw new EOFException("Classfile too short");
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes));
        int magic = in.readInt();
        if (magic != MAGIC) throw new IOException("Bad class magic: 0x" + Integer.toHexString(magic));
        in.readUnsignedShort(); // minor
        int major = in.readUnsignedShort();
        int cpCount = in.readUnsignedShort();
        Object[] rawCp = new Object[cpCount];
        int[] tags = new int[cpCount];

        for (int i = 1; i < cpCount; i++) {
            int tag = in.readUnsignedByte();
            tags[i] = tag;
            switch (tag) {
                case 1 -> rawCp[i] = in.readUTF(); // Utf8
                case 3, 4 -> in.skipBytes(4); // Integer, Float
                case 5, 6 -> { in.skipBytes(8); i++; } // Long, Double (occupy 2 slots)
                case 7 -> rawCp[i] = in.readUnsignedShort(); // Class -> nameIndex
                case 8 -> in.skipBytes(2); // String
                case 9, 10, 11 -> rawCp[i] = new int[]{in.readUnsignedShort(), in.readUnsignedShort()}; // Field/Method/InterfaceMethod
                case 12 -> rawCp[i] = new int[]{in.readUnsignedShort(), in.readUnsignedShort()}; // NameAndType
                case 15 -> { int kind = in.readUnsignedByte(); int ref = in.readUnsignedShort(); rawCp[i] = new int[]{kind, ref}; } // MethodHandle
                case 16 -> in.skipBytes(2); // MethodType
                case 17, 18 -> in.skipBytes(4); // Dynamic, InvokeDynamic
                case 19, 20 -> in.skipBytes(2); // Module, Package
                default -> throw new IOException("Unknown constant pool tag: " + tag + " at index " + i);
            }
        }

        CpEntry[] cp = new CpEntry[cpCount];
        for (int i = 1; i < cpCount; i++) {
            switch (tags[i]) {
                case 7 -> {
                    int nameIdx = (Integer) rawCp[i];
                    String name = (String) rawCp[nameIdx];
                    cp[i] = new ClassEntry(name);
                }
                case 9, 10, 11 -> {
                    int[] pair = (int[]) rawCp[i];
                    int clsNameIdx = (Integer) rawCp[pair[0]];
                    int[] nat = (int[]) rawCp[pair[1]];
                    cp[i] = new MemberRefEntry(
                            tags[i],
                            (String) rawCp[clsNameIdx],
                            (String) rawCp[nat[0]],
                            (String) rawCp[nat[1]]
                    );
                }
                case 15 -> {
                    int[] pair = (int[]) rawCp[i];
                    cp[i] = new MethodHandleEntry(pair[0], pair[1]);
                }
                default -> {}
            }
        }

        in.readUnsignedShort(); // access_flags
        int thisIdx = in.readUnsignedShort();
        int superIdx = in.readUnsignedShort();
        String thisClass = (thisIdx > 0 && cp[thisIdx] instanceof ClassEntry ce) ? ce.name : null;
        String superClass = (superIdx > 0 && cp[superIdx] instanceof ClassEntry ce) ? ce.name : null;

        int ifaceCount = in.readUnsignedShort();
        List<String> interfaces = new ArrayList<>(ifaceCount);
        for (int i = 0; i < ifaceCount; i++) {
            int idx = in.readUnsignedShort();
            if (idx > 0 && cp[idx] instanceof ClassEntry ce) interfaces.add(ce.name);
        }

        int fieldCount = in.readUnsignedShort();
        List<MemberInfo> fields = new ArrayList<>(fieldCount);
        for (int i = 0; i < fieldCount; i++) {
            int flags = in.readUnsignedShort();
            String name = (String) rawCp[in.readUnsignedShort()];
            String desc = (String) rawCp[in.readUnsignedShort()];
            skipAttributes(in);
            fields.add(new MemberInfo(flags, name, desc));
        }

        int methodCount = in.readUnsignedShort();
        List<MemberInfo> methods = new ArrayList<>(methodCount);
        for (int i = 0; i < methodCount; i++) {
            int flags = in.readUnsignedShort();
            String name = (String) rawCp[in.readUnsignedShort()];
            String desc = (String) rawCp[in.readUnsignedShort()];
            skipAttributes(in);
            methods.add(new MemberInfo(flags, name, desc));
        }

        List<Integer> bootstrapHandles = new ArrayList<>();
        int attrCount = in.readUnsignedShort();
        for (int i = 0; i < attrCount; i++) {
            String attrName = (String) rawCp[in.readUnsignedShort()];
            int attrLen = in.readInt();
            if ("BootstrapMethods".equals(attrName)) {
                int numBsm = in.readUnsignedShort();
                for (int b = 0; b < numBsm; b++) {
                    bootstrapHandles.add(in.readUnsignedShort());
                    int numArgs = in.readUnsignedShort();
                    in.skipBytes(numArgs * 2);
                }
            } else {
                skipFully(in, attrLen);
            }
        }

        return new ParsedClass(major, cp, thisClass, superClass, interfaces, fields, methods, bootstrapHandles);
    }

    private static void skipAttributes(DataInputStream in) throws IOException {
        int count = in.readUnsignedShort();
        for (int i = 0; i < count; i++) {
            in.skipBytes(2);
            int len = in.readInt();
            skipFully(in, len);
        }
    }

    private static void skipFully(DataInputStream in, int len) throws IOException {
        int remaining = len;
        while (remaining > 0) {
            int skipped = in.skipBytes(remaining);
            if (skipped <= 0) throw new EOFException("Unexpected EOF skipping " + remaining + " bytes");
            remaining -= skipped;
        }
    }

    private sealed interface CpEntry permits ClassEntry, MemberRefEntry, MethodHandleEntry {}
    private record ClassEntry(String name) implements CpEntry {}
    private record MemberRefEntry(int tag, String owner, String name, String descriptor) implements CpEntry {}
    private record MethodHandleEntry(int kind, int referenceIndex) implements CpEntry {}
    private record MemberInfo(int accessFlags, String name, String descriptor) {}

    private record ParsedClass(
            int majorVersion,
            CpEntry[] cp,
            String thisClass,
            String superClass,
            List<String> interfaces,
            List<MemberInfo> fields,
            List<MemberInfo> methods,
            List<Integer> bootstrapMethodHandles
    ) {
        MemberRefEntry getMemberRef(int idx) {
            return (idx > 0 && idx < cp.length && cp[idx] instanceof MemberRefEntry mr) ? mr : null;
        }
    }
}
