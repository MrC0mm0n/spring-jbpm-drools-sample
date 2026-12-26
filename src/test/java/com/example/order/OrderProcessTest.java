package com.example.order;

import com.example.order.model.Order;
import com.example.order.service.OrderProcessService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OrderProcessTest {

    @Autowired
    private OrderProcessService orderProcessService;

    @Test
    void goldOrderGetsTwentyPercentAndIsAutoApproved() {
        Order order = new Order("ORD-GOLD", "Alice", "GOLD", 500.0);
        Map<String, Object> result = orderProcessService.processOrder(order);
        Order processed = (Order) result.get("order");

        assertThat(processed.getDiscountPercent()).isEqualTo(20.0);
        assertThat(processed.getDiscountAmount()).isEqualTo(100.0);
        assertThat(processed.getFinalAmount()).isEqualTo(400.0);
        assertThat(processed.isApproved()).isTrue();
        assertThat(processed.getStatus()).isEqualTo("APPROVED");
    }

    @Test
    void silverOrderGetsTenPercentAndIsAutoApproved() {
        Order order = new Order("ORD-SILVER", "Bob", "SILVER", 800.0);
        Map<String, Object> result = orderProcessService.processOrder(order);
        Order processed = (Order) result.get("order");

        assertThat(processed.getDiscountPercent()).isEqualTo(10.0);
        assertThat(processed.getDiscountAmount()).isEqualTo(80.0);
        assertThat(processed.getFinalAmount()).isEqualTo(720.0);
        assertThat(processed.isApproved()).isTrue();
        assertThat(processed.getStatus()).isEqualTo("APPROVED");
    }

    @Test
    void highValueOrderRequiresManualReview() {
        Order order = new Order("ORD-HIGH", "Dana", "GOLD", 1500.0);
        Map<String, Object> result = orderProcessService.processOrder(order);
        Order processed = (Order) result.get("order");

        assertThat(processed.getDiscountPercent()).isEqualTo(20.0);
        assertThat(processed.getDiscountAmount()).isEqualTo(300.0);
        assertThat(processed.getFinalAmount()).isEqualTo(1200.0);
        assertThat(processed.isApproved()).isFalse();
        assertThat(processed.getStatus()).isEqualTo("MANUAL_REVIEW");
    }
}
