package com.serhan.qrmenu.controller;

import com.serhan.qrmenu.model.User;
import com.serhan.qrmenu.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin("*")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 1. Restorana ait tüm personelleri listele
    @GetMapping("/restaurant/{restaurantId}")
    public List<User> getUsersByRestaurant(@PathVariable Long restaurantId) {
        return userRepository.findByRestaurantId(restaurantId);
    }

    // 2. Yeni Personel Kaydet (Admin veya Kitchen)
    @PostMapping("/register")
    public ResponseEntity<?> registerStaff(@RequestBody User user) {
        // Kullanıcı adı kontrolü
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Bu kullanıcı adı zaten alınmış!"));
        }
        
        // Frontend'den gelen User objesi içinde restaurant.id dolu olmalı
        User savedUser = userRepository.save(user);
        return ResponseEntity.ok(savedUser);
    }

    // 3. Personel Sil
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        return userRepository.findById(id).map(user -> {
            userRepository.delete(user);
            return ResponseEntity.ok(Map.of("message", "Kullanıcı başarıyla silindi."));
        }).orElse(ResponseEntity.notFound().build());
    }
}