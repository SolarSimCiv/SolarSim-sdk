package net.notaglitch.solarsim.sandbox;

import net.notaglitch.solarsim.api.ModManifest;
import net.notaglitch.solarsim.api.json.ModJson;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Inspects a {@code .ssmod} or {@code .jar} archive safely before any class is loaded:
 * <ol>
 *   <li>Zip-slip, entry-count, and zip-bomb size/ratio checks</li>
 *   <li>{@code mod.json} parsing and validation</li>
 *   <li>{@code META-INF/SOLARSIM.MF} SHA-256 entry integrity verification (when present)</li>
 *   <li>Optional {@code META-INF/SOLARSIM.SIG} RFC 8032 Ed25519 author signature verification</li>
 *   <li>Static bytecode allowlist verification for all JVM {@code .class} and Android {@code classes*.dex}</li>
 * </ol>
 */
public final class ModArchiveInspector {
    public static final int MAX_ENTRIES = 4096;
    public static final long MAX_TOTAL_UNCOMPRESSED_BYTES = 64L * 1024L * 1024L;
    public static final long MAX_SINGLE_ENTRY_BYTES = 32L * 1024L * 1024L;
    public static final String MANIFEST_PATH = "META-INF/SOLARSIM.MF";
    public static final String SIG_PATH = "META-INF/SOLARSIM.SIG";

    public enum SignatureStatus {
        UNSIGNED,
        VALID_SIGNED,
        INVALID_SIGNATURE
    }

    public record InspectionResult(
            ModManifest manifest,
            String archiveSha256,
            SignatureStatus signatureStatus,
            String signerFingerprint,
            String signerLabel,
            List<SandboxViolation> violations,
            boolean hasJvmClasses,
            boolean hasDexBytecode
    ) {
        public boolean passed() {
            if (manifest == null) return false;
            if (signatureStatus == SignatureStatus.INVALID_SIGNATURE) return false;
            for (SandboxViolation v : violations) {
                if (v.severity() == SandboxViolation.Severity.ERROR) return false;
            }
            return true;
        }
    }

    private ModArchiveInspector() {}

    public static InspectionResult inspect(byte[] archiveBytes, boolean verifyJvm, boolean verifyDex) {
        List<SandboxViolation> violations = new ArrayList<>();
        String archiveSha = Ed25519Signer.sha256Hex(archiveBytes);
        Map<String, byte[]> entries = new LinkedHashMap<>();
        long totalBytes = 0;

        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(archiveBytes))) {
            ZipEntry entry;
            int count = 0;
            while ((entry = zis.getNextEntry()) != null) {
                count++;
                if (count > MAX_ENTRIES) {
                    violations.add(error("archive", "entries", "Archive exceeds max entry limit (" + MAX_ENTRIES + ")", ""));
                    return fail(archiveSha, violations);
                }
                String name = entry.getName().replace('\\', '/');
                if (isZipSlip(name)) {
                    violations.add(error("archive", name, "Zip-slip path traversal attempt detected", "Remove unsafe paths from archive."));
                    return fail(archiveSha, violations);
                }
                if (entry.isDirectory()) continue;

                byte[] data = readBounded(zis, MAX_SINGLE_ENTRY_BYTES);
                if (data == null) {
                    violations.add(error("archive", name, "Entry exceeds max size limit (" + MAX_SINGLE_ENTRY_BYTES + " bytes)", ""));
                    return fail(archiveSha, violations);
                }
                totalBytes += data.length;
                if (totalBytes > MAX_TOTAL_UNCOMPRESSED_BYTES) {
                    violations.add(error("archive", "size", "Archive exceeds max uncompressed size (64 MB)", ""));
                    return fail(archiveSha, violations);
                }
                if (entries.put(name, data) != null) {
                    // some readers take the first and some the last
                    violations.add(error("archive", name, "Two entries have this name", "Build with solarsim-gradle-plugin."));
                    return fail(archiveSha, violations);
                }
            }
        } catch (IOException e) {
            violations.add(error("archive", "zip", "Failed to read archive: " + e.getMessage(), "Ensure the file is a valid .ssmod or .jar archive."));
            return fail(archiveSha, violations);
        }

        // 1. Parse mod.json
        byte[] modJsonBytes = entries.get("mod.json");
        if (modJsonBytes == null) {
            violations.add(error("archive", "mod.json", "Missing mod.json manifest at archive root", "Build with solarsim-gradle-plugin."));
            return fail(archiveSha, violations);
        }
        ModManifest manifest;
        try {
            manifest = ModManifest.fromJson(new String(modJsonBytes, StandardCharsets.UTF_8));
        } catch (RuntimeException e) {
            violations.add(error("mod.json", "parse", "Invalid mod.json: " + e.getMessage(), "Validate mod.json schema."));
            return fail(archiveSha, violations);
        }

        // 2. Verify SHA-256 manifest if present
        byte[] mfBytes = entries.get(MANIFEST_PATH);
        if (mfBytes != null) {
            verifyDigestManifest(mfBytes, entries, violations);
        }

        // 3. Verify optional Ed25519 signature
        SignatureStatus sigStatus = SignatureStatus.UNSIGNED;
        String signerFp = null;
        String signerLabel = null;
        byte[] sigBytes = entries.get(SIG_PATH);
        if (sigBytes != null) {
            if (mfBytes == null) {
                sigStatus = SignatureStatus.INVALID_SIGNATURE;
                violations.add(error(SIG_PATH, "signature", "Signature present without META-INF/SOLARSIM.MF", ""));
            } else {
                try {
                    Map<String, Object> sigJson = ModJson.parseObject(new String(sigBytes, StandardCharsets.UTF_8));
                    String pubKeyStr = ModJson.getString(sigJson, "publicKey", "");
                    String sigB64 = ModJson.getString(sigJson, "signature", "");
                    signerLabel = ModJson.getString(sigJson, "signerLabel", "");
                    byte[] pubKey = Ed25519Signer.decodePublicKey(pubKeyStr);
                    signerFp = Ed25519Signer.fingerprint(pubKey);
                    byte[] sigRaw = java.util.Base64.getDecoder().decode(sigB64);
                    if (Ed25519Signer.verify(pubKey, mfBytes, sigRaw)) {
                        sigStatus = SignatureStatus.VALID_SIGNED;
                    } else {
                        sigStatus = SignatureStatus.INVALID_SIGNATURE;
                        violations.add(error(SIG_PATH, signerFp, "Ed25519 signature verification failed (archive may be tampered)", "Re-sign or re-download from the author."));
                    }
                } catch (RuntimeException e) {
                    sigStatus = SignatureStatus.INVALID_SIGNATURE;
                    violations.add(error(SIG_PATH, "signature", "Malformed Ed25519 signature: " + e.getMessage(), ""));
                }
            }
        }

        // 4. Collect all mod class names for intra-mod allowlisting
        Set<String> modClassNames = new HashSet<>();
        boolean hasJvm = false;
        boolean hasDex = false;
        for (Map.Entry<String, byte[]> e : entries.entrySet()) {
            if (e.getKey().endsWith(".class")) {
                hasJvm = true;
                String cn = JvmClassVerifier.readClassName(e.getValue());
                if (cn != null) modClassNames.add(cn);
            } else if (e.getKey().endsWith(".dex")) {
                hasDex = true;
                modClassNames.addAll(DexBytecodeVerifier.readDefinedClasses(e.getValue()));
            }
        }

        for (String pkg : manifest.allowedPackages()) if (SandboxPolicy.isReserved(pkg))
            violations.add(error("mod.json", pkg, "A mod can't have this package", "Put your classes in a package of your own, such as com.example.mymod."));
        for (String cn : modClassNames) if (SandboxPolicy.isReserved(cn))
            violations.add(error("archive", cn, "This name belongs to Java, Android or the game", "Put your classes in a package of your own, such as com.example.mymod."));

        // 5. Verify JVM bytecode
        if (verifyJvm) {
            for (Map.Entry<String, byte[]> e : entries.entrySet()) {
                if (e.getKey().endsWith(".class")) {
                    violations.addAll(JvmClassVerifier.verify(e.getKey(), e.getValue(), modClassNames, manifest.allowedPackages()));
                }
            }
        }

        // 6. Verify Android DEX bytecode
        if (verifyDex) {
            for (Map.Entry<String, byte[]> e : entries.entrySet()) {
                if (e.getKey().endsWith(".dex")) {
                    violations.addAll(DexBytecodeVerifier.verify(e.getKey(), e.getValue(), modClassNames, manifest.allowedPackages()));
                }
            }
        }

        return new InspectionResult(manifest, archiveSha, sigStatus, signerFp, signerLabel, violations, hasJvm, hasDex);
    }

    /** Generates canonical META-INF/SOLARSIM.MF content mapping sorted archive paths to SHA-256 hex. */
    public static byte[] buildDigestManifest(Map<String, byte[]> archiveEntries) {
        TreeMap<String, String> digests = new TreeMap<>();
        for (Map.Entry<String, byte[]> e : archiveEntries.entrySet()) {
            String name = e.getKey().replace('\\', '/');
            if (name.equals(MANIFEST_PATH) || name.equals(SIG_PATH)) continue;
            digests.put(name, Ed25519Signer.sha256Hex(e.getValue()));
        }
        StringBuilder sb = new StringBuilder("SOLARSIM-MANIFEST-V1\n");
        for (Map.Entry<String, String> e : digests.entrySet()) {
            sb.append(e.getValue()).append("  ").append(e.getKey()).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** Creates JSON payload for META-INF/SOLARSIM.SIG signing META-INF/SOLARSIM.MF bytes. */
    public static byte[] buildSignatureFile(byte[] manifestBytes, Ed25519Signer.KeyPair keyPair, String signerLabel) {
        byte[] sig = Ed25519Signer.sign(keyPair.privateKeySeed(), manifestBytes);
        Map<String, Object> obj = new LinkedHashMap<>();
        obj.put("algorithm", "Ed25519");
        obj.put("fingerprint", keyPair.fingerprint());
        obj.put("signerLabel", signerLabel == null ? "" : signerLabel);
        obj.put("publicKey", keyPair.encodePublic());
        obj.put("signature", java.util.Base64.getEncoder().encodeToString(sig));
        return ModJson.stringifyPretty(obj).getBytes(StandardCharsets.UTF_8);
    }

    private static void verifyDigestManifest(byte[] mfBytes, Map<String, byte[]> entries, List<SandboxViolation> violations) {
        String text = new String(mfBytes, StandardCharsets.UTF_8);
        Map<String, String> expected = new HashMap<>();
        for (String line : text.split("\\r?\\n")) {
            if (line.isBlank() || line.equals("SOLARSIM-MANIFEST-V1")) continue;
            int sep = line.indexOf("  ");
            if (sep <= 0) {
                violations.add(error(MANIFEST_PATH, line, "Malformed digest manifest line", ""));
                return;
            }
            expected.put(line.substring(sep + 2), line.substring(0, sep));
        }
        for (Map.Entry<String, String> exp : expected.entrySet()) {
            byte[] data = entries.get(exp.getKey());
            if (data == null) {
                violations.add(error(MANIFEST_PATH, exp.getKey(), "Signed archive entry is missing", ""));
            } else {
                String actual = Ed25519Signer.sha256Hex(data);
                if (!actual.equalsIgnoreCase(exp.getValue())) {
                    violations.add(error(MANIFEST_PATH, exp.getKey(), "SHA-256 mismatch (file tampered)", "Re-download the mod archive."));
                }
            }
        }
        for (String name : entries.keySet()) {
            if (name.equals(MANIFEST_PATH) || name.equals(SIG_PATH)) continue;
            if (!expected.containsKey(name)) {
                violations.add(error(MANIFEST_PATH, name, "Unlisted entry added after manifest signing", "Archive has been modified."));
            }
        }
    }

    private static boolean isZipSlip(String name) {
        if (name.startsWith("/") || name.startsWith("\\") || name.contains(":")) return true;
        for (String seg : name.split("/")) {
            if (seg.equals("..")) return true;
        }
        return false;
    }

    private static byte[] readBounded(ZipInputStream zis, long maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int read;
        long total = 0;
        while ((read = zis.read(buf)) >= 0) {
            total += read;
            if (total > maxBytes) return null;
            out.write(buf, 0, read);
        }
        return out.toByteArray();
    }

    private static SandboxViolation error(String loc, String sym, String reason, String hint) {
        return new SandboxViolation(SandboxViolation.Severity.ERROR, loc, sym, reason, hint);
    }

    private static InspectionResult fail(String archiveSha, List<SandboxViolation> violations) {
        return new InspectionResult(null, archiveSha, SignatureStatus.UNSIGNED, null, null, violations, false, false);
    }
}
