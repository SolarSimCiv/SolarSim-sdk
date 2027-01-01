package net.notaglitch.solarsim.api.registry;

/** Container for all extensible SolarSim game content registries. */
public interface ContentRegistries {
    Registry<ResourceTypeDef> resources();
    Registry<TechDef> techs();
    Registry<CraftDef> craft();
    Registry<SpeciesDef> species();
    Registry<RandomEventDef> events();
    Registry<LoreDef> lore();
    Registry<RuleDef> rules();
    /** Ways to start and play a galaxy, chosen when it's created. Also loaded from {@code data/gamemodes/*.json}. */
    default Registry<GameModeDef> gameModes() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Ways to make a galaxy, chosen when it's created. Also loaded from {@code data/worldgen/*.json}. */
    default Registry<WorldGenDef> worldGen() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** How computer civilizations behave. Also loaded from {@code data/roles/*.json}. */
    default Registry<RoleDef> roles() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Computer civilizations with a start of their own. Also loaded from {@code data/civilizations/*.json}. */
    default Registry<CivilizationDef> civilizations() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Stories in steps. Also loaded from {@code data/quests/*.json}. */
    default Registry<QuestDef> quests() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Peoples without space travel. Also loaded from {@code data/natives/*.json}. */
    default Registry<NativeDef> natives() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Ages before space travel. Also loaded from {@code data/ages/*.json}. */
    default Registry<AgeDef> ages() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Governments, beliefs and other ways to live. Also loaded from {@code data/choices/*.json}. */
    default Registry<ChoiceDef> choices() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** Custom people looks, proportions, outfits and parts. Also loaded from {@code data/people/*.json}. */
    default Registry<PersonDef> people() { throw new UnsupportedOperationException("Needs a newer game"); }
}
