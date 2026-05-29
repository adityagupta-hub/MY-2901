package com.foodorder.app.controller;

import com.foodorder.app.dto.menu.MenuItemRequest;
import com.foodorder.app.dto.menu.MenuItemResponse;
import com.foodorder.app.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
@Tag(name = "Menu", description = "Restaurant menu management")
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/restaurants/{restaurantId}")
    @Operation(summary = "List menu items for a restaurant")
    public List<MenuItemResponse> list(@PathVariable Long restaurantId) {
        return menuService.listByRestaurant(restaurantId);
    }

    @PostMapping("/restaurants/{restaurantId}/items")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add menu item")
    public MenuItemResponse add(@PathVariable Long restaurantId, @Valid @RequestBody MenuItemRequest request) {
        return menuService.addItem(restaurantId, request);
    }

    @PutMapping("/restaurants/{restaurantId}/items/{itemId}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update menu item")
    public MenuItemResponse update(
            @PathVariable Long restaurantId,
            @PathVariable Long itemId,
            @Valid @RequestBody MenuItemRequest request) {
        return menuService.updateItem(restaurantId, itemId, request);
    }

    @DeleteMapping("/restaurants/{restaurantId}/items/{itemId}")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete menu item")
    public void delete(@PathVariable Long restaurantId, @PathVariable Long itemId) {
        menuService.deleteItem(restaurantId, itemId);
    }
}
