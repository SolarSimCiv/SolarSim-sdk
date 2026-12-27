package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

import java.util.Optional;

/** A people without space travel, as the empire played here deals with it. */
public interface NativeHandle {
    int id();
    String name();
    /** its species, whether or not the species' mod is on */
    ModId speciesId();
    /** whether the empire knows of them */
    boolean met();
    int systemId();
    /** the world they live on */
    String bodyName();
    /** millions */
    double population();
    void setPopulation(double millions);
    /** 0, the Stone Age, to just below 8, the end of the Modern Age */
    double age();
    void setAge(double age);
    /** the age by name, one of {@link net.notaglitch.solarsim.api.registry.NativeDef#AGES} */
    String ageName();
    /** what they think of the empire, -100 to 100 */
    double attitude();
    void setAttitude(double attitude);
    /** 0 to 1 while the empire rules them by force: at 1 they rise up */
    double unrest();
    void setUnrest(double unrest);
    Relation relation();
    /**
     * Changes what they are to the empire without asking either side or charging anything.
     *
     * @return whether it is now as asked. {@link Relation#RULED_BY_OTHERS} is only ever the game's to set, and to end
     */
    boolean setRelation(Relation relation);
    /** The {@code NativeDef} they came from. Empty if the game made them up. */
    Optional<ModId> nativeId();

    /** RULED_BY_OTHERS: in Versus, by another player */
    enum Relation { NEUTRAL, STUDIED, TRADING, ALLIED, SUBJUGATED, JOINED, RULED_BY_OTHERS }
}
