package app;

import biome.*;
import npc.CritterNpc;
import npc.TownNpc;
import util.Position;
import world.World;
import world.WorldSettings;

import java.util.List;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        WorldSettings settings = new WorldSettings();
        World world = new World(settings);
        Random random = new Random();

        ForestBiome forest = new ForestBiome(1, "Forest");
        DesertBiome desert = new DesertBiome(2, "Desert");
        JungleBiome jungle = new JungleBiome(3, "Jungle");
        OceanBiome ocean = new OceanBiome(4, "Ocean");
        SnowBiome snow = new SnowBiome(5, "Snow");

        world.addBiome(snow);
        world.addBiome(ocean);
        world.addBiome(jungle);
        world.addBiome(desert);
        world.addBiome(forest);

        TownNpc guide = new TownNpc(101, "Гид", forest, forest, 5, new Position(0, 0), settings, List.of(), List.of(), false);
        TownNpc trader = new TownNpc(102, "Торговец", forest, forest, 5, new Position(0, 0), settings, List.of("Факел", "Веревка"), List.of("Факел", "Веревка", "Бомба"), false);
        TownNpc fisher = new TownNpc(103, "Рыбак", ocean, ocean, 5, new Position(100, 0), settings, List.of("Удочка"), List.of("Удочка", "Улучшенная удочка"), true);

        CritterNpc bunny = new CritterNpc(42, "Кролик", forest, forest, 3, new Position(2, 1), settings);
        CritterNpc bird = new CritterNpc(48, "Птица", forest, forest, 3, new Position(2, 1), settings);
        CritterNpc fish = new CritterNpc(57, "Золотая Рыбка", ocean, ocean, 3, new Position(105, 1), settings);

        forest.addNpc(guide);
        forest.addNpc(trader);
        ocean.addNpc(fisher);

        forest.addNpc(bunny);
        forest.addNpc(bird);
        ocean.addNpc(fish);

        for (int i = 0; i <= 24; i++){
            world.simulateHour(i);
            world.tryRandomTrade(0.1);
        }
    }
}
