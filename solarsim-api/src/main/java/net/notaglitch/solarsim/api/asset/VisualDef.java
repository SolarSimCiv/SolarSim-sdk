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
        ParticleDef particles,
        /** ICON: what it is drawn from, the first at the back, when it has no file. Since 0.8.8c8.7-snapshot5 */
        List<IconShape> shapes
) {
    public enum Kind { SHIP, ICON, SOUND, MUSIC, EFFECT }

    /** the most shapes in an icon, and the most x, y pairs in all of them */
    public static final int MAX_ICON_SHAPES = 64, MAX_ICON_POINTS = 2048;

    /** Anything that isn't an icon made of shapes. */
    public VisualDef(Kind kind, ModId target, List<ArtLayer> layers, String file, String intro, String outro, double volume, ParticleDef particles) {
        this(kind, target, layers, file, intro, outro, volume, particles, List.of());
    }

    /**
     * One shape of an icon. The middle of the icon is 0, 0 and its edges are at -1 and 1, with y down. The game works the
     * shapes out at the size the icon is on the screen, so it is sharp at every zoom.
     */
    public record IconShape(
            Form form,
            /** DISC, RING, GLOW: its middle. CURVE, POLYGON: x, y pairs */
            List<Double> points,
            /** DISC, RING, GLOW */
            double radius,
            /** RING, CURVE: how thick the line is */
            double width,
            /** RING: an arc from one angle to the other, in degrees clockwise from the right; 0 and 360 for all of it */
            double from, double to,
            /** GLOW: how fast it fades from its middle: 1 evenly, more for a smaller core */
            double power,
            int color
    ) {
        public enum Form { DISC, RING, CURVE, POLYGON, GLOW }
    }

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
        List<IconShape> shapes = List.of();
        switch (kind) {
            case SHIP -> {
                for (Object l : ModJson.getArray(o, "layers")) layers.add(layer(object(l)));
                if (layers.isEmpty() || layers.size() > 16) throw new IllegalArgumentException(target + " needs 1 to 16 layers");
            }
            case ICON -> {
                file = path(o, "image", ".png", false);
                shapes = shapes(ModJson.getArray(o, "shapes"));
                if ((file == null) == shapes.isEmpty()) throw new IllegalArgumentException(target + " needs an image or shapes, and not both");
            }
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
        return new VisualDef(kind, target, List.copyOf(layers), file, intro, outro, num(o, "volume", 1, 0, 1), particles, shapes);
    }

    /** Shapes as an icon has them in {@code data/visuals/*.json}. */
    public static List<IconShape> shapes(List<?> all) {
        if (all.size() > MAX_ICON_SHAPES) throw new IllegalArgumentException("an icon has up to " + MAX_ICON_SHAPES + " shapes");
        List<IconShape> out = new ArrayList<>();
        int points = 0;
        for (Object s : all) {
            IconShape one = shape(object(s));
            points += one.points().size() / 2;
            out.add(one);
        }
        if (points > MAX_ICON_POINTS) throw new IllegalArgumentException("an icon has up to " + MAX_ICON_POINTS + " points in all of its shapes");
        return List.copyOf(out);
    }

    private static IconShape shape(Map<String, Object> o) {
        IconShape.Form form = null;
        for (IconShape.Form f : IconShape.Form.values()) if (o.containsKey(f.name().toLowerCase(java.util.Locale.ROOT))) {
            if (form != null) throw new IllegalArgumentException("a shape is one of disc, ring, curve, polygon or glow, and not two");
            form = f;
        }
        if (form == null) throw new IllegalArgumentException("a shape needs one of disc, ring, curve, polygon or glow");
        String name = form.name().toLowerCase(java.util.Locale.ROOT);
        List<Double> at = new ArrayList<>();
        for (Object n : ModJson.getArray(o, name)) {
            if (!(n instanceof Number) || !(Math.abs(((Number) n).doubleValue()) <= 4)) throw new IllegalArgumentException(name + " must be numbers from -4 to 4");
            at.add(((Number) n).doubleValue());
        }
        double radius = 0;
        if (form == IconShape.Form.CURVE || form == IconShape.Form.POLYGON) {
            int least = form == IconShape.Form.CURVE ? 2 : 3;
            if (at.size() < least * 2 || at.size() > 512 || at.size() % 2 != 0) throw new IllegalArgumentException("a " + name + " needs " + least + " to 256 x, y pairs");
        } else {
            if (at.size() != 3 || !(at.get(2) > 0)) throw new IllegalArgumentException("a " + name + " is x, y and a radius above 0");
            radius = at.remove(2);
        }
        return new IconShape(form, List.copyOf(at), radius, num(o, "width", 0.06, 0.001, 4), num(o, "from", 0, -720, 720), num(o, "to", 360, -720, 720),
                num(o, "power", 2, 0.1, 20), color(o, "color", 0xFFFFFFFF));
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
