package com.serhan.qrmenu.controller;

import com.serhan.qrmenu.model.Restaurant;
import com.serhan.qrmenu.model.User;
import com.serhan.qrmenu.repository.RestaurantRepository;
import com.serhan.qrmenu.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/restaurants")
@CrossOrigin("*")
public class RestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public RestaurantController(RestaurantRepository restaurantRepository, UserRepository userRepository) {
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    // Tüm restoranları listeleme
    @GetMapping
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    // --- GÜNCELLEME: TEKİL RESTORAN GETİRME METODU (MENÜ İÇİN KRİTİK) ---
    @GetMapping("/{id}")
    public ResponseEntity<Restaurant> getRestaurantById(@PathVariable Long id) {
        return restaurantRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    // ------------------------------------------------------------------

    @PostMapping("/register")
    public ResponseEntity<?> registerNewRestaurant(@RequestBody Map<String, Object> payload) {
        try {
            // 1. Önce Restoranı Oluştur
            Restaurant res = new Restaurant();
            res.setName((String) payload.get("name"));
            
            // Subdomain oluşturma (Türkçe karakterleri ve boşlukları temizler)
            String rawName = (String) payload.get("name");
            String cleanSubdomain = rawName.toLowerCase()
                                            .replace("ı", "i").replace("ğ", "g")
                                            .replace("ü", "u").replace("ş", "s")
                                            .replace("ö", "o").replace("ç", "c")
                                            .replaceAll("\\s+", "");
            res.setSubdomain(cleanSubdomain);
            
            // SaaS Alanlarını Set Et
            res.setPlanType((String) payload.get("planType"));
            res.setActive(true); // Yeni kayıt varsayılan aktif

            // Abonelik Süresi Hesaplama
            int months = Integer.parseInt(payload.get("months").toString());
            res.setSubscriptionEndDate(LocalDateTime.now().plusMonths(months));

            Restaurant savedRes = restaurantRepository.save(res);

            // 2. Bu Restorana Bağlı Admin Kullanıcısını Oluştur
            User adminUser = new User();
            adminUser.setUsername((String) payload.get("adminUsername"));
            adminUser.setPassword((String) payload.get("adminPassword"));
            adminUser.setRole("ADMIN");
            adminUser.setRestaurant(savedRes);
            userRepository.save(adminUser);

            return ResponseEntity.ok(Map.of("message", "Restoran ve Admin başarıyla oluşturuldu!"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Hata: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRestaurant(@PathVariable Long id) {
        // Not: CascadeType.ALL yoksa önce bu restorana ait kullanıcıları silmen gerekebilir
        restaurantRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "İşletme ve bağlı veriler silindi."));
    }
}