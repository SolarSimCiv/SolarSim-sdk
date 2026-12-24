package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

/** @param workDone work-days done of {@code workNeeded}; how many a day brings is the research speed */
public record ResearchStatus(ModId techId, double workDone, double workNeeded) {}
