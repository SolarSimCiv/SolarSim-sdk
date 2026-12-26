package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

/**
 * Definition of a top-level empire economy resource (vanilla or mod-registered).
 *
 * @param requiredTech until it is researched, the resource is hidden while there is none of it, can't be bought, and
 *                     {@code defaultDailyPerColony} brings none; null for from the start
 */
public record ResourceTypeDef(
        ModId id,
        String displayName,
        String shortCode,
        int argbColor,
        String iconPath,
        double startingAmount,
        double tradeBaseValue,
        boolean hudVisible,
        double defaultDailyPerColony,
        ModId requiredTech
) {
    /** A resource that is there from the start. */
    public ResourceTypeDef(ModId id, String displayName, String shortCode, int argbColor, String iconPath, double startingAmount,
                           double tradeBaseValue, boolean hudVisible, double defaultDailyPerColony) {
        this(id, displayName, shortCode, argbColor, iconPath, startingAmount, tradeBaseValue, hudVisible, defaultDailyPerColony, null);
    }

    public ResourceTypeDef {
        if (id == null) throw new IllegalArgumentException("Resource id cannot be null");
        if (displayName == null || displayName.isBlank()) throw new IllegalArgumentException("displayName is required");
        if (shortCode == null || shortCode.isBlank()) shortCode = displayName.substring(0, Math.min(4, displayName.length())).toUpperCase();
    }
}
