package com.serhan.qrmenu.repository;

import com.serhan.qrmenu.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    // Sadece belirli bir restorana ait kategorileri getirmek için:
    List<Category> findByRestaurantIdOrderByPriorityAsc(Long restaurantId);
}