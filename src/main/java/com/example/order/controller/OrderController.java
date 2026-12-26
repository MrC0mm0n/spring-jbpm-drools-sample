package com.example.order.controller;

import com.example.order.model.Order;
import com.example.order.service.OrderProcessService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderProcessService orderProcessService;

    public OrderController(OrderProcessService orderProcessService) {
        this.orderProcessService = orderProcessService;
    }

    @PostMapping("/process")
    public Map<String, Object> processOrder(@RequestBody Order order) {
        return orderProcessService.processOrder(order);
    }

    @GetMapping("/sample")
    public List<Map<String, Object>> runSamples() {
        return List.of(
                orderProcessService.processOrder(new Order("ORD-1001", "Alice", "GOLD", 500.0)),
                orderProcessService.processOrder(new Order("ORD-1002", "Bob", "SILVER", 800.0)),
                orderProcessService.processOrder(new Order("ORD-1003", "Charlie", "REGULAR", 250.0)),
                orderProcessService.processOrder(new Order("ORD-1004", "Dana", "GOLD", 1500.0))
        );
    }
}
