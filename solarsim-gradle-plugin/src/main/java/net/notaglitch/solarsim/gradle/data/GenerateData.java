package net.notaglitch.solarsim.gradle.data;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.notaglitch.solarsim.api.data.ModData;
import net.notaglitch.solarsim.api.data.ModDataGenerator;

/** Runs a mod's data generators in a process of their own: their names, the mod's id and the folder to write to. */
public final class GenerateData {
    private GenerateData() {}

    public static void main(String[] args) throws Exception {
        ModData out = new ModData(args[1]);
        for (String name : args[0].split(",")) {
            Object o;
            try {
                o = Class.forName(name).getDeclaredConstructor().newInstance();
            } catch (ClassNotFoundException e) {
                throw new IllegalArgumentException("There is no data generator " + name + " in src/datagen/java");
            }
            if (!(o instanceof ModDataGenerator g)) throw new IllegalArgumentException(name + " must implement ModDataGenerator");
            g.generate(out);
        }
        Path root = Path.of(args[2]);
        for (Map.Entry<String, byte[]> e : out.files().entrySet()) {
            Path p = root.resolve(e.getKey());
            Files.createDirectories(p.getParent());
            Files.write(p, e.getValue());
        }
        System.out.println("[SolarSim] Generated " + out.files().size() + " file(s)");
    }
}
