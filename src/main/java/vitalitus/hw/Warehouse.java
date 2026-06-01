package vitalitus.hw;

import java.util.concurrent.ConcurrentHashMap;

public class Warehouse {
    private final ConcurrentHashMap<String, Integer> inventory = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Double> prices = new ConcurrentHashMap<>();

    public void addQuantity(String product, int amount) {
        inventory.merge(product, amount, Integer::sum);
    }

    public void subQuantity(String product, int amount) {
        inventory.computeIfPresent(product, (key, val) -> (val >= amount) ? val - amount : val);
    }

    public int getQuantity(String product) {
        return inventory.getOrDefault(product, 0);
    }

    public void setPrice(String product, double price) {
        prices.put(product, price);
    }
}
