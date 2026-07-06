package com.technova.shop.service;

import com.technova.shop.dto.CreateOrderRequest;
import com.technova.shop.dto.OrderItemResponse;
import com.technova.shop.dto.OrderResponse;
import com.technova.shop.entity.Order;
import com.technova.shop.entity.OrderItem;
import com.technova.shop.entity.OrderStatus;
import com.technova.shop.entity.Product;
import com.technova.shop.exception.BusinessException;
import com.technova.shop.exception.ResourceNotFoundException;
import com.technova.shop.repository.OrderRepository;
import com.technova.shop.repository.ProductRepository;
import com.technova.shop.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrderResponse create(String email, CreateOrderRequest request) {
        var user = userRepository.findWithRolesByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Order order = new Order();
        order.setUser(user);
        BigDecimal total = BigDecimal.ZERO;

        for (var itemRequest : request.items()) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + itemRequest.productId()));
            if (!product.isActive()) {
                throw new BusinessException("Product is not available: " + product.getName());
            }
            if (product.getStockQuantity() < itemRequest.quantity()) {
                throw new BusinessException("Not enough stock for product: " + product.getName());
            }

            product.setStockQuantity(product.getStockQuantity() - itemRequest.quantity());
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.quantity());
            orderItem.setUnitPrice(product.getPrice());
            order.addItem(orderItem);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())));
        }

        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);
        return orderRepository.findWithItemsById(saved.getId()).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {
        var user = userRepository.findWithRolesByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse pay(String email, Long orderId) {
        Order order = orderRepository.findWithItemsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getUser().getEmail().equals(email)) {
            throw new BusinessException("You can only pay your own order");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("Cancelled order cannot be paid");
        }
        order.setStatus(OrderStatus.PAID);
        return toResponse(order);
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice()
                ))
                .toList();
        return new OrderResponse(order.getId(), order.getStatus(), order.getTotalAmount(), order.getCreatedAt(), items);
    }
}
