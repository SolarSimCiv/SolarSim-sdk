package net.notaglitch.solarsim.api.asset;

import java.util.ArrayList;
import java.util.List;

/**
 * A small 3D model read from a Wavefront OBJ file: positions, optional texture coordinates, faces and material names.
 * +X is the ship's nose, +Y its port side and +Z faces the player. Since 0.8.8c8.7-snapshot2.
 */
public final class ModelData {
    private final float[] positions, uvs;
    private final int[] corners, uvCorners, materialOf;
    private final List<String> materials;
    private final float radius;

    private ModelData(float[] positions, float[] uvs, int[] corners, int[] uvCorners, int[] materialOf, List<String> materials) {
        this.positions = positions;
        this.uvs = uvs;
        this.corners = corners;
        this.uvCorners = uvCorners;
        this.materialOf = materialOf;
        this.materials = List.copyOf(materials);
        float r = 0;
        for (int i = 0; i < positions.length; i += 3)
            r = Math.max(r, positions[i] * positions[i] + positions[i + 1] * positions[i + 1] + positions[i + 2] * positions[i + 2]);
        radius = (float) Math.sqrt(r);
    }

    public int triangles() { return corners.length / 3; }
    /** the farthest any point is from the model's origin */
    public float radius() { return radius; }
    public List<String> materials() { return materials; }
    public String material(int triangle) { return materials.get(materialOf[triangle]); }
    /** x, y or z (axis 0 to 2) of a triangle's corner 0 to 2 */
    public float position(int triangle, int corner, int axis) { return positions[corners[triangle * 3 + corner] * 3 + axis]; }
    public boolean textured(int triangle) { return uvCorners[triangle * 3] >= 0 && uvCorners[triangle * 3 + 1] >= 0 && uvCorners[triangle * 3 + 2] >= 0; }
    /** u or v (axis 0 or 1) of a triangle's corner; v runs up, as in OBJ files */
    public float uv(int triangle, int corner, int axis) { return uvs[uvCorners[triangle * 3 + corner] * 2 + axis]; }

    public static ModelData parse(String obj) {
        List<float[]> v = new ArrayList<>(), vt = new ArrayList<>();
        List<int[]> tris = new ArrayList<>();
        List<String> materials = new ArrayList<>();
        materials.add("");
        int material = 0, lineNo = 0;
        for (String raw : obj.split("\n")) {
            lineNo++;
            int hash = raw.indexOf('#');
            String line = (hash < 0 ? raw : raw.substring(0, hash)).trim();
            if (line.isEmpty()) continue;
            String[] w = line.split("\\s+");
            try {
                switch (w[0]) {
                    case "v": v.add(numbers(w, 3)); break;
                    case "vt": vt.add(numbers(w, 2)); break;
                    case "usemtl": {
                        String name = w.length > 1 ? w[1] : "";
                        material = materials.indexOf(name);
                        if (material < 0) { material = materials.size(); materials.add(name); }
                        if (materials.size() > 64) throw new IllegalArgumentException("more than 64 materials");
                        break;
                    }
                    case "f": {
                        if (w.length < 4 || w.length > 33) throw new IllegalArgumentException("a face needs 3 to 32 corners");
                        int[] a = corner(w[1], v.size(), vt.size()), b = corner(w[2], v.size(), vt.size());
                        for (int i = 3; i < w.length; i++) {
                            int[] c = corner(w[i], v.size(), vt.size());
                            tris.add(new int[]{a[0], b[0], c[0], a[1], b[1], c[1], material});
                            b = c;
                        }
                        if (tris.size() > AssetRules.MAX_MODEL_TRIANGLES) throw new IllegalArgumentException("more than " + AssetRules.MAX_MODEL_TRIANGLES + " triangles");
                        break;
                    }
                    default: // normals, groups, smoothing and material libraries aren't needed
                }
            } catch (RuntimeException e) {
                throw new IllegalArgumentException("model line " + lineNo + ": " + (e instanceof NumberFormatException ? "not a number" : e.getMessage()));
            }
        }
        if (tris.isEmpty()) throw new IllegalArgumentException("model has no faces");
        float[] ps = new float[v.size() * 3], ts = new float[vt.size() * 2];
        for (int i = 0; i < v.size(); i++) System.arraycopy(v.get(i), 0, ps, i * 3, 3);
        for (int i = 0; i < vt.size(); i++) System.arraycopy(vt.get(i), 0, ts, i * 2, 2);
        int n = tris.size();
        int[] cs = new int[n * 3], us = new int[n * 3], ms = new int[n];
        for (int i = 0; i < n; i++) {
            int[] t = tris.get(i);
            for (int k = 0; k < 3; k++) { cs[i * 3 + k] = t[k]; us[i * 3 + k] = t[3 + k]; }
            ms[i] = t[6];
        }
        return new ModelData(ps, ts, cs, us, ms, materials);
    }

    private static float[] numbers(String[] w, int n) {
        if (w.length <= n) throw new IllegalArgumentException("needs " + n + " numbers");
        float[] out = new float[n];
        for (int i = 0; i < n; i++) {
            out[i] = Float.parseFloat(w[i + 1]);
            if (!(Math.abs(out[i]) <= 1e6f)) throw new IllegalArgumentException("number out of range");
        }
        return out;
    }

    private static int[] corner(String s, int points, int uvs) {
        int slash = s.indexOf('/');
        String p = slash < 0 ? s : s.substring(0, slash), rest = slash < 0 ? "" : s.substring(slash + 1);
        int slash2 = rest.indexOf('/');
        String t = slash2 < 0 ? rest : rest.substring(0, slash2);
        return new int[]{index(p, points), t.isEmpty() ? -1 : index(t, uvs)};
    }

    private static int index(String s, int count) {
        int i = Integer.parseInt(s);
        i = i < 0 ? count + i : i - 1;
        if (i < 0 || i >= count) throw new IllegalArgumentException("corner " + s + " doesn't exist");
        return i;
    }
}
