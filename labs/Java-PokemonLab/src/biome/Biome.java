package biome;

import enums.BiomeType;
import model.WorldObject;
import npc.Npc;
import world.WorldSettings;

import java.util.ArrayList;
import java.util.List;

public abstract class Biome extends WorldObject {
    private final BiomeType type;
    private int dangerLevel;
    private final List<Npc> npcs = new ArrayList<>();

    protected Biome(int id, String name, BiomeType type, int dangerLevel) {
        super(id, name);
        this.type = type;
        this.dangerLevel = dangerLevel;
    }

    public BiomeType getType() { return type; }
    public int getDangerLevel() { return dangerLevel; }
    protected void setDangerLevel(int dangerLevel) { this.dangerLevel = dangerLevel; }

    public List<Npc> getNpcs() { return npcs; }

    public void addNpc(Npc npc) { npcs.add(npc); }
    public void removeNpc(Npc npc) { npcs.remove(npc); }

    public abstract void tick(WorldSettings settings);
}
