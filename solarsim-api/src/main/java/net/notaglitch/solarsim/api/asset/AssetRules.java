package net.notaglitch.solarsim.api.asset;

/**
 * The asset formats every client accepts and how big each may be. The game, the Gradle plugin and tools all use these rules.
 * Since 0.8.8c8.7-snapshot2.
 */
public final class AssetRules {
    private AssetRules() {}

    /** longest side of a picture or sprite sheet, in pixels */
    public static final int MAX_IMAGE_SIDE = 2048;
    /** longest side that Nintendo Wii can show; bigger pictures fall back there */
    public static final int MAX_PORTABLE_IMAGE_SIDE = 1024;
    public static final int MAX_IMAGE_BYTES = 4 << 20;
    public static final int MAX_ICON_SIDE = 256;
    public static final int MAX_ICON_BYTES = 256 << 10;
    public static final int MAX_SOUND_BYTES = 1 << 20;
    public static final int MAX_MUSIC_BYTES = 12 << 20;
    public static final int MAX_FONT_BYTES = 4 << 20;
    public static final int MAX_MODEL_BYTES = 512 << 10;
    public static final int MAX_MODEL_TRIANGLES = 2000;

    /** what is wrong with an asset file, or null if every client that supports its type can use it */
    public static String problem(String path, byte[] data) {
        if (path == null || data == null) return "missing file";
        String p = path.toLowerCase(java.util.Locale.ROOT);
        if (p.endsWith(".png")) return pngProblem(data, MAX_IMAGE_BYTES, MAX_IMAGE_SIDE);
        if (p.endsWith(".ogg")) return oggProblem(data, MAX_MUSIC_BYTES);
        if (p.endsWith(".ttf")) return fontProblem(data);
        if (p.endsWith(".obj")) {
            if (data.length > MAX_MODEL_BYTES) return "model is larger than " + (MAX_MODEL_BYTES >> 10) + " KB";
            try {
                ModelData.parse(new String(data, java.nio.charset.StandardCharsets.UTF_8));
                return null;
            } catch (IllegalArgumentException e) {
                return e.getMessage();
            }
        }
        if (p.endsWith(".jpg") || p.endsWith(".jpeg") || p.endsWith(".webp") || p.endsWith(".gif")) return "pictures must be PNG";
        if (p.endsWith(".mp3") || p.endsWith(".wav") || p.endsWith(".flac") || p.endsWith(".m4a")) return "sound must be Ogg Vorbis (.ogg)";
        if (p.endsWith(".otf") || p.endsWith(".woff") || p.endsWith(".woff2")) return "fonts must be TrueType (.ttf)";
        return null;
    }

    public static String pngProblem(byte[] a, int maxBytes, int maxSide) {
        if (a == null || a.length < 33 || (a[0] & 255) != 137 || a[1] != 'P' || a[2] != 'N' || a[3] != 'G'
                || a[4] != 13 || a[5] != 10 || a[6] != 26 || a[7] != 10
                || int32(a, 8) != 13 || a[12] != 'I' || a[13] != 'H' || a[14] != 'D' || a[15] != 'R') return "not a PNG picture";
        if (a.length > maxBytes) return "picture is larger than " + (maxBytes >> 10) + " KB";
        int w = int32(a, 16), h = int32(a, 20);
        if (w <= 0 || h <= 0 || w > maxSide || h > maxSide) return "picture is " + w + " x " + h + "; the most is " + maxSide + " on a side";
        return null;
    }

    /** the width and height of a picture that passed {@link #pngProblem} */
    public static int[] pngSize(byte[] a) { return new int[]{int32(a, 16), int32(a, 20)}; }

    public static String oggProblem(byte[] a, int maxBytes) {
        if (a == null || a.length < 58 || a[0] != 'O' || a[1] != 'g' || a[2] != 'g' || a[3] != 'S') return "not an Ogg file";
        if (a.length > maxBytes) return "sound is larger than " + (maxBytes >> 10) + " KB";
        int at = 27 + (a[26] & 255); // past the first page's segment table
        if (at + 16 > a.length || a[at] != 1 || a[at + 1] != 'v' || a[at + 2] != 'o' || a[at + 3] != 'r' || a[at + 4] != 'b'
                || a[at + 5] != 'i' || a[at + 6] != 's') return "Ogg file isn't Vorbis (Opus and others aren't supported)";
        int channels = a[at + 11] & 255;
        int rate = (a[at + 12] & 255) | (a[at + 13] & 255) << 8 | (a[at + 14] & 255) << 16 | (a[at + 15] & 255) << 24;
        if (channels < 1 || channels > 2) return "sound must be mono or stereo";
        if (rate < 8000 || rate > 48000) return "sound must be 8000 to 48000 Hz";
        return null;
    }

    public static String fontProblem(byte[] a) {
        if (a == null || a.length < 12 || !(int32(a, 0) == 0x00010000 || int32(a, 0) == 0x74727565)) return "not a TrueType font";
        return a.length > MAX_FONT_BYTES ? "font is larger than " + (MAX_FONT_BYTES >> 10) + " KB" : null;
    }

    private static int int32(byte[] a, int i) {
        return (a[i] & 255) << 24 | (a[i + 1] & 255) << 16 | (a[i + 2] & 255) << 8 | (a[i + 3] & 255);
    }
}
