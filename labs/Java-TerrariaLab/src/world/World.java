package world;

import biome.Biome;
import enums.TimeOfDay;
import enums.Weather;
import exceptions.NoSuitableBiomeException;
import npc.Npc;
import npc.Trader;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class World {
    private final List<Biome> biomes = new ArrayList<>();
    private final WorldSettings settings;
    private final Random random = new Random();

    public World(WorldSettings settings) {
        this.settings = settings;
    }

    public void addBiome(Biome biome) { biomes.add(biome); }

    public void simulateHour(int hour) {
        System.out.println("\n=== ЧАС " + hour + " ===");
        settings.setTimeOfDay((hour >= 20 || hour < 6) ? TimeOfDay.NIGHT : TimeOfDay.DAY);
        settings.setWeather(random.nextDouble() < 0.3 ? Weather.RAIN : Weather.CLEAN);
        System.out.println("[МИР] " + settings);
        for (Biome biome : biomes) {
            biome.tick(settings);
            for (int i = 0; i < biome.getNpcs().size(); i++) {
                Npc npc = biome.getNpcs().get(i);
                try {
                    npc.updateState();
                } catch (RuntimeException e) {
                    System.out.println("[ОШИБКА] " + e.getMessage());
                }
                if (random.nextDouble() < 0.1 && biomes.size() > 0) {
                    Biome target = biomes.get(random.nextInt(biomes.size()));
                    try {
                        npc.moveTo(target);
                    } catch (NoSuitableBiomeException e) {
                        System.out.println("[ПРЕДУПРЕЖДЕНИЕ] " + e.getMessage());
                    }
                }
            }
        }
    }

    public void tryRandomTrade(double chance) {
        if (random.nextDouble() >= chance) return;
        List<Trader> traders = new ArrayList<>();
        for (Biome biome : biomes) {
            for (Npc npc : biome.getNpcs()) {
                if (npc instanceof Trader t) {
                    traders.add(t);
                }
            }
        }
        if (traders.isEmpty()) {
            System.out.println("[ТОРГОВЛЯ] Торговцев рядом нет.");
            return;
        }
        Trader chosen = traders.get(random.nextInt(traders.size()));
        if (((Npc) chosen).getHappiness() >= 8) {
            chosen.tradePlus();
        } else {
            chosen.trade();
        }
    }
}
