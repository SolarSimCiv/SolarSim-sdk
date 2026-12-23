package net.notaglitch.solarsim.api.asset;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.json.ModJson;
import net.notaglitch.solarsim.api.registry.RegistryJsonLoader;

/**
 * One entry of a {@code data/visuals/*.json} file: the look or sound of something in the game or in a mod.
 * Paths are inside the mod's {@code assets/} folder. Since 0.8.8c8.7-snapshot2.
 */
public record VisualDef(
        Kind kind,
        /** what it is for: a mod's own id, or one of the game's */
        ModId target,
        /** SHIP: drawn in order, the first at the back */
        List<ArtLayer> layers,
        /** ICON, SOUND: the file. MUSIC: the part that repeats */
        String file,
        /** MUSIC: played once before and after the repeating part; null for none */
        String intro,
        String outro,
        double volume,
        /** EFFECT */
        ParticleDef particles
) {
    public enum Kind { SHIP, ICON, SOUND, MUSIC, EFFECT }

    /** One layer of a ship: exactly one of a sprite, a model or a polygon. Sizes are in ship units; most ships are about 20 long. */
    public record ArtLayer(
            String sprite, int columns, int rows, int frames, double fps,
            String model, String texture, Map<String, Integer> materials, double tilt,
            List<Double> polygon, int fill, int stroke, double strokeWidth,
            double x, double y, double width, double height, double rotation,
            /** degrees a second */
            double spin,
            /** 0 to 1: how far it fades in and out, once a second */
            double pulse,
            double alpha,
            /** drawn only while the ship is under way */
            boolean movingOnly
    ) {}

    /** A burst of particles. */
    public record ParticleDef(int count, double seconds, double speed, double size, double endSize, int color, int endColor,
                              double gravity, double angle, double spread, String sprite) {}

    /** Reads a visuals file: one entry, or {@code {"visuals": [...]}}. Throws IllegalArgumentException with what is wrong. */
    public static List<VisualDef> parse(String json, String namespace) {
        Map<String, Object> root = ModJson.parseObject(json);
        List<VisualDef> out = new ArrayList<>();
        if (!root.containsKey("visuals")) out.add(one(root, namespace));
        else for (Object o : ModJson.getArray(root, "visuals")) out.add(one(object(o), namespace));
        if (out.size() > 512) throw new IllegalArgumentException("more than 512 visuals in one file");
        return out;
    }

    /** every asset file this entry uses */
    public List<String> files() {
        List<String> out = new ArrayList<>();
        for (String s : new String[]{file, intro, outro, particles == null ? null : particles.sprite()}) if (s != null) out.add(s);
        for (ArtLayer l : layers) for (String s : new String[]{l.sprite(), l.model(), l.texture()}) if (s != null) out.add(s);
        return out;
    }

    private static VisualDef one(Map<String, Object> o, String ns) {
        Kind kind;
        try { kind = Kind.valueOf(ModJson.getString(o, "type", "").toUpperCase(java.util.Locale.ROOT)); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException("type must be ship, icon, sound, music or effect"); }
        ModId target = ModId.parseWithDefaultNamespace(ModJson.getString(o, "target", ModJson.getString(o, "id", null)), ns);
        if (!ns.equals(target.namespace()) && !"solarsim".equals(target.namespace())) throw new IllegalArgumentException("can't change another mod's " + target);
        if ("solarsim".equals(target.namespace()) && kind == Kind.EFFECT) throw new IllegalArgumentException("an effect needs an id of the mod's own");
        List<ArtLayer> layers = new ArrayList<>();
        String file = null, intro = null, outro = null;
        ParticleDef particles = null;
        switch (kind) {
            case SHIP -> {
                for (Object l : ModJson.getArray(o, "layers")) layers.add(layer(object(l)));
                if (layers.isEmpty() || layers.size() > 16) throw new IllegalArgumentException(target + " needs 1 to 16 layers");
            }
            case ICON -> file = path(o, "image", ".png", true);
            case SOUND -> file = path(o, "file", ".ogg", true);
            case MUSIC -> {
                file = path(o, "loop", ".ogg", true);
                intro = path(o, "intro", ".ogg", false);
                outro = path(o, "outro", ".ogg", false);
            }
            case EFFECT -> particles = new ParticleDef((int) num(o, "count", 24, 1, 200), num(o, "seconds", 0.8, 0.05, 10), num(o, "speed", 60, 0, 2000),
                    num(o, "size", 3, 0.1, 200), num(o, "endSize", 0, 0, 200), color(o, "color", 0xFFFFFFFF), color(o, "endColor", 0x00FFFFFF),
                    num(o, "gravity", 0, -2000, 2000), num(o, "angle", 0, -360, 360), num(o, "spread", 360, 0, 360), path(o, "sprite", ".png", false));
        }
        return new VisualDef(kind, target, List.copyOf(layers), file, intro, outro, num(o, "volume", 1, 0, 1), particles);
    }

    private static ArtLayer layer(Map<String, Object> o) {
        String sprite = path(o, "sprite", ".png", false), model = path(o, "model", ".obj", false);
        List<Double> polygon = new ArrayList<>();
        for (Object n : ModJson.getArray(o, "polygon")) {
            if (!(n instanceof Number) || !(Math.abs(((Number) n).doubleValue()) <= 1000)) throw new IllegalArgumentException("polygon must be numbers from -1000 to 1000");
            polygon.add(((Number) n).doubleValue());
        }
        if ((sprite == null ? 0 : 1) + (model == null ? 0 : 1) + (polygon.isEmpty() ? 0 : 1) != 1)
            throw new IllegalArgumentException("a layer needs one of sprite, model or polygon");
        if (!polygon.isEmpty() && (polygon.size() < 6 || polygon.size() > 512 || polygon.size() % 2 != 0))
            throw new IllegalArgumentException("a polygon needs 3 to 256 x, y pairs");
        int columns = (int) num(o, "columns", 1, 1, 64), rows = (int) num(o, "rows", 1, 1, 64);
        Map<String, Integer> materials = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, Object> e : ModJson.getObject(o, "materials").entrySet())
            materials.put(e.getKey(), RegistryJsonLoader.parseColor(String.valueOf(e.getValue()), 0xFFB0B8C8));
        double width = num(o, "width", 20, 0.1, 500);
        return new ArtLayer(sprite, columns, rows, (int) num(o, "frames", columns * rows, 1, columns * rows), num(o, "fps", 8, 0, 60),
                model, path(o, "texture", ".png", false), java.util.Collections.unmodifiableMap(materials), num(o, "tilt", 0, -90, 90),
                List.copyOf(polygon), color(o, "fill", polygon.isEmpty() ? 0 : 0xFFB0B8C8), color(o, "stroke", 0), num(o, "strokeWidth", 0.5, 0, 20),
                num(o, "x", 0, -500, 500), num(o, "y", 0, -500, 500), width, num(o, "height", width, 0.1, 500), num(o, "rotation", 0, -360, 360),
                num(o, "spin", 0, -3600, 3600), num(o, "pulse", 0, 0, 1), num(o, "alpha", 1, 0, 1), ModJson.getBoolean(o, "movingOnly", false));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> object(Object o) {
        if (!(o instanceof Map)) throw new IllegalArgumentException("expected an object");
        return (Map<String, Object>) o;
    }

    private static int color(Map<String, Object> o, String key, int def) {
        String s = ModJson.getString(o, key, null);
        return s == null ? def : RegistryJsonLoader.parseColor(s, def);
    }

    private static double num(Map<String, Object> o, String key, double def, double min, double max) {
        double v = ModJson.getDouble(o, key, def);
        if (!(v >= min && v <= max)) throw new IllegalArgumentException(key + " must be " + min + " to " + max);
        return v;
    }

    private static String path(Map<String, Object> o, String key, String ending, boolean needed) {
        String s = ModJson.getString(o, key, null);
        if (s == null || s.isBlank()) {
            if (needed) throw new IllegalArgumentException(key + " is required");
            return null;
        }
        if (s.startsWith("assets/")) s = s.substring(7);
        if (!s.endsWith(ending) || !ModId.isValid("mod:" + s)) throw new IllegalArgumentException(key + " must be a lowercase " + ending + " path inside assets/");
        return s;
    }
}
