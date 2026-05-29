package com.foodorder.app.service;

import com.foodorder.app.dto.order.CreateOrderRequest;
import com.foodorder.app.dto.order.OrderResponse;
import com.foodorder.app.dto.order.UpdateOrderStatusRequest;
import com.foodorder.app.entity.MenuItem;
import com.foodorder.app.entity.Order;
import com.foodorder.app.entity.OrderItem;
import com.foodorder.app.entity.Restaurant;
import com.foodorder.app.entity.User;
import com.foodorder.app.entity.enums.OrderStatus;
import com.foodorder.app.exception.BadRequestException;
import com.foodorder.app.exception.ResourceNotFoundException;
import com.foodorder.app.repository.MenuItemRepository;
import com.foodorder.app.repository.OrderRepository;
import com.foodorder.app.repository.RestaurantRepository;
import com.foodorder.app.repository.UserRepository;
import com.foodorder.app.security.SecurityUtils;
import com.foodorder.app.util.OrderCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final NotificationService notificationService;

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        User customer = userRepository.findById(SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        Restaurant restaurant = restaurantRepository.findById(request.restaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        if (!restaurant.isActive()) {
            throw new BadRequestException("Restaurant is not accepting orders");
        }

        Order order = Order.builder()
                .customer(customer)
                .restaurant(restaurant)
                .status(OrderStatus.PENDING)
                .deliveryAddress(request.deliveryAddress().trim())
                .notes(request.notes())
                .items(new ArrayList<>())
                .build();

        for (var itemRequest : request.items()) {
            MenuItem menuItem = menuItemRepository.findById(itemRequest.menuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + itemRequest.menuItemId()));
            if (!menuItem.getRestaurant().getId().equals(restaurant.getId())) {
                throw new BadRequestException("Menu item does not belong to selected restaurant");
            }
            if (!menuItem.isAvailable()) {
                throw new BadRequestException("Menu item unavailable: " + menuItem.getName());
            }
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .menuItem(menuItem)
                    .quantity(itemRequest.quantity())
                    .unitPrice(menuItem.getPrice())
                    .lineTotal(OrderCalculator.lineTotal(menuItem, itemRequest.quantity()))
                    .build();
            order.getItems().add(orderItem);
        }

        order.setTotalAmount(OrderCalculator.orderTotal(order.getItems()));
        Order saved = orderRepository.save(order);
        notificationService.publishOrderStatusUpdate(saved.getId(), saved.getStatus());
        return OrderResponse.from(saved);
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'RESTAURANT_OWNER', 'ADMIN')")
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        Order order = findOrder(orderId);
        authorizeOrderAccess(order);
        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Order cannot be cancelled in status: " + order.getStatus());
        }
        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);
        notificationService.publishOrderStatusUpdate(saved.getId(), saved.getStatus());
        return OrderResponse.from(saved);
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'RESTAURANT_OWNER', 'ADMIN')")
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        Order order = findOrder(orderId);
        authorizeOrderAccess(order);
        return OrderResponse.from(order);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional(readOnly = true)
    public List<OrderResponse> getCustomerOrderHistory() {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(SecurityUtils.getCurrentUserId()).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    @Transactional
    public OrderResponse updateStatus(Long orderId, UpdateOrderStatusRequest request) {
        Order order = findOrder(orderId);
        if (SecurityUtils.hasRole("RESTAURANT_OWNER")
                && !order.getRestaurant().getOwner().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BadRequestException("Not authorized to update this order");
        }
        order.setStatus(request.status());
        Order saved = orderRepository.save(order);
        notificationService.publishOrderStatusUpdate(saved.getId(), saved.getStatus());
        return OrderResponse.from(saved);
    }

    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    @Transactional(readOnly = true)
    public List<OrderResponse> getRestaurantOrders(Long restaurantId) {
        return orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId).stream()
                .map(OrderResponse::from)
                .toList();
    }

    private void authorizeOrderAccess(Order order) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (SecurityUtils.hasRole("ADMIN")) {
            return;
        }
        if (SecurityUtils.hasRole("CUSTOMER") && order.getCustomer().getId().equals(userId)) {
            return;
        }
        if (SecurityUtils.hasRole("RESTAURANT_OWNER")
                && order.getRestaurant().getOwner().getId().equals(userId)) {
            return;
        }
        throw new BadRequestException("Not authorized to access this order");
    }

    private Order findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }
}
