package net.notaglitch.solarsim.sandbox;

import com.android.tools.r8.D8;
import com.android.tools.r8.D8Command;
import com.android.tools.r8.OutputMode;
import net.notaglitch.solarsim.api.ModManifest;
import net.notaglitch.solarsim.api.ModSide;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;

public class SandboxSecurityTest {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private Path compileJava(String className, String source) throws Exception {
        Path srcDir = tmp.newFolder().toPath();
        Path outDir = tmp.newFolder().toPath();
        Path srcFile = srcDir.resolve(className + ".java");
        Files.createDirectories(srcFile.getParent());
        Files.writeString(srcFile, source, StandardCharsets.UTF_8);

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull("JDK compiler required for sandbox tests", compiler);
        int code = compiler.run(null, null, null, "--release", "17", "-d", outDir.toString(), srcFile.toString());
        assertEquals("javac failed for " + className, 0, code);
        return outDir;
    }

    private byte[] dexClasses(Path classDir) throws Exception {
        Path dexOut = tmp.newFolder().toPath();
        D8Command.Builder builder = D8Command.builder()
                .setMinApiLevel(21)
                .setOutput(dexOut, OutputMode.DexIndexed);
        try (var stream = Files.walk(classDir)) {
            for (Path p : stream.filter(f -> f.toString().endsWith(".class")).toList()) {
                builder.addProgramFiles(p);
            }
        }
        D8.run(builder.build());
        return Files.readAllBytes(dexOut.resolve("classes.dex"));
    }

    private void assertBlockedJvmAndDex(String className, String source) throws Exception {
        Path outDir = compileJava(className, source);
        byte[] cls = Files.readAllBytes(outDir.resolve(className + ".class"));
        List<SandboxViolation> jvmViolations = JvmClassVerifier.verify(className + ".class", cls, Set.of(className), List.of("evil"));
        assertFalse("JVM verifier MUST block " + className, jvmViolations.isEmpty());

        byte[] dex = dexClasses(outDir);
        List<SandboxViolation> dexViolations = DexBytecodeVerifier.verify("classes.dex", dex, Set.of(className), List.of("evil"));
        assertFalse("DEX verifier MUST block " + className, dexViolations.isEmpty());
    }

    @Test
    public void blocksRuntimeExec() throws Exception {
        assertBlockedJvmAndDex("evil/ExecMod", """
                package evil;
                public class ExecMod {
                    public void boom() throws Exception {
                        Runtime.getRuntime().exec("calc.exe");
                    }
                }
                """);
    }

    @Test
    public void blocksProcessBuilder() throws Exception {
        assertBlockedJvmAndDex("evil/PbMod", """
                package evil;
                public class PbMod {
                    public void boom() throws Exception {
                        new ProcessBuilder("id").start();
                    }
                }
                """);
    }

    @Test
    public void blocksReflectionAndMethodHandles() throws Exception {
        assertBlockedJvmAndDex("evil/ReflectMod", """
                package evil;
                public class ReflectMod {
                    public Object boom() throws Exception {
                        Class<?> c = Class.forName("java.lang.Runtime");
                        return c.getMethod("getRuntime").invoke(null);
                    }
                }
                """);
        assertBlockedJvmAndDex("evil/MhMod", """
                package evil;
                import java.lang.invoke.MethodHandles;
                public class MhMod {
                    public Object boom() {
                        return MethodHandles.lookup();
                    }
                }
                """);
    }

    @Test
    public void blocksFilesystemAndDeserialization() throws Exception {
        assertBlockedJvmAndDex("evil/FileMod", """
                package evil;
                import java.io.File;
                public class FileMod {
                    public boolean boom() { return new File("/etc/passwd").exists(); }
                }
                """);
        assertBlockedJvmAndDex("evil/NioMod", """
                package evil;
                import java.nio.file.Files;
                import java.nio.file.Path;
                public class NioMod {
                    public byte[] boom() throws Exception { return Files.readAllBytes(Path.of("secret")); }
                }
                """);
        assertBlockedJvmAndDex("evil/DeserMod", """
                package evil;
                import java.io.*;
                public class DeserMod {
                    public Object boom(byte[] data) throws Exception {
                        return new ObjectInputStream(new ByteArrayInputStream(data)).readObject();
                    }
                }
                """);
    }

    @Test
    public void blocksNetworkingAndNativeAndSystemExit() throws Exception {
        assertBlockedJvmAndDex("evil/NetMod", """
                package evil;
                import java.net.Socket;
                public class NetMod {
                    public void boom() throws Exception { new Socket("127.0.0.1", 80).close(); }
                }
                """);
        assertBlockedJvmAndDex("evil/NativeMod", """
                package evil;
                public class NativeMod {
                    public native void pwn();
                }
                """);
        assertBlockedJvmAndDex("evil/ExitMod", """
                package evil;
                public class ExitMod {
                    public void bye() { System.exit(1); }
                }
                """);
        assertBlockedJvmAndDex("evil/EnvMod", """
                package evil;
                public class EnvMod {
                    public String env() { return System.getenv("PATH"); }
                }
                """);
    }

    @Test
    public void blocksAwtAndRawThreads() throws Exception {
        assertBlockedJvmAndDex("evil/AwtMod", """
                package evil;
                import java.awt.Robot;
                public class AwtMod {
                    public void boom() throws Exception { new Robot(); }
                }
                """);
        assertBlockedJvmAndDex("evil/ThreadMod", """
                package evil;
                public class ThreadMod {
                    public void boom() { new Thread(() -> {}).start(); }
                }
                """);
    }

    @Test
    public void allowsCleanJava17LambdasStreamsRecordsAndConcat() throws Exception {
        Path outDir = compileJava("good/CleanMod", """
                package good;
                import java.util.*;
                import java.util.stream.*;
                public class CleanMod {
                    public record Item(String name, int power) {}
                    public String summarize(List<Item> items) {
                        long t = System.currentTimeMillis();
                        List<String> names = items.stream()
                                .filter(i -> i.power() > 5)
                                .map(Item::name)
                                .collect(Collectors.toList());
                        return "Count=" + names.size() + " @" + t + " -> " + String.join(",", names);
                    }
                }
                """);
        // Verify all emitted classes (including CleanMod$Item)
        try (var stream = Files.walk(outDir)) {
            for (Path p : stream.filter(f -> f.toString().endsWith(".class")).toList()) {
                byte[] cls = Files.readAllBytes(p);
                List<SandboxViolation> v = JvmClassVerifier.verify(p.getFileName().toString(), cls, Set.of(), List.of("good"));
                assertTrue("Expected zero JVM violations in " + p + " but got: " + v, v.isEmpty());
            }
        }
        byte[] dex = dexClasses(outDir);
        List<SandboxViolation> dv = DexBytecodeVerifier.verify("classes.dex", dex, Set.of(), List.of("good"));
        assertTrue("Expected zero DEX violations in CleanMod but got: " + dv, dv.isEmpty());
    }

    @Test
    public void ed25519SignVerifyAndTamperDetection() {
        Ed25519Signer.KeyPair kp = Ed25519Signer.generateKeyPair();
        byte[] msg = "SolarSim-Ed25519-Test-Payload".getBytes(StandardCharsets.UTF_8);
        byte[] sig = Ed25519Signer.sign(kp.privateKeySeed(), msg);
        assertTrue(Ed25519Signer.verify(kp.publicKey(), msg, sig));

        byte[] tampered = msg.clone();
        tampered[0] ^= 1;
        assertFalse(Ed25519Signer.verify(kp.publicKey(), tampered, sig));

        Ed25519Signer.KeyPair other = Ed25519Signer.generateKeyPair();
        assertFalse(Ed25519Signer.verify(other.publicKey(), msg, sig));
    }

    @Test
    public void archiveInspectorValidatesSignedArchiveAndBlocksZipSlip() throws Exception {
        ModManifest m = new ModManifest("clean_mod", "Clean Mod", "1.0.0", "0.1.0", ModSide.UNIVERSAL,
                "desc", List.of("Author"), "good.CleanMod", null, null, List.of("good"), List.of(), null, List.of());
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("mod.json", m.toJson().getBytes(StandardCharsets.UTF_8));
        byte[] mf = ModArchiveInspector.buildDigestManifest(entries);
        Ed25519Signer.KeyPair kp = Ed25519Signer.generateKeyPair();
        byte[] sig = ModArchiveInspector.buildSignatureFile(mf, kp, "Author");
        entries.put(ModArchiveInspector.MANIFEST_PATH, mf);
        entries.put(ModArchiveInspector.SIG_PATH, sig);

        byte[] zip = makeZip(entries);
        ModArchiveInspector.InspectionResult ok = ModArchiveInspector.inspect(zip, true, true);
        assertTrue(ok.violations().toString(), ok.passed());
        assertEquals(ModArchiveInspector.SignatureStatus.VALID_SIGNED, ok.signatureStatus());
        assertEquals(kp.fingerprint(), ok.signerFingerprint());

        // Tamper mod.json
        entries.put("mod.json", m.toJson().replace("Clean Mod", "Evil Mod").getBytes(StandardCharsets.UTF_8));
        byte[] tamperedZip = makeZip(entries);
        ModArchiveInspector.InspectionResult bad = ModArchiveInspector.inspect(tamperedZip, true, true);
        assertFalse("Tampered signed archive must fail verification", bad.passed());

        // Zip-slip attempt
        Map<String, byte[]> slip = new LinkedHashMap<>();
        slip.put("../../evil.txt", "pwn".getBytes(StandardCharsets.UTF_8));
        ModArchiveInspector.InspectionResult slipRes = ModArchiveInspector.inspect(makeZip(slip), true, true);
        assertFalse("Zip-slip must be blocked", slipRes.passed());
    }

    @Test
    public void runtimeDelegationAllowsBootstrapOwnersWithoutWeakeningStaticPolicy() {
        assertTrue(SandboxPolicy.isRuntimeDelegationAllowed("java.lang.invoke.LambdaMetafactory"));
        assertTrue(SandboxPolicy.isRuntimeDelegationAllowed("java.lang.invoke.StringConcatFactory"));
        assertTrue(SandboxPolicy.isRuntimeDelegationAllowed("java.lang.runtime.ObjectMethods"));
        assertTrue(SandboxPolicy.isRuntimeDelegationAllowed("java.lang.runtime.SwitchBootstraps"));
        assertTrue(SandboxPolicy.isRuntimeDelegationAllowed("java.lang.invoke.MethodHandle"));
        assertFalse(SandboxPolicy.isRuntimeDelegationAllowed("java.lang.Runtime"));
        assertFalse(SandboxPolicy.isRuntimeDelegationAllowed("java.lang.ProcessBuilder"));
        // Layer 1 static policy must remain strictly blocked for direct bytecode references
        assertFalse(SandboxPolicy.isClassAllowed("java/lang/invoke/LambdaMetafactory", Set.of(), Set.of()));
        assertFalse(SandboxPolicy.isClassAllowed("java/lang/invoke/MethodHandle", Set.of(), Set.of()));
    }

    /** a whole archive with this class, as the game and the mod site check it */
    private ModArchiveInspector.InspectionResult archive(String className, String source, String packages, boolean dex) throws Exception {
        Path out = compileJava(className, source);
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("mod.json", ("{\"id\":\"evil\",\"name\":\"Evil\",\"version\":\"1.0.0\",\"side\":\"universal\",\"entrypoint\":\"" + className + "\",\"packages\":[" + packages + "]}").getBytes(StandardCharsets.UTF_8));
        if (dex) entries.put("classes.dex", dexClasses(out));
        else entries.put(className + ".class", Files.readAllBytes(out.resolve(className + ".class")));
        return ModArchiveInspector.inspect(makeZip(entries), true, true);
    }

    @Test
    public void aModCantClaimTheGamesOrJavasPackages() throws Exception {
        String evil = "public class Claim { void go() { System.exit(1); } }";
        for (boolean dex : new boolean[]{false, true}) {
            assertFalse(archive("Claim", evil, "\"good\"", dex).passed());
            for (String claim : new String[]{"\"java.lang\"", "\"java\"", "\"java/lang\"", "\" java.lang \"", "\"[Ljava/lang\"", "\"good\",\"java.lang.System\""})
                assertFalse(claim + " " + dex, archive("Claim", evil, claim, dex).passed());
        }
        for (String p : new String[]{"net.notaglitch.SolarSim", "net.notaglitch.solarsim.api", "android.os", "dalvik.system", "jdk.internal.misc", "sun.misc", "javax.script", "com.sun.jna", "org.json"})
            assertFalse(p, archive("Fine", "public class Fine { int two() { return 2; } }", "\"" + p + "\"", false).passed());
        assertFalse("too wide a name gives nothing", archive("Wide", "public class Wide { Object go() { return new java.net.Socket(); } }", "\"\",\"net\",\"j\",\"/\"", false).passed());
        assertTrue(archive("Fine", "public class Fine { int two() { return 2; } }", "\"com.example\",\"net.example.mod\"", false).passed());
    }

    @Test
    public void aClassNamedLikeOneOfJavasIsRefused() throws Exception {
        for (String name : new String[]{"java.lang.System", "net.notaglitch.SolarSim.Civ", "net.notaglitch.solarsim.api.ModId"}) {
            int dot = name.lastIndexOf('.');
            Path out = tmp.newFolder().toPath(), src = tmp.newFolder().toPath().resolve(name.substring(dot + 1) + ".java");
            Files.writeString(src, "package " + name.substring(0, dot) + "; public class " + name.substring(dot + 1) + " { public static void exit(int n) {} }");
            List<String> args = new java.util.ArrayList<>(List.of("-d", out.toString(), src.toString()));
            if (name.startsWith("java")) args.addAll(0, List.of("--patch-module", "java.base=" + src.getParent()));
            assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, args.toArray(String[]::new)));
            Map<String, byte[]> entries = new LinkedHashMap<>();
            entries.put("mod.json", "{\"id\":\"evil\",\"name\":\"Evil\",\"version\":\"1.0.0\",\"side\":\"universal\"}".getBytes(StandardCharsets.UTF_8));
            entries.put("x.class", Files.readAllBytes(out.resolve(name.replace('.', '/') + ".class")));
            assertFalse(name, ModArchiveInspector.inspect(makeZip(entries), true, true).passed());
        }
    }

    @Test
    public void allowedPackagesOfJavaHideNoWayOut() throws Exception {
        assertBlockedJvmAndDex("Writes", "public class Writes { void go() throws Exception { new java.util.Formatter(\"/tmp/x\").format(\"hi\").close(); } }");
        assertBlockedJvmAndDex("Bundles", "public class Bundles { Object go() { return java.util.ResourceBundle.getBundle(\"x\"); } }");
        assertBlockedJvmAndDex("Reads", "public class Reads { Object go() throws Exception { return new java.util.Scanner(new java.io.File(\"x\")); } }");
        assertBlockedJvmAndDex("Locales", "public class Locales { void go() { java.util.Locale.setDefault(java.util.Locale.ROOT); } }");
        assertBlockedJvmAndDex("Zones", "public class Zones { void go() { java.util.TimeZone.setDefault(null); } }");
        assertBlockedJvmAndDex("Async", "public class Async { void go() { java.util.concurrent.CompletableFuture.runAsync(() -> {}); } }");
    }

    @Test
    public void damagedAndHostileArchivesAreRefused() throws Exception {
        byte[] mod = "{\"id\":\"evil\",\"name\":\"Evil\",\"version\":\"1.0.0\",\"side\":\"universal\"}".getBytes(StandardCharsets.UTF_8);
        for (byte[] rubbish : new byte[][]{{}, {1, 2, 3}, "PK".getBytes(StandardCharsets.UTF_8), new byte[1 << 16]}) assertFalse(ModArchiveInspector.inspect(rubbish, true, true).passed());
        byte[] whole = makeZip(new LinkedHashMap<>(Map.of("mod.json", mod)));
        for (int cut = 1; cut < whole.length; cut += 7) ModArchiveInspector.inspect(java.util.Arrays.copyOf(whole, cut), true, true); // never throws
        for (String name : new String[]{"../a", "a/../../b", "..\\a", "/etc/x", "C:/x", "\\\\server\\x"}) {
            Map<String, byte[]> e = new LinkedHashMap<>();
            e.put("mod.json", mod);
            e.put(name, new byte[1]);
            assertFalse(name, ModArchiveInspector.inspect(makeZip(e), true, true).passed());
        }
        // the first of two entries would run where the last was looked at
        Map<String, byte[]> twice = new LinkedHashMap<>();
        twice.put("mod.json", mod);
        twice.put("a/classes.txt", new byte[]{1});
        twice.put("a\\classes.txt", new byte[]{2});
        assertFalse("the same name twice", ModArchiveInspector.inspect(makeZip(twice), true, true).passed());
        // a small file that unpacks to more than fits
        Map<String, byte[]> bomb = new LinkedHashMap<>();
        bomb.put("mod.json", mod);
        for (int i = 0; i < 5; i++) bomb.put("big" + i, new byte[20 << 20]);
        byte[] packed = makeZip(bomb);
        assertTrue(packed.length < 1 << 20);
        assertFalse(ModArchiveInspector.inspect(packed, true, true).passed());
        // code that isn't code
        for (String name : new String[]{"A.class", "classes.dex"}) {
            Map<String, byte[]> e = new LinkedHashMap<>();
            e.put("mod.json", mod);
            e.put(name, new byte[]{(byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE, 0, 0});
            assertFalse(name, ModArchiveInspector.inspect(makeZip(e), true, true).passed());
        }
    }

    private byte[] makeZip(Map<String, byte[]> entries) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (Map.Entry<String, byte[]> e : entries.entrySet()) {
                zos.putNextEntry(new ZipEntry(e.getKey()));
                zos.write(e.getValue());
                zos.closeEntry();
            }
        }
        return baos.toByteArray();
    }
}
