package com.serhan.qrmenu.controller;

import com.serhan.qrmenu.model.Product;
import com.serhan.qrmenu.repository.ProductRepository;
import com.serhan.qrmenu.repository.OrderRepository; // Eklendi
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @PostMapping
    public Product saveProduct(@RequestBody Product product) {
        return productRepository.save(product);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public List<Product> getProductsByRestaurant(@PathVariable Long restaurantId) {
        return productRepository.findByRestaurantId(restaurantId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            // Spring Boot otomatik olarak sipariş kontrolü yapacaktır (FK Constraint)
            productRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Bu ürün sipariş kayıtlarında bulunduğu için tamamen silinemez. Lütfen pasife alın.");
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> toggleStatus(@PathVariable Long id, @RequestParam boolean available) {
        return productRepository.findById(id).map(product -> {
            product.setAvailable(available);
            productRepository.save(product);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}