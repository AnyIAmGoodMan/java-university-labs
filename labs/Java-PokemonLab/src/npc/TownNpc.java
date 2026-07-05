package npc;

import biome.Biome;
import enums.NpcType;
import util.Position;
import world.WorldSettings;

import java.util.List;

public class TownNpc extends Npc implements Trader {
    private final List<String> shopItems;
    private final List<String> shopItemsPlus;
    private final boolean likesRain;
    int delta = 0;

    public TownNpc(int id, String name, Biome home, Biome current, int happiness, Position pos, WorldSettings settings, List<String> shopItems, List<String> shopItemsPlus,  boolean likesRain) {
        super(id, name, NpcType.TOWN, home, current, happiness, pos, settings);
        this.shopItems = shopItems;
        this.shopItemsPlus = shopItemsPlus;
        this.likesRain = likesRain;
    }

    public List<String> getShopItems() {
        return shopItems;
    }

    public List<String> getShopItemsPlus() {
        return shopItemsPlus;
    }

    public void updateState() {
        if (getCurrentBiome() == getHomeBiome()){
            delta += 1;
        }
        switch (getSettings().getTimeOfDay()) {
            case DAY:
                delta += 1;
                break;
            case NIGHT:
            {
                talk("Ночью страшно");
                delta -= 1;
            }
            break;
        }
        switch (getSettings().getWeather()) {
            case CLEAN:
                delta += 1;
                break;
            case RAIN:
                if (likesRain) {
                talk("Мне нравится дождь");
                delta += 1;
            }else{
                    talk("Мне не нравится дождь");
                    delta -= 1;
                }
                break;
        }
        changeHappiness(delta);
        delta = 0;
    }
}
