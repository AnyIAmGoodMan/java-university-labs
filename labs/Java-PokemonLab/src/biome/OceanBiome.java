package biome;

import enums.BiomeType;
import enums.TimeOfDay;
import enums.Weather;
import world.WorldSettings;

public class OceanBiome extends Biome {
    public OceanBiome(int id, String name) {
        super(id, name, BiomeType.OCEAN, 1);
    }

    public void tick(WorldSettings settings) {
        if (settings.getWeather() == Weather.RAIN) {
            if (settings.getTimeOfDay() == TimeOfDay.NIGHT) {
                setDangerLevel(4);
            } else {
                setDangerLevel(3);
            }
        }else{
            if (settings.getTimeOfDay() == TimeOfDay.NIGHT) {
                setDangerLevel(1);
            } else {
                setDangerLevel(0);
            }
        }
        System.out.println("[БИОМ] " + getName() + " тикнул, опасность=" + getDangerLevel());
    }
}
