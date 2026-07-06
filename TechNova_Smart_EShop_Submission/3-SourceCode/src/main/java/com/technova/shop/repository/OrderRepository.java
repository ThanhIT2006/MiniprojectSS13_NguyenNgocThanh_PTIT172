package com.technova.shop.repository;

import com.technova.shop.entity.Order;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = {"user", "items", "items.product"})
    @Query("select o from CustomerOrder o where o.id = :id")
    Optional<Order> findWithItemsById(Long id);

    @EntityGraph(attributePaths = {"items", "items.product"})
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("select coalesce(sum(o.totalAmount), 0) from CustomerOrder o where o.status = com.technova.shop.entity.OrderStatus.PAID")
    java.math.BigDecimal calculatePaidRevenue();
}
