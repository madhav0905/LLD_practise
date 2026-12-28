package org.groww.service.impl;

import org.groww.entity.Inventory;
import org.groww.exception.InvalidInputException;
import org.groww.repository.InventoryRepository;
import org.groww.service.InventoryService;

import java.util.List;
import java.util.UUID;

public class InventoryServiceImpl implements InventoryService {
    private final InventoryRepository repository;

    public InventoryServiceImpl(InventoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public Inventory addInventory(Inventory inventory) {
        validate(inventory);
        if (inventory.getId() == null || inventory.getId().isBlank()) {
            inventory.setId(UUID.randomUUID().toString());
        }
        return repository.save(inventory);
    }

    @Override
    public Inventory editInventory(Inventory inventory) {
        validate(inventory);
        return repository.save(inventory);
    }

    @Override
    public List<Inventory> getInventoryDetails(String productId) {
        return repository.findByProductId(productId);
    }

    private void validate(Inventory inventory) {
        if (inventory == null || inventory.getProductId() == null || inventory.getProductId().isBlank()) {
            throw new InvalidInputException("Inventory product id is required");
        }
        if (inventory.getStockLeft() < 0) {
            throw new InvalidInputException("Stock cannot be negative");
        }
    }
}
