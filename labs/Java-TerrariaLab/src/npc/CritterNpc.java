package npc;

import biome.Biome;
import enums.NpcType;
import util.Position;
import world.WorldSettings;

public class CritterNpc extends Npc {
    public CritterNpc(int id, String name, Biome home, Biome current, int happiness, Position pos, WorldSettings settings) {
        super(id, name, NpcType.CRITTER, home, current, happiness, pos, settings);
    }

    public void updateState() {
        System.out.println("[СОСТОЯНИЕ] " + getName() + " прожил еще один счасливый день");
    }
}
