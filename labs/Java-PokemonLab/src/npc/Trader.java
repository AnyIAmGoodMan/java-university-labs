package npc;

import java.util.List;

public interface Trader {
    List<String> getShopItems();
    List<String> getShopItemsPlus();


    default void trade() {
        System.out.println("[ТОРГОВЛЯ] Предметы: " + getShopItems());
    }
    default void tradePlus() {
        System.out.println("[ТОРГОВЛЯ] Предметы: " + getShopItemsPlus());
    }
}
