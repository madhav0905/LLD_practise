package org.groww.service;

import org.groww.entity.Inventory;

import java.util.List;

public interface InventoryService {
    Inventory addInventory(Inventory inventory);
    Inventory editInventory(Inventory inventory);
    List<Inventory> getInventoryDetails(String productId);

    default Inventory add(Inventory inventory) {
        return addInventory(inventory);
    }

    default Inventory edit(Inventory inventory) {
        return editInventory(inventory);
    }
}
