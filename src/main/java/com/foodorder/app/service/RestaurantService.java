package com.foodorder.app.service;

import com.foodorder.app.dto.restaurant.RestaurantRequest;
import com.foodorder.app.dto.restaurant.RestaurantResponse;
import com.foodorder.app.entity.Restaurant;
import com.foodorder.app.entity.User;
import com.foodorder.app.entity.enums.Role;
import com.foodorder.app.exception.BadRequestException;
import com.foodorder.app.exception.ResourceNotFoundException;
import com.foodorder.app.repository.RestaurantRepository;
import com.foodorder.app.repository.UserRepository;
import com.foodorder.app.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<RestaurantResponse> listActive() {
        return restaurantRepository.findByActiveTrue().stream()
                .map(RestaurantResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getById(Long id) {
        return RestaurantResponse.from(findRestaurant(id));
    }

    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    @Transactional
    public RestaurantResponse create(RestaurantRequest request) {
        User owner = userRepository.findById(SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));
        if (owner.getRole() != Role.RESTAURANT_OWNER && owner.getRole() != Role.ADMIN) {
            throw new BadRequestException("Only restaurant owners can create restaurants");
        }
        Restaurant restaurant = Restaurant.builder()
                .name(request.name().trim())
                .description(request.description())
                .address(request.address().trim())
                .cuisineType(request.cuisineType())
                .owner(owner)
                .active(true)
                .build();
        return RestaurantResponse.from(restaurantRepository.save(restaurant));
    }

    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    @Transactional
    public RestaurantResponse update(Long id, RestaurantRequest request) {
        Restaurant restaurant = findRestaurant(id);
        authorizeOwner(restaurant);
        restaurant.setName(request.name().trim());
        restaurant.setDescription(request.description());
        restaurant.setAddress(request.address().trim());
        restaurant.setCuisineType(request.cuisineType());
        return RestaurantResponse.from(restaurantRepository.save(restaurant));
    }

    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    @Transactional(readOnly = true)
    public List<RestaurantResponse> listMyRestaurants() {
        Long ownerId = SecurityUtils.getCurrentUserId();
        return restaurantRepository.findByOwnerId(ownerId).stream()
                .map(RestaurantResponse::from)
                .toList();
    }

    private void authorizeOwner(Restaurant restaurant) {
        if (SecurityUtils.hasRole("ADMIN")) {
            return;
        }
        if (!restaurant.getOwner().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BadRequestException("Not authorized to modify this restaurant");
        }
    }

    private Restaurant findRestaurant(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found: " + id));
    }
}
