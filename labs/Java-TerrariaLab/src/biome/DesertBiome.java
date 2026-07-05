package biome;

import enums.BiomeType;
import enums.TimeOfDay;
import enums.Weather;
import world.WorldSettings;

public class DesertBiome extends Biome {
    public DesertBiome(int id, String name) {
        super(id, name, BiomeType.DESERT, 1);
    }

    public void tick(WorldSettings settings) {
        if (settings.getWeather() == Weather.RAIN) {
            if (settings.getTimeOfDay() == TimeOfDay.NIGHT) {
                setDangerLevel(3);
            } else {
                setDangerLevel(2);
            }
        }else{
            if (settings.getTimeOfDay() == TimeOfDay.NIGHT) {
                setDangerLevel(2);
            } else {
                setDangerLevel(1);
            }
        }
        System.out.println("[БИОМ] " + getName() + " тикнул, опасность=" + getDangerLevel());
    }
}
