package org.groww.repository;

import org.groww.entity.Inventory;

import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

public interface InventoryRepository {
    Inventory save(Inventory inventory);
    List<Inventory> findByProductId(String productId);
    <T> T withProductLocks(Collection<String> productIds, Supplier<T> operation);
}
