package net.notaglitch.solarsim.api.sim;

import java.util.List;
import java.util.Optional;

/**
 * The family that leads a people before space travel, where the game mode has one ({@code home.family}). It is remembered
 * after that, but nothing more happens in it.
 */
public interface FamilyHandle {
    /** whether they lead now: false once space has been reached */
    boolean leads();
    /** the founder is generation 1 */
    int generation();
    /** everyone who has led, the founder first and the one who leads now last */
    List<Person> heads();
    Optional<Person> partner();
    List<Person> children();
    /** the child who is to follow */
    Optional<Person> heir();
    /** those who would like to be the partner */
    List<Person> suitors();
    /** how much of the time of the one who leads now has gone, 0 to 1 */
    double timeGone();

    /** @param suitor the id of one of {@link #suitors()} */
    OrderResult choosePartner(int suitor);
    /** The family chooses among the suitors. */
    OrderResult letFamilyChoose();
    /** @param child the id of one of {@link #children()} */
    OrderResult chooseHeir(int child);
}
