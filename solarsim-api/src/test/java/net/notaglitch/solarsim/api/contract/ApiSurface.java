package net.notaglitch.solarsim.api.contract;

import java.io.File;
import java.lang.reflect.Modifier;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import java.util.jar.JarFile;

/** Developer-only API descriptor generator; never refresh the baseline from the code under test. */
public final class ApiSurface {
    private static boolean visible(int flags) {
        return Modifier.isPublic(flags) || Modifier.isProtected(flags);
    }
    private static boolean exported(Class<?> type) {
        return visible(type.getModifiers()) && (type.getEnclosingClass() == null || exported(type.getEnclosingClass()));
    }
    public static List<String> describe(Class<?> type) {
        String name = type.getName();
        var lines = new TreeSet<String>();
        String parent = type.getGenericSuperclass() == null ? "" : type.getGenericSuperclass().getTypeName();
        String interfaces = String.join(",", Arrays.stream(type.getGenericInterfaces()).map(t -> t.getTypeName()).sorted().toList());
        lines.add("TYPE|" + name + "|" + type.toGenericString() + "|" + parent + "|" + interfaces);
        for (var field : type.getDeclaredFields()) {
            if (visible(field.getModifiers()) && !field.isSynthetic()) lines.add("FIELD|" + name + "|" + field.toGenericString());
        }
        for (var ctor : type.getDeclaredConstructors()) {
            if (visible(ctor.getModifiers()) && !ctor.isSynthetic()) lines.add("CTOR|" + name + "|" + ctor.toGenericString());
        }
        for (var method : type.getDeclaredMethods()) {
            if (visible(method.getModifiers()) && !method.isBridge() && !method.isSynthetic()) {
                String kind = Modifier.isAbstract(method.getModifiers()) ? "ABSTRACT" : "METHOD";
                lines.add(kind + "|" + name + "|" + method.toGenericString());
            }
        }
        return new ArrayList<>(lines);
    }
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Usage: ApiSurface.java released.jar output.txt");
        File file = new File(args[0]);
        try (var jar = new JarFile(file); var loader = new URLClassLoader(new java.net.URL[]{file.toURI().toURL()}, ClassLoader.getPlatformClassLoader())) {
            var lines = new TreeSet<String>();
            var entries = jar.entries();
            while (entries.hasMoreElements()) {
                String n = entries.nextElement().getName();
                if (!n.startsWith("net/notaglitch/solarsim/api/") || !n.endsWith(".class")) continue;
                Class<?> type = Class.forName(n.substring(0, n.length() - 6).replace('/', '.'), false, loader);
                if (exported(type)) lines.addAll(describe(type));
            }
            Files.write(Path.of(args[1]), lines);
            System.out.println("Captured " + lines.size() + " released API signatures");
        }
    }
}
