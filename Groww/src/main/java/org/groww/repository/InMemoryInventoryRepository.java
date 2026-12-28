package org.groww.repository;

import org.groww.entity.Inventory;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

public class InMemoryInventoryRepository implements InventoryRepository {
    private final Map<String, Inventory> inventories = new ConcurrentHashMap<>();
    private final Map<String, ReentrantLock> productLocks = new ConcurrentHashMap<>();

    @Override
    public Inventory save(Inventory inventory) {
        inventories.put(inventory.getId(), inventory);
        return inventory;
    }

    @Override
    public List<Inventory> findByProductId(String productId) {
        return inventories.values().stream()
                .filter(inventory -> inventory.getProductId().equals(productId))
                .sorted(Comparator.comparing(Inventory::getId))
                .toList();
    }

    @Override
    public <T> T withProductLocks(Collection<String> productIds, Supplier<T> operation) {
        List<ReentrantLock> locks = productIds.stream()
                .distinct()
                .sorted()
                .map(productId -> productLocks.computeIfAbsent(productId, ignored -> new ReentrantLock()))
                .toList();
        locks.forEach(ReentrantLock::lock);
        try {
            return operation.get();
        } finally {
            for (int index = locks.size() - 1; index >= 0; index--) {
                locks.get(index).unlock();
            }
        }
    }
}
