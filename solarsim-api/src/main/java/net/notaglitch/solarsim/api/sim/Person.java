package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

import java.util.Optional;

/**
 * Somebody with a name: the commander, or one of the family that leads a people before space travel.
 *
 * @param id     tells the members of a family apart; 0 for a commander who isn't of one
 * @param name   "" while nobody has named them
 * @param kind   the body, one of {@link net.notaglitch.solarsim.api.registry.PersonDef#KINDS}
 * @param sub    which of that kind, as in {@code PersonDef.SUBS_BY_KIND}, or ""
 * @param people the {@code PersonDef} they are of, if a mod's
 * @param from   the tribe or country they come from, or "" for one of the player's own people
 */
public record Person(int id, String name, String kind, String sub, Optional<ModId> people, String from) {}
