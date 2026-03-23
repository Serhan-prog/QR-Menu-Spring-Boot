package com.serhan.qrmenu.repository;

import com.serhan.qrmenu.model.Order;
import com.serhan.qrmenu.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Detaylı sipariş çekme (Zaten sendeydi, durabilir)
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product WHERE o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    // KRİTİK DOKUNUŞ: Mutfak paneli siparişleri çekerken ürünleri de (FETCH) beraberinde getirsin.
    // Böylece mutfakta "Ürünler listelenmiyor" hatası almazsın.
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items i WHERE o.restaurant.id = :restaurantId ORDER BY o.createdAt DESC")
    List<Order> findByRestaurantIdOrderByCreatedAtDesc(@Param("restaurantId") Long restaurantId);

    // Satış geçmişi için (Burası aynı kalabilir)
    List<Order> findByRestaurantIdAndStatusOrderByCreatedAtDesc(Long restaurantId, OrderStatus status);
}