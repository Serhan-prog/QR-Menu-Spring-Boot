package com.serhan.qrmenu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. CORS Ayarları: Tarayıcıdan gelen isteklerin engellenmemesi için
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // 2. CSRF: API üzerinden veri gönderirken (POST/PUT) hata almamak için kapatıyoruz
            .csrf(csrf -> csrf.disable())
            
            // 3. İzinler: TÜM yolları herkese açıyoruz (Giriş hatasını çözen ana nokta)
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll() 
            )
            
            // 4. Spring'in kendi varsayılan giriş ekranlarını kapatıyoruz
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            
            // 5. Frame Options: H2 konsolu gibi araçlar kullanıyorsan gerekli
            .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }

    // Frontend (HTML) dosyalarının backend ile sorunsuz konuşması için CORS yapılandırması
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*")); // Geliştirme aşamasında her yerden erişime izin ver
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}