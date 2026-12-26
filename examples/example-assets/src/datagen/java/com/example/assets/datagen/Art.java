package com.example.assets.datagen;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import net.notaglitch.solarsim.api.data.ModData;
import net.notaglitch.solarsim.api.data.ModDataGenerator;

/**
 * Makes every picture and model of this mod with formulas when the mod is built, and says what they are for. This class
 * isn't packed into the mod, so it may use all of Java. Pictures you drew go into src/main/resources/assets instead.
 */
public class Art implements ModDataGenerator {
    /** the color of a pixel, as 0xAARRGGBB, x and y from -1 to 1 */
    interface Paint { int at(double x, double y); }

    @Override public void generate(ModData out) {
        out.file("assets/icons/coin.png", png(96, 96, Art::coin));
        out.file("assets/ships/exhaust.png", png(4 * 32, 32, (x, y) -> {
            int frame = (int) Math.min(3, (x + 1) * 2);
            return exhaust(((x + 1) * 2 - frame) * 2 - 1, y, frame);
        }));
        out.file("assets/ships/dart.obj", dart(12));
        out.json("visuals/looks", Map.of("visuals", List.of(
                Map.of("type", "icon", "target", "solarsim:credits", "image", "icons/coin.png"),
                Map.of("type", "sound", "target", "solarsim:sfx/launch", "file", "sfx/launch.ogg", "volume", 0.8),
                Map.of("type", "ship", "target", "solarsim:survey", "layers", List.of(
                        Map.of("sprite", "ships/exhaust.png", "columns", 4, "rows", 1, "fps", 12, "x", -13, "width", 9, "movingOnly", true),
                        Map.of("model", "ships/dart.obj", "width", 22, "tilt", 20, "materials", Map.of("hull", "#C8D4E8", "fins", "#39A0FF")))))));
    }

    private static int coin(double x, double y) {
        double r = Math.hypot(x, y), light = 0.75 - 0.25 * (x + y);
        double edge = Math.min(1, (0.92 - r) * 48);
        if (edge <= 0) return 0;
        boolean raised = r > 0.76 || Math.abs(Math.hypot(x, y * 0.8) - 0.38) < 0.1 && x < 0.2 || Math.abs(x) < 0.05 && Math.abs(y) < 0.62;
        double k = light * (raised ? 1.15 : 0.85);
        return color(edge, 255 * k, 200 * k, 70 * k);
    }

    private static int exhaust(double x, double y, int frame) {
        double wave = 0.12 * Math.sin(frame * Math.PI / 2 + x * 6), width = 0.75 * (x + 1) / 2 + 0.02;
        double k = Math.max(0, 1 - Math.abs(y + wave * (1 - x)) / width) * (x + 1) / 2;
        return color(k, 120 + 135 * k, 190 + 65 * k, 255);
    }

    /** a pointed body turned around the X axis, with three fins. The nose is along +X */
    private static String dart(int sides) {
        StringBuilder v = new StringBuilder(), f = new StringBuilder("usemtl hull\n");
        double[][] rings = {{-8, 1.2}, {-6, 2.2}, {2, 2.0}, {8, 0.9}, {11, 0.05}}; // where, and how wide
        for (double[] ring : rings) for (int i = 0; i < sides; i++) {
            double a = 2 * Math.PI * i / sides;
            v.append(vertex(ring[0], ring[1] * Math.cos(a), ring[1] * Math.sin(a)));
        }
        for (int r = 0; r + 1 < rings.length; r++) for (int i = 0; i < sides; i++) {
            int a = r * sides + i + 1, b = r * sides + (i + 1) % sides + 1;
            f.append("f ").append(a).append(' ').append(a + sides).append(' ').append(b + sides).append(' ').append(b).append('\n');
        }
        f.append("usemtl fins\n");
        int n = rings.length * sides;
        for (int i = 0; i < 3; i++) {
            double a = 2 * Math.PI * i / 3 + Math.PI / 2, c = Math.cos(a), s = Math.sin(a);
            v.append(vertex(-1, 2 * c, 2 * s)).append(vertex(-7, 2 * c, 2 * s)).append(vertex(-9, 6 * c, 6 * s));
            f.append("f ").append(n + 1).append(' ').append(n + 2).append(' ').append(n + 3).append('\n');
            n += 3;
        }
        return v + f.toString();
    }

    private static String vertex(double x, double y, double z) { return String.format(Locale.ROOT, "v %.3f %.3f %.3f%n", x, y, z).replace("\r", ""); }

    private static int color(double a, double r, double g, double b) { return part(a * 255) << 24 | part(r) << 16 | part(g) << 8 | part(b); }
    private static int part(double v) { return (int) Math.round(Math.max(0, Math.min(255, v))); }

    private static byte[] png(int w, int h, Paint paint) {
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) image.setRGB(x, y, paint.at((x + 0.5) * 2 / w - 1, (y + 0.5) * 2 / h - 1));
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", bytes);
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
