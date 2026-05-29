package com.foodorder.app.service;

import com.foodorder.app.dto.menu.MenuItemRequest;
import com.foodorder.app.dto.menu.MenuItemResponse;
import com.foodorder.app.entity.MenuItem;
import com.foodorder.app.entity.Restaurant;
import com.foodorder.app.exception.BadRequestException;
import com.foodorder.app.exception.ResourceNotFoundException;
import com.foodorder.app.repository.MenuItemRepository;
import com.foodorder.app.repository.RestaurantRepository;
import com.foodorder.app.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional(readOnly = true)
    public List<MenuItemResponse> listByRestaurant(Long restaurantId) {
        return menuItemRepository.findByRestaurantIdAndAvailableTrue(restaurantId).stream()
                .map(MenuItemResponse::from)
                .toList();
    }

    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    @Transactional
    public MenuItemResponse addItem(Long restaurantId, MenuItemRequest request) {
        Restaurant restaurant = findRestaurant(restaurantId);
        authorizeOwner(restaurant);
        MenuItem item = MenuItem.builder()
                .name(request.name().trim())
                .description(request.description())
                .price(request.price())
                .category(request.category())
                .available(request.available() == null || request.available())
                .restaurant(restaurant)
                .build();
        return MenuItemResponse.from(menuItemRepository.save(item));
    }

    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    @Transactional
    public MenuItemResponse updateItem(Long restaurantId, Long itemId, MenuItemRequest request) {
        MenuItem item = findMenuItem(restaurantId, itemId);
        authorizeOwner(item.getRestaurant());
        item.setName(request.name().trim());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setCategory(request.category());
        if (request.available() != null) {
            item.setAvailable(request.available());
        }
        return MenuItemResponse.from(menuItemRepository.save(item));
    }

    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    @Transactional
    public void deleteItem(Long restaurantId, Long itemId) {
        MenuItem item = findMenuItem(restaurantId, itemId);
        authorizeOwner(item.getRestaurant());
        menuItemRepository.delete(item);
    }

    private void authorizeOwner(Restaurant restaurant) {
        if (SecurityUtils.hasRole("ADMIN")) {
            return;
        }
        if (!restaurant.getOwner().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BadRequestException("Not authorized to manage this menu");
        }
    }

    private Restaurant findRestaurant(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found: " + id));
    }

    private MenuItem findMenuItem(Long restaurantId, Long itemId) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + itemId));
        if (!item.getRestaurant().getId().equals(restaurantId)) {
            throw new BadRequestException("Menu item does not belong to restaurant");
        }
        return item;
    }
}
