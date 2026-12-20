package net.notaglitch.solarsim.api.registry;

import net.notaglitch.solarsim.api.ModId;

/** Definition of a Guidebook / Lore entry. */
public record LoreDef(
        ModId id,
        String category,
        String title,
        String body
) {
    public LoreDef {
        if (id == null) throw new IllegalArgumentException("Lore id cannot be null");
        category = (category == null || category.isBlank()) ? "General" : category;
        title = title == null ? id.path() : title;
        body = body == null ? "" : body;
    }
}
