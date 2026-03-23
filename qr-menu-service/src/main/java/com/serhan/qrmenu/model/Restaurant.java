package com.serhan.qrmenu.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "restaurants")
@Data
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String subdomain;

    private String phone;
    private String address;

    // SaaS Abonelik Bilgileri
    @Column(name = "plan_type")
    private String planType; // Varsayılan değer silindi, null başlar.

    @Column(name = "subscription_end_date")
    private LocalDateTime subscriptionEndDate;

    @Column(name = "is_active")
    private boolean isActive; // Varsayılan true silindi.

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Helper: Abonelik bitti mi kontrolü
    public boolean isSubscriptionExpired() {
        if (subscriptionEndDate == null) return true;
        return LocalDateTime.now().isAfter(subscriptionEndDate);
    }
}