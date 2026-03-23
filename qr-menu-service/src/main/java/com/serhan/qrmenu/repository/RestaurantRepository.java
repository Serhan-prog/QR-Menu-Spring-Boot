package com.serhan.qrmenu.repository;

import com.serhan.qrmenu.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    // JpaRepository sayesinde save, findAll, delete gibi metodlar hazır gelir.
}