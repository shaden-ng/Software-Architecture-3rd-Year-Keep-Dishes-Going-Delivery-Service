package com.example.delivery.api.courier;

import com.example.delivery.api.dtos.CourierDto;
import com.example.delivery.application.OrderService;
import com.example.delivery.domain.courier.Courier;
import com.example.delivery.domain.courier.CourierId;
import com.example.delivery.domain.order.OrderId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    private CourierDto toDto(Courier courier) {
        return new CourierDto(
                courier.getId().id(),
                courier.getName(),
                courier.getActiveOrder() != null ? courier.getActiveOrder().getId() : null
        );
    }

    @PostMapping("/{courierId}/assign/{orderId}")
    public ResponseEntity<CourierDto> selfAssignOrder(
            @PathVariable UUID courierId,
            @PathVariable UUID orderId) {
        Courier courier = orderService.selfAssignOrder(
                new CourierId(courierId),
                new OrderId(orderId)
        );
        return ResponseEntity.ok(toDto(courier));
    }

    @PostMapping("/{courierId}/pickup")
    public ResponseEntity<CourierDto> pickUpOrder(@PathVariable UUID courierId) {
        Courier courier = orderService.pickUpOrder(new CourierId(courierId));
        return ResponseEntity.ok(toDto(courier));
    }

    @PostMapping("/{courierId}/deliver")
    public ResponseEntity<CourierDto> completeDelivery(@PathVariable UUID courierId) {
        Courier courier = orderService.completeDelivery(new CourierId(courierId));
        return ResponseEntity.ok(toDto(courier));
    }

    @PostMapping("/{courierId}/cancel")
    public ResponseEntity<CourierDto> cancelAssignedOrder(@PathVariable UUID courierId) {
        Courier courier = orderService.cancelAssignedOrder(new CourierId(courierId));
        return ResponseEntity.ok(toDto(courier));
    }
}
