package com.technova.shop.service;

import com.technova.shop.dto.RevenueResponse;
import com.technova.shop.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {
    private final OrderRepository orderRepository;

    public ReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public RevenueResponse revenue() {
        return new RevenueResponse(orderRepository.calculatePaidRevenue());
    }
}
