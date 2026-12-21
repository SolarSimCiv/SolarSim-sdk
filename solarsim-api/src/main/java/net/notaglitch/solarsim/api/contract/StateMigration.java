package net.notaglitch.solarsim.api.contract;

import net.notaglitch.solarsim.api.json.ModJson;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Pure migration of one mod-owned JSON object. The caller commits the returned envelope only
 * after the whole migration succeeds. Keep a backup and never overwrite a newer schema.
 */
public final class StateMigration {
    private StateMigration() {}

    /** Schema numbers are independent of the API, mod and game versions. */
    public record Envelope(int schema, String payload) {
        public Envelope {
            if (schema < 0) throw new IllegalArgumentException("Negative schema");
            Objects.requireNonNull(payload);
            ModJson.parseObject(payload);
        }
        public String encode() {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("schema", schema);
            result.put("payload", ModJson.parseObject(payload));
            return ModJson.stringify(result);
        }
        public static Envelope decode(String serialized) {
            Map<String, Object> root = ModJson.parseObject(serialized);
            Object schema = root.get("schema");
            if (!(schema instanceof Number n) || !Double.isFinite(n.doubleValue()) ||
                    n.doubleValue() != n.intValue() || n.intValue() < 0 ||
                    !(root.get("payload") instanceof Map<?, ?>))
                throw new IllegalArgumentException("Invalid state envelope");
            return new Envelope(n.intValue(), ModJson.stringify(root.get("payload")));
        }
        /** Explicit adapter for legacy unversioned data. Do not guess whether a blob is legacy. */
        public static Envelope legacy(String payload) { return new Envelope(0, payload); }
    }

    @FunctionalInterface public interface Step {
        /** Receives a detached object; may mutate it or return a new JSON object. No host side effects. */
        Map<String, Object> migrate(Map<String, Object> previous);
    }

    /** The map key is the source schema, every step advances exactly one revision. */
    public static Envelope migrate(Envelope original, int target, Map<Integer, Step> steps) {
        Objects.requireNonNull(original);
        Objects.requireNonNull(steps);
        if (target < original.schema()) throw new IllegalArgumentException("Newer state cannot be downgraded");
        for (int i = original.schema(); i < target; i++)
            if (steps.get(i) == null) throw new IllegalArgumentException("Missing migration " + i + " -> " + (i + 1));
        Envelope next = original;
        for (int i = original.schema(); i < target; i++) {
            Map<String, Object> detached = ModJson.parseObject(next.payload());
            Map<String, Object> migrated = Objects.requireNonNull(steps.get(i).migrate(detached), "Migration returned null");
            next = new Envelope(i + 1, ModJson.stringify(migrated));
        }
        return next;
    }
}
