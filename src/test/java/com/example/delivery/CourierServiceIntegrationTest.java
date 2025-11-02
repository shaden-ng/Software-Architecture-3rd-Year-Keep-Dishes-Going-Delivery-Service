package com.example.delivery;

import com.example.delivery.application.CourierService;
import com.example.delivery.api.dtos.PayoutDto;
import com.example.delivery.domain.courier.Courier;
import com.example.delivery.domain.courier.CourierId;
import com.example.delivery.domain.courier.CourierRepository;
import com.example.delivery.domain.order.Order;
import com.example.delivery.domain.order.OrderId;
import com.example.delivery.domain.order.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class CourierServiceIntegrationTest {

    @Autowired
    private CourierService courierService;

    @Autowired
    private CourierRepository courierRepository;

    @Autowired
    private OrderRepository orderRepository;

    private Courier courier;
    private CourierId courierId;

    @BeforeEach
    void setUp() {
        courierId = new CourierId(UUID.randomUUID());
        courier = new Courier(courierId, "John Doe", BigDecimal.ZERO, List.of(), null);
        courierRepository.save(courier);

        Order order1 = new Order(new OrderId(UUID.randomUUID()), "Order 1", "Desc 1", 20.0);
        Order order2 = new Order(new OrderId(UUID.randomUUID()), "Order 2", "Desc 2", 15.0);
        orderRepository.save(order1);
        orderRepository.save(order2);

        // Workflow: assign -> pick up -> complete delivery
        courierService.selfAssignOrder(courierId, order1.getId());
        courierService.pickUpOrder(courierId);
        courierService.completeDelivery(courierId);

        courierService.selfAssignOrder(courierId, order2.getId());
        courierService.pickUpOrder(courierId);
        courierService.completeDelivery(courierId);
    }

    @Test
    void testCompletedDeliveriesWithRunningTotal() {
        List<PayoutDto> payouts = courierService.getCompletedDeliveries(courierId);

        assertThat(payouts).hasSize(2);

        BigDecimal firstAmount = payouts.get(0).amount();
        BigDecimal secondAmount = payouts.get(1).amount();
        BigDecimal runningTotalFirst = payouts.get(0).runningTotal();
        BigDecimal runningTotalSecond = payouts.get(1).runningTotal();

        assertThat(runningTotalFirst).isEqualByComparingTo(firstAmount);
        assertThat(runningTotalSecond).isEqualByComparingTo(firstAmount.add(secondAmount));

        assertThat(payouts.get(0).courierId()).isEqualTo(courierId);
        assertThat(payouts.get(1).courierId()).isEqualTo(courierId);
    }
}
