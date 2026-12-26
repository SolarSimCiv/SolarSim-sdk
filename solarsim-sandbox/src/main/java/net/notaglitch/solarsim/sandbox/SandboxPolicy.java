package net.notaglitch.solarsim.sandbox;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Default-deny anti-RCE allowlist policy enforced identically on:
 * <ul>
 *   <li>JVM {@code .class} verification (Desktop &amp; Dedicated Server)</li>
 *   <li>Android {@code .dex} verification (Android API 21–36)</li>
 *   <li>Runtime allowlisting ClassLoader delegation</li>
 *   <li>IntelliJ IDEA / Android Studio live Java editor inspection</li>
 * </ul>
 */
public final class SandboxPolicy {
    private static final String API_PREFIX = "net/notaglitch/solarsim/api/";

    private static final Set<String> ALLOWED_JAVA_LANG = Set.of(
            "java/lang/Object",
            "java/lang/String",
            "java/lang/StringBuilder",
            "java/lang/StringBuffer",
            "java/lang/CharSequence",
            "java/lang/Math",
            "java/lang/StrictMath",
            "java/lang/Number",
            "java/lang/Byte",
            "java/lang/Short",
            "java/lang/Integer",
            "java/lang/Long",
            "java/lang/Float",
            "java/lang/Double",
            "java/lang/Boolean",
            "java/lang/Character",
            "java/lang/Void",
            "java/lang/Enum",
            "java/lang/Record",
            "java/lang/Comparable",
            "java/lang/Iterable",
            "java/lang/Cloneable",
            "java/lang/AutoCloseable",
            "java/lang/Runnable",
            "java/lang/Throwable",
            "java/lang/Exception",
            "java/lang/RuntimeException",
            "java/lang/Error",
            "java/lang/AssertionError",
            "java/lang/IllegalArgumentException",
            "java/lang/IllegalStateException",
            "java/lang/NullPointerException",
            "java/lang/IndexOutOfBoundsException",
            "java/lang/ArrayIndexOutOfBoundsException",
            "java/lang/StringIndexOutOfBoundsException",
            "java/lang/UnsupportedOperationException",
            "java/lang/ArithmeticException",
            "java/lang/NumberFormatException",
            "java/lang/ClassCastException",
            "java/lang/NoSuchElementException",
            "java/lang/ConcurrentModificationException",
            "java/lang/IllegalMonitorStateException",
            "java/lang/InterruptedException",
            "java/lang/Override",
            "java/lang/Deprecated",
            "java/lang/SuppressWarnings",
            "java/lang/FunctionalInterface",
            "java/lang/SafeVarargs",
            "java/lang/ObjectMethods", // not standard, keep below runtime
            "java/lang/runtime/ObjectMethods",
            "java/lang/runtime/SwitchBootstraps",
            "java/lang/annotation/Annotation",
            "java/lang/annotation/ElementType",
            "java/lang/annotation/Retention",
            "java/lang/annotation/RetentionPolicy",
            "java/lang/annotation/Target",
            "java/lang/annotation/Documented",
            "java/lang/annotation/Inherited",
            "java/lang/annotation/Repeatable",
            // Method-restricted classes (checked carefully in isMethodAllowed):
            "java/lang/System",
            "java/lang/Class"
    );

    private static final Set<String> ALLOWED_SYSTEM_METHODS = Set.of(
            "currentTimeMillis",
            "nanoTime",
            "arraycopy",
            "identityHashCode",
            "lineSeparator"
    );

    private static final Set<String> ALLOWED_CLASS_METHODS = Set.of(
            "getName",
            "getSimpleName",
            "getCanonicalName",
            "getTypeName",
            "isInstance",
            "isAssignableFrom",
            "cast",
            "isEnum",
            "isInterface",
            "isArray",
            "isPrimitive",
            "getEnumConstants",
            "getSuperclass",
            "desiredAssertionStatus"
    );

    private static final Set<String> ALLOWED_JAVA_IO = Set.of(
            "java/io/ByteArrayInputStream",
            "java/io/ByteArrayOutputStream",
            "java/io/DataInput",
            "java/io/DataInputStream",
            "java/io/DataOutput",
            "java/io/DataOutputStream",
            "java/io/InputStream",
            "java/io/OutputStream",
            "java/io/FilterInputStream",
            "java/io/FilterOutputStream",
            "java/io/BufferedInputStream",
            "java/io/BufferedOutputStream",
            "java/io/Reader",
            "java/io/Writer",
            "java/io/StringReader",
            "java/io/StringWriter",
            "java/io/BufferedReader",
            "java/io/BufferedWriter",
            "java/io/InputStreamReader",
            "java/io/OutputStreamWriter",
            "java/io/IOException",
            "java/io/EOFException",
            "java/io/UTFDataFormatException",
            "java/io/UncheckedIOException",
            "java/io/Closeable",
            "java/io/Flushable",
            "java/io/Serializable"
    );

    private static final Set<String> ALLOWED_JAVA_UTIL_BLOCKED = Set.of(
            "java/util/ServiceLoader",
            "java/util/ResourceBundle", // loads classes and files by name
            "java/util/Timer",
            "java/util/TimerTask",
            "java/util/Properties",
            "java/util/jar/",
            "java/util/logging/",
            "java/util/prefs/",
            "java/util/spi/",
            "java/util/concurrent/Executors",
            "java/util/concurrent/ThreadPoolExecutor",
            "java/util/concurrent/ScheduledThreadPoolExecutor",
            "java/util/concurrent/ForkJoinPool",
            "java/util/concurrent/ForkJoinTask",
            "java/util/concurrent/ForkJoinWorkerThread",
            "java/util/concurrent/RecursiveTask",
            "java/util/concurrent/RecursiveAction",
            "java/util/concurrent/CountedCompleter",
            "java/util/concurrent/SubmissionPublisher",
            "java/util/concurrent/ThreadFactory",
            "java/util/zip/ZipFile",
            "java/util/zip/ZipInputStream",
            "java/util/zip/ZipOutputStream",
            "java/util/zip/ZipEntry"
    );

    /** Methods of allowed classes that open files, start threads or change the whole game. */
    private static final Map<String, Set<String>> BLOCKED_METHODS = Map.of(
            "java/util/Formatter", Set.of("<init>"), // can write a file by its name; String.format makes its own
            "java/util/Locale", Set.of("setDefault"),
            "java/util/TimeZone", Set.of("setDefault"),
            "java/util/concurrent/CompletableFuture", Set.of("delayedExecutor", "defaultExecutor", "orTimeout", "completeOnTimeout"),
            "java/time/zone/ZoneRulesProvider", Set.of("<init>", "registerProvider", "refresh")
    );

    /**
     * Where the classes of Java, Android and the game are. A mod's class can't be in one of these, and naming one as its
     * own package gives a mod nothing.
     */
    private static final Set<String> RESERVED_PREFIXES = Set.of(
            "java/", "javax/", "jdk/", "sun/", "com/sun/", "android/", "androidx/", "dalvik/", "libcore/", "com/android/internal/",
            "org/json/", "net/notaglitch/solarsim/"
    );

    private static final Set<String> ALLOWED_BOOTSTRAP_OWNERS = Set.of(
            "java/lang/invoke/LambdaMetafactory",
            "java/lang/invoke/StringConcatFactory",
            "java/lang/runtime/ObjectMethods",
            "java/lang/runtime/SwitchBootstraps"
    );

    private static final Set<String> ALLOWED_INVOKE_TYPE_ONLY = Set.of(
            "java/lang/invoke/MethodHandles$Lookup",
            "java/lang/invoke/MethodType",
            "java/lang/invoke/CallSite",
            "java/lang/invoke/SerializedLambda"
    );

    /** Passive metadata annotations emitted by D8/DX into classes.dex (no methods/fields permitted). */
    private static final Set<String> ALLOWED_DALVIK_METADATA_ANNOTATIONS = Set.of(
            "dalvik/annotation/EnclosingClass",
            "dalvik/annotation/EnclosingMethod",
            "dalvik/annotation/InnerClass",
            "dalvik/annotation/MemberClasses",
            "dalvik/annotation/MethodParameters",
            "dalvik/annotation/Signature",
            "dalvik/annotation/Throws",
            "dalvik/annotation/AnnotationDefault"
    );

    private static final Map<String, String> REPLACEMENTS = Map.ofEntries(
            Map.entry("java/io/File", "Use ctx.storage() (ModStorage) instead of direct filesystem access."),
            Map.entry("java/nio/file/", "Use ctx.storage() (ModStorage) instead of java.nio.file."),
            Map.entry("java/io/ObjectInputStream", "Java deserialization is blocked; use ModJson instead."),
            Map.entry("java/io/ObjectOutputStream", "Java serialization is blocked; use ModJson instead."),
            Map.entry("java/lang/Runtime", "OS process execution is strictly forbidden in SolarSim mods."),
            Map.entry("java/lang/ProcessBuilder", "OS process execution is strictly forbidden in SolarSim mods."),
            Map.entry("java/lang/Thread", "Use ctx.scheduler() (ModScheduler) instead of spawning raw threads."),
            Map.entry("java/util/Timer", "Use ctx.scheduler() (ModScheduler) instead of java.util.Timer."),
            Map.entry("java/util/concurrent/Executors", "Use ctx.scheduler() (ModScheduler) instead of Executors."),
            Map.entry("java/lang/reflect/", "Reflection is forbidden in SolarSim mods; use net.notaglitch.solarsim.api.*."),
            Map.entry("java/lang/invoke/", "MethodHandles/invoke APIs are forbidden (only javac lambdas/concat bootstraps are allowed)."),
            Map.entry("java/net/", "Direct networking is forbidden; use ctx.network() (ModNetwork) or server-admin-approved server.http()."),
            Map.entry("javax/net/", "Direct networking is forbidden; use ctx.network() (ModNetwork) or server-admin-approved server.http()."),
            Map.entry("android/", "Android platform APIs are forbidden; use ModCanvas, ModUi, ModAudio, and ModAssets."),
            Map.entry("androidx/", "AndroidX APIs are forbidden; use ModCanvas, ModUi, ModAudio, and ModAssets."),
            Map.entry("java/awt/", "AWT/Swing APIs are forbidden; use ModCanvas and ModUi."),
            Map.entry("javax/swing/", "AWT/Swing APIs are forbidden; use ModCanvas and ModUi."),
            Map.entry("javax/script/", "Scripting engines are forbidden (RCE risk)."),
            Map.entry("javax/naming/", "JNDI is forbidden (RCE risk)."),
            Map.entry("java/rmi/", "RMI is forbidden (RCE risk)."),
            Map.entry("java/sql/", "Direct SQL access is forbidden inside sandboxed mods."),
            Map.entry("sun/", "Internal JVM APIs are forbidden."),
            Map.entry("com/sun/", "Internal JVM APIs are forbidden."),
            Map.entry("jdk/", "Internal JDK APIs (including Unsafe/foreign) are forbidden.")
    );

    private SandboxPolicy() {}

    /** Normalizes dot or internal slash class names (and array descriptors) to internal class name. */
    public static String normalizeInternalName(String name) {
        if (name == null) return "";
        String s = name.trim().replace('.', '/');
        while (s.startsWith("[")) s = s.substring(1);
        if (s.startsWith("L") && s.endsWith(";") && s.length() > 2) {
            s = s.substring(1, s.length() - 1);
        }
        return s;
    }

    /** Whether a class or package name belongs to Java, Android or the game, whatever a mod says. */
    public static boolean isReserved(String name) {
        String n = normalizeInternalName(name).toLowerCase(java.util.Locale.ROOT);
        for (String p : RESERVED_PREFIXES) if (n.startsWith(p) || p.equals(n + "/")) return true;
        return false;
    }

    public static boolean isModOwnClass(String internalName, Collection<String> modClassNames, Collection<String> allowedPackages) {
        String n = normalizeInternalName(internalName);
        if (isReserved(n)) return false;
        if (modClassNames != null && modClassNames.contains(n)) return true;
        if (allowedPackages != null) {
            for (String pkg : allowedPackages) {
                String p = normalizeInternalName(pkg);
                if (!p.isEmpty() && !p.endsWith("/")) p = p + "/";
                if (!p.isEmpty() && n.startsWith(p)) return true;
            }
        }
        return false;
    }

    /** Returns true if the given class reference is permitted for sandboxed mod bytecode. */
    public static boolean isClassAllowed(String rawName, Collection<String> modClassNames, Collection<String> allowedPackages) {
        if (rawName == null || rawName.isEmpty()) return true;
        // Primitive descriptor
        if (rawName.length() == 1 && "ZBCSIJFDV".indexOf(rawName.charAt(0)) >= 0) return true;
        String n = normalizeInternalName(rawName);
        if (n.isEmpty() || n.length() == 1 && "ZBCSIJFDV".indexOf(n.charAt(0)) >= 0) return true;

        // Mod's own classes
        if (isModOwnClass(n, modClassNames, allowedPackages)) return true;

        // Public SolarSim API
        if (n.startsWith(API_PREFIX)) return true;

        // Compiler lambda / switch / record invoke helper types only (all method calls remain blocked)
        if (ALLOWED_INVOKE_TYPE_ONLY.contains(n) || ALLOWED_DALVIK_METADATA_ANNOTATIONS.contains(n)) {
            return true;
        }

        // Explicit safe java.lang subset
        if (n.startsWith("java/lang/")) {
            return ALLOWED_JAVA_LANG.contains(n);
        }

        // Safe in-memory java.io
        if (n.startsWith("java/io/")) {
            return ALLOWED_JAVA_IO.contains(n);
        }

        // Safe java.util (minus blocked classes/packages)
        if (n.startsWith("java/util/")) {
            for (String blocked : ALLOWED_JAVA_UTIL_BLOCKED) {
                if (blocked.endsWith("/") ? n.startsWith(blocked) : n.equals(blocked)) {
                    return false;
                }
            }
            return true;
        }

        // Safe pure math/time/text/charset/heap buffer
        if (n.startsWith("java/math/") || n.startsWith("java/time/") || n.startsWith("java/text/")
                || n.startsWith("java/nio/charset/")) {
            return true;
        }
        if (n.equals("java/nio/ByteBuffer") || n.equals("java/nio/Buffer") || n.equals("java/nio/ByteOrder")
                || n.equals("java/nio/CharBuffer") || n.equals("java/nio/IntBuffer")
                || n.equals("java/nio/FloatBuffer") || n.equals("java/nio/DoubleBuffer")
                || n.equals("java/nio/LongBuffer") || n.equals("java/nio/ShortBuffer")) {
            return true;
        }

        // org.json safe subset
        if (n.startsWith("org/json/")) {
            return true;
        }

        return false;
    }

    /** Returns true if a specific method invocation on an allowed owner is safe. */
    public static boolean isMethodAllowed(String ownerRaw, String methodName, Collection<String> modClassNames, Collection<String> allowedPackages) {
        String owner = normalizeInternalName(ownerRaw);
        if (isModOwnClass(owner, modClassNames, allowedPackages)) return true;
        if (!isClassAllowed(owner, modClassNames, allowedPackages)) return false;

        if (owner.equals("java/lang/System")) {
            return ALLOWED_SYSTEM_METHODS.contains(methodName);
        }
        if (owner.equals("java/lang/Class")) {
            return ALLOWED_CLASS_METHODS.contains(methodName);
        }
        Set<String> blocked = BLOCKED_METHODS.get(owner);
        if (blocked != null && blocked.contains(methodName)) return false;
        if (methodName.endsWith("Async") && (owner.equals("java/util/concurrent/CompletableFuture") || owner.equals("java/util/concurrent/CompletionStage"))) {
            return false; // runs on threads of its own
        }
        if (owner.equals("java/nio/ByteBuffer") && "allocateDirect".equals(methodName)) {
            return false;
        }
        if (ALLOWED_INVOKE_TYPE_ONLY.contains(owner) || ALLOWED_DALVIK_METADATA_ANNOTATIONS.contains(owner)) {
            // Direct invocation of MethodHandles/Lookup or Dalvik metadata annotation types is forbidden
            return false;
        }
        return true;
    }

    /** Returns true if a field access on an allowed owner is safe. */
    public static boolean isFieldAllowed(String ownerRaw, String fieldName, Collection<String> modClassNames, Collection<String> allowedPackages) {
        String owner = normalizeInternalName(ownerRaw);
        if (isModOwnClass(owner, modClassNames, allowedPackages)) return true;
        if (!isClassAllowed(owner, modClassNames, allowedPackages)) return false;
        if (ALLOWED_INVOKE_TYPE_ONLY.contains(owner) || ALLOWED_DALVIK_METADATA_ANNOTATIONS.contains(owner)) {
            return false;
        }
        if (owner.equals("java/lang/System")) {
            return false; // blocks System.in/out/err redirection; use ctx.logger()
        }
        return true;
    }

    /** Returns true if a JVM BootstrapMethods target is permitted (javac lambdas, string concat, records, switch). */
    public static boolean isBootstrapAllowed(String ownerRaw, String methodName) {
        String owner = normalizeInternalName(ownerRaw);
        if (!ALLOWED_BOOTSTRAP_OWNERS.contains(owner)) return false;
        return switch (owner) {
            case "java/lang/invoke/LambdaMetafactory" -> "metafactory".equals(methodName) || "altMetafactory".equals(methodName);
            case "java/lang/invoke/StringConcatFactory" -> "makeConcat".equals(methodName) || "makeConcatWithConstants".equals(methodName);
            case "java/lang/runtime/ObjectMethods" -> "bootstrap".equals(methodName);
            case "java/lang/runtime/SwitchBootstraps" -> "typeSwitch".equals(methodName) || "enumSwitch".equals(methodName);
            default -> false;
        };
    }

    /**
     * Checks a class name for runtime ClassLoader delegation (no mod class set needed because
     * the ClassLoader only delegates non-mod classes to the parent).
     */
    public static boolean isRuntimeDelegationAllowed(String dotClassName) {
        String n = normalizeInternalName(dotClassName);
        if (isClassAllowed(n, Collections.emptySet(), Collections.emptySet())) return true;
        // JVM invokedynamic resolution loads verified bootstrap owners and MethodHandle via the defining ClassLoader;
        // Layer 1 (JvmClassVerifier / DexBytecodeVerifier) still blocks any direct bytecode calls to these types.
        return ALLOWED_BOOTSTRAP_OWNERS.contains(n) || "java/lang/invoke/MethodHandle".equals(n);
    }

    /** Returns an actionable IDE / build error hint for a blocked class or prefix. */
    public static String replacementHint(String rawName) {
        String n = normalizeInternalName(rawName);
        if (n.equals("java/lang/System")) {
            return "Only System.currentTimeMillis/nanoTime/arraycopy/identityHashCode/lineSeparator are allowed. Use ctx.logger() instead of System.out.";
        }
        if (n.equals("java/lang/Class")) {
            return "Class.forName and reflective Class methods are forbidden; use typed net.notaglitch.solarsim.api.* APIs.";
        }
        if (n.equals("java/util/Formatter")) {
            return "It can write files. Use String.format instead.";
        }
        if (n.equals("java/util/concurrent/CompletableFuture") || n.equals("java/util/concurrent/CompletionStage")) {
            return "It starts threads. Use ctx.scheduler().runAsync, and thenApply or thenAccept without Async.";
        }
        if (n.equals("java/util/Locale") || n.equals("java/util/TimeZone")) {
            return "Changing the default changes the whole game. Pass a Locale or TimeZone where you need one.";
        }
        if (n.equals("java/nio/ByteBuffer")) {
            return "Direct off-heap ByteBuffer.allocateDirect is blocked; use ByteBuffer.allocate.";
        }
        for (Map.Entry<String, String> e : REPLACEMENTS.entrySet()) {
            String key = e.getKey();
            if (key.endsWith("/") ? n.startsWith(key) : n.equals(key) || n.startsWith(key)) {
                return e.getValue();
            }
        }
        return "Remove this dependency or use an approved net.notaglitch.solarsim.api.* equivalent.";
    }

    /** Extracts internal class names referenced inside a JVM field or method descriptor. */
    public static Set<String> extractDescriptorTypes(String descriptor) {
        if (descriptor == null || descriptor.isEmpty()) return Collections.emptySet();
        Set<String> out = new HashSet<>();
        int i = 0;
        int len = descriptor.length();
        while (i < len) {
            char c = descriptor.charAt(i);
            if (c == 'L') {
                int semi = descriptor.indexOf(';', i + 1);
                if (semi < 0) break;
                out.add(descriptor.substring(i + 1, semi));
                i = semi + 1;
            } else {
                i++;
            }
        }
        return out;
    }
}
