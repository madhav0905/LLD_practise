package org.groww.service.impl;

import org.groww.entity.Product;
import org.groww.exception.InvalidInputException;
import org.groww.exception.ProductNotFoundException;
import org.groww.repository.ProductRepository;
import org.groww.service.ProductService;

import java.util.Optional;

public class ProductServiceImpl implements ProductService {
    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public Product addProduct(Product product) {
        validate(product);
        return repository.save(product);
    }

    @Override
    public Product editProduct(Product product) {
        validate(product);
        repository.findById(product.getId())
                .orElseThrow(() -> new ProductNotFoundException(product.getId()));
        return repository.save(product);
    }

    @Override
    public Optional<Product> getProductDetails(String productId) {
        return repository.findById(productId);
    }

    private void validate(Product product) {
        if (product == null || product.getId() == null || product.getId().isBlank()) {
            throw new InvalidInputException("Product id is required");
        }
        if (product.getName() == null || product.getName().isBlank()) {
            throw new InvalidInputException("Product name is required");
        }
        if (product.getPrice() == null || product.getPrice().signum() < 0) {
            throw new InvalidInputException("Product price must be zero or greater");
        }
    }
}
