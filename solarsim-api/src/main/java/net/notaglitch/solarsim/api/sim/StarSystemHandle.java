package net.notaglitch.solarsim.api.sim;

import java.util.List;

public interface StarSystemHandle {
    int id();
    String name();
    void setName(String name);
    float x();
    float y();
    int starType();
    boolean isHazard();
    boolean isVisited();
    void setVisited(boolean visited);
    List<BodyHandle> bodies();
    List<Integer> hyperlaneNeighbors();
}
