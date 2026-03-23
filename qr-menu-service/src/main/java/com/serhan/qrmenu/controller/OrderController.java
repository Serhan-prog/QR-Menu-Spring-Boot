package com.serhan.qrmenu.controller;

import com.serhan.qrmenu.model.Order;
import com.serhan.qrmenu.model.OrderStatus;
import com.serhan.qrmenu.repository.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderRepository orderRepository;
    
    // SaaS Yapısı: Her restoranın kendi garson çağrı listesi
    // Map<RestoranID, Map<MasaNo, Durum>>
    private static Map<Long, Map<String, String>> waiterCalls = new ConcurrentHashMap<>();

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // 1. Yeni Sipariş Verme
    @PostMapping
    @Transactional
    public ResponseEntity<Order> placeOrder(@RequestBody Order order) {
        if (order.getItems() != null) {
            order.getItems().forEach(item -> item.setOrder(order));
        }
        if (order.getStatus() == null) {
            order.setStatus(OrderStatus.PENDING);
        }
        return ResponseEntity.ok(orderRepository.save(order));
    }

    // 2. TEKİL SİPARİŞ GETİRME (Kritik: order-status.html sayfasının çalışması için gerekli)
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 3. Restorana Özel Siparişleri Listeleme (Mutfak Paneli için)
    @GetMapping("/restaurant/{restaurantId}")
    public List<Order> getOrders(@PathVariable Long restaurantId) {
        return orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId);
    }

    // 4. Sipariş Durumu Güncelleme (Hazırla/Tamamla/İptal Butonları)
    @PatchMapping("/{id}/status")
    @Transactional
    public ResponseEntity<Order> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(status);
                    return ResponseEntity.ok(orderRepository.save(order));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 5. Garson Çağırma (Müşteri tarafı)
    @PostMapping("/waiter-call")
    public ResponseEntity<?> callWaiter(@RequestBody Map<String, Object> payload) {
        try {
            // Payload'dan ID alırken oluşabilecek String/Integer karmaşasını önleyen güvenli yol:
            Long resId = Long.parseLong(payload.get("restaurantId").toString());
            String tableNo = payload.get("tableNo").toString();
            
            waiterCalls.computeIfAbsent(resId, k -> new ConcurrentHashMap<>())
                       .put(tableNo, "PENDING");
                       
            return ResponseEntity.ok(Map.of("message", "Garson çağrıldı", "success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Geçersiz istek verisi"));
        }
    }

    // 6. Garson Çağrılarını Getirme (Mutfak Paneli için)
    @GetMapping("/waiter-calls/{restaurantId}")
    public Map<String, String> getWaiterCalls(@PathVariable Long restaurantId) {
        return waiterCalls.getOrDefault(restaurantId, new ConcurrentHashMap<>());
    }

    // 7. Garson Çağrısını Silme (Mutfak Paneli "Tamam" butonu için)
    @DeleteMapping("/waiter-call/{restaurantId}/{tableNo}")
    public ResponseEntity<?> resolveWaiterCall(@PathVariable Long restaurantId, @PathVariable String tableNo) {
        if (waiterCalls.containsKey(restaurantId)) {
            waiterCalls.get(restaurantId).remove(tableNo);
        }
        return ResponseEntity.ok().build();
    }
}