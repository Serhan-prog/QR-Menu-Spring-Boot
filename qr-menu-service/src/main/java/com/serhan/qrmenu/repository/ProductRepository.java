package com.serhan.qrmenu.repository;

import com.serhan.qrmenu.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    // Belirli bir kategorideki ürünleri listelemek için
    List<Product> findByCategoryId(Long categoryId);
    
    // Belirli bir restoranın tüm ürünlerini listelemek için
    List<Product> findByRestaurantId(Long restaurantId);
}