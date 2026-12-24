package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.registry.WorldGenDef;

import java.util.List;

/** A galaxy being made. Only for use while {@link WorldGenerator#generate} runs. */
public interface GalaxyDraft {
    String name();
    long seed();
    /** every star system, by id. Ids, places and hyperlanes are settled */
    List<Star> systems();

    interface Star {
        int id();
        String name();
        float x();
        float y();
        /** jumps by hyperlane to the systems next to it */
        List<Integer> neighbors();
        /** one of {@link WorldGenDef#STARS}, or {@code supermassive_black_hole} */
        String star();
        List<WorldGenDef.World> worlds();
        /** false for the centre, hazard stars, deep-space sites and the galaxy's notable systems, which stay as they are */
        boolean editable();

        /** @throws IllegalArgumentException if another star has the name, or it isn't 1 to 30 characters */
        void setName(String name);
        /** one of {@link WorldGenDef#STARS} */
        void setStar(String star);
        /** replaces all its worlds, from the inside out. At most {@link WorldGenDef#MAX_WORLDS} */
        void setWorlds(List<WorldGenDef.World> worlds);
    }
}
