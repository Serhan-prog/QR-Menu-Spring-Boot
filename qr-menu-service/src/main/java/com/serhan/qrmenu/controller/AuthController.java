package com.serhan.qrmenu.controller;

import com.serhan.qrmenu.dto.LoginRequest;
import com.serhan.qrmenu.model.User;
import com.serhan.qrmenu.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // Şifreleri hashlemediğin için direkt karşılaştırma yapıyoruz
            if (user.getPassword().equals(request.getPassword())) {
                
                // --- GÜVENLİK ANAHTARI OLUŞTURMA (Basic Auth) ---
                // Kullanıcı adı ve şifreyi Base64 formatına çeviriyoruz.
                // Frontend bunu her fetch isteğinde Header olarak gönderecek.
                String authString = user.getUsername() + ":" + user.getPassword();
                String authKey = "Basic " + Base64.getEncoder().encodeToString(authString.getBytes());

                // Kullanıcının bağlı olduğu restoran bilgileri
                Long resId = (user.getRestaurant() != null) ? user.getRestaurant().getId() : 0L;
                String resName = (user.getRestaurant() != null) ? user.getRestaurant().getName() : "Sistem";

                // Yanıtı hazırlıyoruz
                Map<String, Object> response = new HashMap<>();
                response.put("status", "success");
                response.put("role", user.getRole());
                response.put("username", user.getUsername());
                response.put("authKey", authKey); // Kritik: Bu anahtar her istekte kullanılacak
                response.put("restaurantId", resId);
                response.put("restaurantName", resName);

                return ResponseEntity.ok(response);
            }
        }
        // Güvenlik gereği 401 Unauthorized dönüyoruz
        return ResponseEntity.status(401).body(Map.of("message", "Kullanıcı adı veya şifre hatalı!"));
    }
}