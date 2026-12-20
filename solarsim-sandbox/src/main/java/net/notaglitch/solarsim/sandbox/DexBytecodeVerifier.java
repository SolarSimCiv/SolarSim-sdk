package net.notaglitch.solarsim.sandbox;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Pure-Java static bytecode verifier for Android DEX files (versions 035..041).
 * Parses {@code string_ids}, {@code type_ids}, {@code field_ids}, {@code method_ids},
 * and {@code class_defs}/{@code class_data_item} strictly BEFORE Android ART loads the DEX,
 * rejecting native (JNI) methods and any disallowed class/field/method references.
 */
public final class DexBytecodeVerifier {
    private static final int ACC_NATIVE = 0x0100;

    private DexBytecodeVerifier() {}

    /** Collects all class internal names defined inside a DEX file (e.g. {@code com/example/Mod}). */
    public static Set<String> readDefinedClasses(byte[] dexBytes) {
        Set<String> out = new HashSet<>();
        try {
            DexView d = new DexView(dexBytes);
            for (int i = 0; i < d.classDefsSize; i++) {
                int off = d.classDefsOff + i * 32;
                int typeIdx = d.u32(off);
                String desc = d.typeDescriptor(typeIdx);
                out.add(SandboxPolicy.normalizeInternalName(desc));
            }
        } catch (RuntimeException ignored) {}
        return out;
    }

    public static List<SandboxViolation> verify(
            String entryName,
            byte[] dexBytes,
            Collection<String> modClassNames,
            Collection<String> allowedPackages
    ) {
        List<SandboxViolation> violations = new ArrayList<>();
        DexView d;
        try {
            d = new DexView(dexBytes);
        } catch (RuntimeException e) {
            violations.add(new SandboxViolation(
                    SandboxViolation.Severity.ERROR,
                    entryName,
                    "dex",
                    "Invalid or corrupted Android DEX file: " + e.getMessage(),
                    "Rebuild the mod using solarsim-gradle-plugin (compileModDex)."
            ));
            return violations;
        }

        // Gather all classes defined inside this DEX so intra-mod refs are allowed
        Set<String> allModClasses = new HashSet<>();
        if (modClassNames != null) allModClasses.addAll(modClassNames);
        for (int i = 0; i < d.classDefsSize; i++) {
            int typeIdx = d.u32(d.classDefsOff + i * 32);
            allModClasses.add(SandboxPolicy.normalizeInternalName(d.typeDescriptor(typeIdx)));
        }

        // 1. Check all referenced type_ids
        Set<String> reportedTypes = new HashSet<>();
        for (int i = 0; i < d.typeIdsSize; i++) {
            String desc = d.typeDescriptor(i);
            if (desc == null || desc.isEmpty()) continue;
            if (desc.startsWith("[")) {
                for (String elem : SandboxPolicy.extractDescriptorTypes(desc)) {
                    if (!SandboxPolicy.isClassAllowed(elem, allModClasses, allowedPackages) && reportedTypes.add(elem)) {
                        violations.add(new SandboxViolation(
                                SandboxViolation.Severity.ERROR,
                                entryName,
                                elem.replace('/', '.'),
                                "Disallowed DEX array element type reference",
                                SandboxPolicy.replacementHint(elem)
                        ));
                    }
                }
            } else if (desc.startsWith("L") && desc.endsWith(";")) {
                String internal = SandboxPolicy.normalizeInternalName(desc);
                if (!SandboxPolicy.isClassAllowed(internal, allModClasses, allowedPackages) && reportedTypes.add(internal)) {
                    violations.add(new SandboxViolation(
                            SandboxViolation.Severity.ERROR,
                            entryName,
                            internal.replace('/', '.'),
                            "Disallowed DEX type reference",
                            SandboxPolicy.replacementHint(internal)
                    ));
                }
            }
        }

        // 2. Check all field_ids
        for (int i = 0; i < d.fieldIdsSize; i++) {
            int off = d.fieldIdsOff + i * 8;
            String owner = SandboxPolicy.normalizeInternalName(d.typeDescriptor(d.u16(off)));
            String fieldName = d.string(d.u32(off + 4));
            if (!SandboxPolicy.isFieldAllowed(owner, fieldName, allModClasses, allowedPackages)) {
                violations.add(new SandboxViolation(
                        SandboxViolation.Severity.ERROR,
                        entryName,
                        owner.replace('/', '.') + "." + fieldName,
                        "Disallowed DEX field access",
                        SandboxPolicy.replacementHint(owner)
                ));
            }
        }

        // 3. Check all method_ids
        for (int i = 0; i < d.methodIdsSize; i++) {
            int off = d.methodIdsOff + i * 8;
            String owner = SandboxPolicy.normalizeInternalName(d.typeDescriptor(d.u16(off)));
            String methodName = d.string(d.u32(off + 4));
            if (!SandboxPolicy.isMethodAllowed(owner, methodName, allModClasses, allowedPackages)) {
                violations.add(new SandboxViolation(
                        SandboxViolation.Severity.ERROR,
                        entryName,
                        owner.replace('/', '.') + "." + methodName + "()",
                        "Disallowed DEX method invocation",
                        SandboxPolicy.replacementHint(owner)
                ));
            }
        }

        // 4. Inspect class_data_item access flags to reject ACC_NATIVE (JNI)
        for (int i = 0; i < d.classDefsSize; i++) {
            int off = d.classDefsOff + i * 32;
            String className = SandboxPolicy.normalizeInternalName(d.typeDescriptor(d.u32(off)));
            int classDataOff = d.u32(off + 24);
            if (classDataOff == 0) continue;
            UlebReader r = new UlebReader(d.bytes, classDataOff);
            int staticFieldsSize = r.read();
            int instanceFieldsSize = r.read();
            int directMethodsSize = r.read();
            int virtualMethodsSize = r.read();
            // Skip fields (each: field_idx_diff, access_flags)
            for (int f = 0; f < staticFieldsSize + instanceFieldsSize; f++) {
                r.read();
                r.read();
            }
            checkMethods(d, r, directMethodsSize, className, entryName, violations);
            checkMethods(d, r, virtualMethodsSize, className, entryName, violations);
        }

        return violations;
    }

    private static void checkMethods(DexView d, UlebReader r, int count, String className, String entryName, List<SandboxViolation> out) {
        int methodIdx = 0;
        for (int m = 0; m < count; m++) {
            methodIdx += r.read();
            int accessFlags = r.read();
            r.read(); // code_off
            if ((accessFlags & ACC_NATIVE) != 0) {
                String methodName = (methodIdx >= 0 && methodIdx < d.methodIdsSize)
                        ? d.string(d.u32(d.methodIdsOff + methodIdx * 8 + 4))
                        : "<unknown>";
                out.add(new SandboxViolation(
                        SandboxViolation.Severity.ERROR,
                        entryName + ":" + className.replace('/', '.'),
                        "native " + methodName,
                        "Native (JNI) methods are strictly forbidden in Android DEX mods",
                        "Remove the 'native' modifier and use pure Java with net.notaglitch.solarsim.api.*."
                ));
            }
        }
    }

    private static final class DexView {
        final byte[] bytes;
        final ByteBuffer buf;
        final int stringIdsSize, stringIdsOff;
        final int typeIdsSize, typeIdsOff;
        final int fieldIdsSize, fieldIdsOff;
        final int methodIdsSize, methodIdsOff;
        final int classDefsSize, classDefsOff;

        DexView(byte[] bytes) {
            if (bytes == null || bytes.length < 112) {
                throw new IllegalArgumentException("DEX file too short");
            }
            this.bytes = bytes;
            this.buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            // Magic: "dex\n035\0" .. "dex\n041\0"
            if (bytes[0] != 'd' || bytes[1] != 'e' || bytes[2] != 'x' || bytes[3] != '\n' || bytes[7] != 0) {
                throw new IllegalArgumentException("Invalid DEX magic header");
            }
            String verStr = new String(bytes, 4, 3, StandardCharsets.US_ASCII);
            int ver = Integer.parseInt(verStr);
            if (ver < 35 || ver > 41) {
                throw new IllegalArgumentException("Unsupported DEX version: " + verStr);
            }
            int fileSize = u32(32);
            if (fileSize < 112 || fileSize > bytes.length) {
                throw new IllegalArgumentException("DEX file_size mismatch: " + fileSize + " vs " + bytes.length);
            }
            stringIdsSize = u32(56);
            stringIdsOff = u32(60);
            typeIdsSize = u32(64);
            typeIdsOff = u32(68);
            fieldIdsSize = u32(80);
            fieldIdsOff = u32(84);
            methodIdsSize = u32(88);
            methodIdsOff = u32(92);
            classDefsSize = u32(96);
            classDefsOff = u32(100);
        }

        int u16(int off) {
            return buf.getShort(off) & 0xFFFF;
        }

        int u32(int off) {
            return buf.getInt(off);
        }

        String typeDescriptor(int typeIdx) {
            if (typeIdx < 0 || typeIdx >= typeIdsSize) {
                throw new IllegalArgumentException("Invalid DEX type index: " + typeIdx);
            }
            int strIdx = u32(typeIdsOff + typeIdx * 4);
            return string(strIdx);
        }

        String string(int strIdx) {
            if (strIdx < 0 || strIdx >= stringIdsSize) {
                throw new IllegalArgumentException("Invalid DEX string index: " + strIdx);
            }
            int dataOff = u32(stringIdsOff + strIdx * 4);
            UlebReader r = new UlebReader(bytes, dataOff);
            int utf16Size = r.read(); // length hint
            int start = r.pos;
            int end = start;
            while (end < bytes.length && bytes[end] != 0) end++;
            if (end >= bytes.length) {
                throw new IllegalArgumentException("Unterminated DEX string at " + dataOff + " (len hint " + utf16Size + ")");
            }
            return new String(bytes, start, end - start, StandardCharsets.UTF_8);
        }
    }

    private static final class UlebReader {
        private final byte[] bytes;
        int pos;

        UlebReader(byte[] bytes, int pos) {
            this.bytes = bytes;
            this.pos = pos;
        }

        int read() {
            int result = 0;
            int shift = 0;
            for (int i = 0; i < 5; i++) {
                if (pos >= bytes.length) throw new IllegalArgumentException("Unexpected EOF reading ULEB128");
                int b = bytes[pos++] & 0xFF;
                result |= (b & 0x7F) << shift;
                if ((b & 0x80) == 0) return result;
                shift += 7;
            }
            throw new IllegalArgumentException("Invalid ULEB128 encoding");
        }
    }
}
