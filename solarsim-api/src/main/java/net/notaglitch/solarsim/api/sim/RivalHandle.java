package net.notaglitch.solarsim.api.sim;

import net.notaglitch.solarsim.api.ModId;

import java.util.List;

/** Another civilization, as the empire played here deals with it. */
public interface RivalHandle {
    int id();
    String name();
    ModId speciesId();
    /** whether the empire knows of them */
    boolean met();
    /** all their worlds are lost */
    boolean gone();
    int homeSystem();
    double population();
    /** their worlds: only to read */
    List<ColonyHandle> colonies();
    /** how far along they are, in ages */
    double techAge();
    void setTechAge(double age);

    /** what they think of the empire, -100 to 100 */
    double attitude();
    void setAttitude(double attitude);

    /** {@code war}, {@code truce}, {@code cohabitation}, {@code trade}, {@code peace} or {@code gone} */
    String relation();
    boolean atWar();
    /** warships, in fleet units */
    double warships();
    void setWarships(double fleet);
    /** how tired of the war they are, 0 to 1 */
    double weariness();
    /** how close the attacker is to taking the world fought over, 0 to 1 */
    double siege();
    /** where they stand on the empire's war with someone else: -2 embargo, -1 condemn, 0 neutral, 1 support, 2 aid */
    int stance();

    boolean hasTreaty(Treaty treaty);
    /**
     * Signs or ends a treaty without asking either side or charging anything.
     *
     * @return whether it is now as asked. Nothing is signed with a civilization at war with the empire
     */
    boolean setTreaty(Treaty treaty, boolean signed);
    /** Starts a war, whatever either side thinks of it. Returns whether they are now at war. */
    boolean startWar(boolean empireAttacks);
    /** Ends a war with a truce. */
    void makePeace();

    /** The {@code RoleDef} it behaves by. Empty for the usual behavior. */
    default java.util.Optional<ModId> role() { throw new UnsupportedOperationException("Needs a newer game"); }
    /** @param role any mod's, or null for the usual behavior */
    default void setRole(ModId role) { throw new UnsupportedOperationException("Needs a newer game"); }
    /** The {@code CivilizationDef} it came from. Empty if the game made it up. */
    default java.util.Optional<ModId> civilizationId() { throw new UnsupportedOperationException("Needs a newer game"); }

    enum Treaty { TRADE, COHABITATION, PASSAGE }
}
