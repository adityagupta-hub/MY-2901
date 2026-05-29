package com.foodorder.app.repository;

import com.foodorder.app.entity.Restaurant;
import com.foodorder.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByActiveTrue();

    List<Restaurant> findByOwner(User owner);

    List<Restaurant> findByOwnerId(Long ownerId);
}
