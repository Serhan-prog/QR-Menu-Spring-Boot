package com.serhan.qrmenu.controller;

import com.serhan.qrmenu.model.Category;
import com.serhan.qrmenu.repository.CategoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/restaurant/{restaurantId}")
    public List<Category> getCategoriesByRestaurant(@PathVariable Long restaurantId) {
        return categoryRepository.findByRestaurantIdOrderByPriorityAsc(restaurantId);
    }

    @PostMapping
    public Category createCategory(@RequestBody Category category) {
        return categoryRepository.save(category);
    }

    // --- BU METOD EKSİKTİ, EKLENDİ ---
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        return categoryRepository.findById(id).map(category -> {
            categoryRepository.delete(category);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}