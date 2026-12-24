package net.notaglitch.solarsim.api.sim;

/**
 * A ship of the merchant fleet.
 *
 * @param kind         {@code freighter}, {@code tanker}, {@code miner} or {@code escort}
 * @param homeSystem   where its dockyard is
 * @param destination  the system it is sent to, or -1
 * @param state        {@code docked}, {@code outbound}, {@code mining} or {@code returning}
 * @param daysLeft     until it gets where it is going
 */
public record CargoShip(String name, String kind, int homeSystem, int destination, String state, double daysLeft, double cargo) {}
