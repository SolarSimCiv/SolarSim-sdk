package com.example.ship.datagen;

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
import net.notaglitch.solarsim.api.registry.CraftDef;
import net.notaglitch.solarsim.api.registry.TechDef;
import net.notaglitch.solarsim.api.registry.VanillaIds;
import net.notaglitch.solarsim.api.sim.ModifierKey;

/** The ship as data, and how it looks. The build reads every definition back, so a mistake shows here and not in the game. */
public class Hauler implements ModDataGenerator {
    @Override public void generate(ModData out) {
        out.tech(new TechDef(out.id("cryo_holds"), "Cryo holds", "Tanks that keep ice as ice between the stars. Unlocks the Ice Hauler.", 1, 60,
                List.of(), Map.of(ModifierKey.VOLATILES_INCOME_MULT, 1.05), List.of(out.id("ice_hauler")), "icons/ice.png"));
        out.craft(new CraftDef(out.id("ice_hauler"), "Ice Hauler", "Brings 20 volatiles from wherever it arrives.",
                Map.of(VanillaIds.RES_STRUCTURALS, 80.0, VanillaIds.RES_CREDITS, 120.0), Map.of(VanillaIds.RES_CREDITS, 2.0),
                out.id("cryo_holds"), 140, 1.2, false, Map.of(), "icons/ice.png"));
        out.file("assets/icons/ice.png", ice(96));
        out.file("assets/ships/tanks.obj", tanks());
        out.json("visuals/hauler", Map.of("type", "ship", "target", out.id("ice_hauler"), "layers", List.of(
                Map.of("polygon", List.of(-10, 2, -22, 0, -10, -2), "fill", "#9066C8FF", "pulse", 0.4, "movingOnly", true),
                Map.of("polygon", List.of(-11, 1, 12, 1, 14, 0, 12, -1, -11, -1), "fill", "#FF6A7488"),
                Map.of("model", "ships/tanks.obj", "width", 18, "tilt", 15, "materials", Map.of("ice", "#D8F2FF", "frame", "#8090A8")))));
    }

    /** four round tanks along the ship */
    private static String tanks() {
        StringBuilder v = new StringBuilder(), f = new StringBuilder();
        int n = 0;
        for (double[] at : new double[][]{{-5, -3}, {-5, 3}, {4, -3}, {4, 3}}) {
            f.append("usemtl ").append(at[1] < 0 ? "ice" : "frame").append('\n');
            int across = 12, up = 6;
            for (int i = 0; i <= up; i++) for (int k = 0; k < across; k++) {
                double a = Math.PI * i / up, b = 2 * Math.PI * k / across;
                v.append(String.format(Locale.ROOT, "v %.3f %.3f %.3f", at[0] + 4 * Math.cos(a), at[1] + 2.6 * Math.sin(a) * Math.cos(b), 2.6 * Math.sin(a) * Math.sin(b))).append('\n');
            }
            for (int i = 0; i < up; i++) for (int k = 0; k < across; k++) {
                int a = n + i * across + k + 1, b = n + i * across + (k + 1) % across + 1;
                f.append("f ").append(a).append(' ').append(b).append(' ').append(b + across).append(' ').append(a + across).append('\n');
            }
            n += (up + 1) * across;
        }
        return v + f.toString();
    }

    /** a snowflake: one arm, seen six times */
    private static byte[] ice(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            double u = (x + 0.5) * 2 / size - 1, w = (y + 0.5) * 2 / size - 1, r = Math.hypot(u, w), sixth = Math.PI / 3;
            double a = Math.abs(Math.atan2(w, u) - sixth * Math.round(Math.atan2(w, u) / sixth)), along = r * Math.cos(a), off = r * Math.sin(a);
            double d = along > 0.92 ? 1 : off;
            for (double from : new double[]{0.35, 0.6}) d = Math.min(d, Math.abs(off - (along - from) * 0.9) + (off > 0.28 || along < from ? 1 : 0));
            double k = Math.max(0, Math.min(1, (0.07 - d) * size / 3));
            image.setRGB(x, y, (int) Math.round(k * 255) << 24 | 0xD8F2FF);
        }
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", bytes);
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
