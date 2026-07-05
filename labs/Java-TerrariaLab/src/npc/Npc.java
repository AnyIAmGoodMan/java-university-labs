package npc;

import biome.Biome;
import enums.NpcType;
import exceptions.NoSuitableBiomeException;
import exceptions.NpcHappinessException;
import model.WorldObject;
import util.Position;
import world.WorldSettings;

public abstract class Npc extends WorldObject {
    private final NpcType type;
    private Biome currentBiome;
    private final Biome homeBiome;
    private int happiness;
    private Position position;
    private final WorldSettings settings;

    protected Npc(int id, String name, NpcType type, Biome homeBiome, Biome currentBiome, int happiness, Position position, WorldSettings settings) {
        super(id, name);
        this.type = type;
        this.homeBiome = homeBiome;
        this.currentBiome = currentBiome;
        this.happiness = happiness;
        this.position = position;
        this.settings = settings;
    }

    public NpcType getType() { return type; }
    public Biome getCurrentBiome() { return currentBiome; }
    public Biome getHomeBiome() { return homeBiome; }
    public WorldSettings getSettings() { return settings; }
    public int getHappiness() { return happiness; }

    public void talk(String msg) {
        System.out.println("[ГОВОРИТ] " + getName() + ": " + msg);
    }

    public void moveTo(Biome biome) throws NoSuitableBiomeException {
        if (!canLiveIn(biome)) {
            throw new NoSuitableBiomeException(getName() + " не может переместится в " + biome.getName());
        }
        currentBiome.removeNpc(this);
        this.currentBiome = biome;
        biome.addNpc(this);
        System.out.println("[ДВИЖЕНИЕ] " + getName() + " переместился в " + biome.getName());
    }

    protected void changeHappiness(int delta) {
        happiness += delta;
        System.out.println("[СОСТОЯНИЕ] " + getName() + " счастье=" + happiness);
        if (happiness < 0) {
            throw new NpcHappinessException(getName() + " счастье опустилось ниже 0");
        }
    }

    protected boolean canLiveIn(Biome biome) {
        if (biome.getDangerLevel() < 5) {
            return true;
        }else{
            return false;
        }
    }

    public abstract void updateState();
}