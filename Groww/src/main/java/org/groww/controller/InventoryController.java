package org.groww.controller;

import org.groww.entity.Inventory;
import org.groww.service.InventoryService;

import java.util.List;



public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public Inventory addInventory(Inventory inventory) {
        return inventoryService.addInventory(inventory);
    }

    public Inventory editInventory(Inventory inventory) {
        return inventoryService.editInventory(inventory);
    }

    public List<Inventory> getInventory(String productId) {
        return inventoryService.getInventoryDetails(productId);
    }
}
