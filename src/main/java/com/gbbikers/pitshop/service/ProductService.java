package com.gbbikers.pitshop.service;

import com.gbbikers.pitshop.dto.ProductRequest;
import com.gbbikers.pitshop.entity.Product;
import com.gbbikers.pitshop.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> findAll(String category, String search) {
        if (search != null && !search.isBlank()) {
            return productRepository.findByNameContainingIgnoreCaseOrBrandContainingIgnoreCase(search, search);
        }
        if (category != null && !category.isBlank() && !category.equalsIgnoreCase("all")) {
            return productRepository.findByCategory(category);
        }
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
    }

    @Transactional
    public Product create(ProductRequest req) {
        Product product = Product.builder()
                .name(req.getName())
                .brand(req.getBrand())
                .category(req.getCategory())
                .price(req.getPrice())
                .originalPrice(req.getOriginalPrice())
                .badge(req.getBadge())
                .description(req.getDescription())
                .emoji(req.getEmoji())
                .imageUrl(req.getImageUrl())
                .inStock(req.getInStock() == null || req.getInStock())
                .stockQuantity(req.getStockQuantity() == null ? 0 : req.getStockQuantity())
                .build();
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, ProductRequest req) {
        Product product = findById(id);
        product.setName(req.getName());
        product.setBrand(req.getBrand());
        product.setCategory(req.getCategory());
        product.setPrice(req.getPrice());
        product.setOriginalPrice(req.getOriginalPrice());
        product.setBadge(req.getBadge());
        product.setDescription(req.getDescription());
        product.setEmoji(req.getEmoji());
        product.setImageUrl(req.getImageUrl());
        if (req.getInStock() != null) product.setInStock(req.getInStock());
        if (req.getStockQuantity() != null) product.setStockQuantity(req.getStockQuantity());
        return productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new EntityNotFoundException("Product not found: " + id);
        }
        productRepository.deleteById(id);
    }
}
