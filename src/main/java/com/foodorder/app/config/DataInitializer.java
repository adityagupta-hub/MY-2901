package com.foodorder.app.config;

import com.foodorder.app.entity.MenuItem;
import com.foodorder.app.entity.Restaurant;
import com.foodorder.app.entity.User;
import com.foodorder.app.entity.enums.Role;
import com.foodorder.app.repository.MenuItemRepository;
import com.foodorder.app.repository.RestaurantRepository;
import com.foodorder.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        log.info("Seeding sample data...");

        User admin = saveUser("admin@foodorder.local", "Admin User", Role.ADMIN);
        User owner = saveUser("owner@foodorder.local", "Restaurant Owner", Role.RESTAURANT_OWNER);
        saveUser("customer@foodorder.local", "Sample Customer", Role.CUSTOMER);

        Restaurant restaurant = Restaurant.builder()
                .name("Spice Garden")
                .description("Authentic Indian cuisine")
                .address("123 Main Street, Food City")
                .cuisineType("Indian")
                .owner(owner)
                .active(true)
                .build();
        restaurant = restaurantRepository.save(restaurant);

        menuItemRepository.save(MenuItem.builder()
                .name("Butter Chicken")
                .description("Creamy tomato curry with tender chicken")
                .price(new BigDecimal("14.99"))
                .category("Main")
                .restaurant(restaurant)
                .available(true)
                .build());
        menuItemRepository.save(MenuItem.builder()
                .name("Garlic Naan")
                .description("Fresh baked flatbread")
                .price(new BigDecimal("3.49"))
                .category("Bread")
                .restaurant(restaurant)
                .available(true)
                .build());

        log.info("Sample data seeded. Admin: {} / password: ChangeMe123!", admin.getEmail());
    }

    private User saveUser(String email, String name, Role role) {
        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode("ChangeMe123!"))
                .fullName(name)
                .role(role)
                .active(true)
                .build();
        return userRepository.save(user);
    }
}
