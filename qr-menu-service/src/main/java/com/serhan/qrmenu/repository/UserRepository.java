package com.serhan.qrmenu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.serhan.qrmenu.model.User;
import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    // Giriş işlemi için
    Optional<User> findByUsername(String username);

    // --- YENİ: Restorana özel personel listesi için ---
    List<User> findByRestaurantId(Long restaurantId);
}