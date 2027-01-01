package net.notaglitch.solarsim.sandbox;

import net.notaglitch.solarsim.api.ModDependency;
import net.notaglitch.solarsim.api.ModManifest;
import net.notaglitch.solarsim.api.ModPlatform;
import net.notaglitch.solarsim.api.json.ModJson;
import net.notaglitch.solarsim.api.script.Script;
import net.notaglitch.solarsim.api.script.ScriptException;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The game's archive check as a program, for sites that accept mods: reads one archive from standard input and
 * writes the outcome as JSON to standard output. It never loads or runs anything in the archive.
 */
public final class ModCheck {
    private static final int MAX_ARCHIVE_BYTES = 64 * 1024 * 1024;
    private static final int MAX_REASONS = 20;

    private ModCheck() {}

    public static void main(String[] args) throws Exception {
        PrintStream out = System.out;
        System.setOut(System.err); // only the outcome goes to standard output
        byte[] archive = System.in.readNBytes(MAX_ARCHIVE_BYTES + 1);
        out.write(ModJson.stringify(check(archive)).getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    static Map<String, Object> check(byte[] archive) {
        if (archive.length > MAX_ARCHIVE_BYTES) return refused("The archive is over 64 MB");
        ModArchiveInspector.InspectionResult r;
        try {
            r = ModArchiveInspector.inspect(archive, true, true);
        } catch (RuntimeException | StackOverflowError | OutOfMemoryError e) {
            return refused("The archive is damaged or too complex to check");
        }
        List<Object> reasons = new ArrayList<>();
        for (SandboxViolation v : r.violations())
            if (v.severity() == SandboxViolation.Severity.ERROR && reasons.size() < MAX_REASONS)
                reasons.add(v.location() + ": " + v.reason() + (v.symbol() == null || v.symbol().isEmpty() ? "" : " (" + v.symbol() + ")"));
        boolean passed = r.passed();
        if (passed && r.manifest() != null) for (String mistake : content(archive, r.manifest().id())) {
            passed = false;
            if (reasons.size() < MAX_REASONS) reasons.add(mistake);
        }
        if (!r.passed() && reasons.isEmpty()) reasons.add("The archive didn't pass the check");

        Map<String, Object> o = new LinkedHashMap<>();
        o.put("passed", passed);
        o.put("reasons", reasons);
        o.put("sha256", r.archiveSha256());
        boolean signed = r.signatureStatus() == ModArchiveInspector.SignatureStatus.VALID_SIGNED;
        o.put("signed", signed);
        o.put("signerFingerprint", signed ? r.signerFingerprint() : null);
        o.put("signerLabel", signed ? r.signerLabel() : null);
        if (r.manifest() != null) o.put("manifest", describe(r.manifest()));
        return o;
    }

    /** mistakes in the data files and scripts of an archive that has passed the check above, so its size is known to be sane */
    private static List<String> content(byte[] archive, String modId) {
        Map<String, String> data = new java.util.TreeMap<>(), scripts = new java.util.TreeMap<>();
        try (var zip = new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(archive))) {
            for (java.util.zip.ZipEntry e; (e = zip.getNextEntry()) != null; ) {
                String name = e.getName().replace('\\', '/');
                if (e.isDirectory() || !ModDataCheck.reads(name) && !Script.isScript(name)) continue;
                (Script.isScript(name) ? scripts : data).put(name, new String(zip.readAllBytes(), StandardCharsets.UTF_8));
            }
            List<String> out = new ArrayList<>(ModDataCheck.problems(data, modId));
            if (!scripts.isEmpty()) try {
                Script.compile(scripts);
            } catch (ScriptException e) {
                out.add(e.getMessage());
            }
            return out;
        } catch (java.io.IOException | RuntimeException | StackOverflowError e) {
            return List.of("The mod's data can't be read");
        }
    }

    private static Map<String, Object> describe(ModManifest m) {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("id", m.id());
        o.put("version", m.version());
        o.put("apiVersion", m.apiVersion());
        o.put("minGameVersion", m.minGameVersion());
        o.put("side", m.side().name().toLowerCase(Locale.ROOT));
        List<Object> platforms = new ArrayList<>();
        for (ModPlatform p : m.platforms()) platforms.add(p.id());
        o.put("platforms", platforms);
        List<Object> needs = new ArrayList<>();
        for (ModDependency d : m.dependencies()) {
            Map<String, Object> need = new LinkedHashMap<>();
            need.put("id", d.id());
            need.put("version", d.versionRange());
            need.put("optional", d.optional());
            needs.add(need);
        }
        o.put("dependencies", needs);
        return o;
    }

    private static Map<String, Object> refused(String why) {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("passed", false);
        o.put("reasons", List.of(why));
        return o;
    }
}
