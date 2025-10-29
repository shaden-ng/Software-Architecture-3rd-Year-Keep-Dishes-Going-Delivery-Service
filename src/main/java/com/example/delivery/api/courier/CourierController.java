package com.example.delivery.api.courier;

import com.example.delivery.application.CourierService;
import com.example.delivery.domain.courier.Courier;
import com.example.delivery.domain.courier.CourierId;
import com.example.delivery.domain.order.OrderId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/couriers")
public class CourierController {

    private final CourierService courierService;

    public CourierController(CourierService courierService) {
        this.courierService = courierService;
    }

    @PostMapping("/{courierId}/assign/{orderId}")
    public ResponseEntity<Courier> selfAssignOrder(
            @PathVariable("courierId") UUID courierId,
            @PathVariable("orderId") UUID orderId) {

        Courier courier = courierService.selfAssignOrder(
                new CourierId(courierId),
                new OrderId(orderId)
        );
        return ResponseEntity.ok(courier);
    }


    @PostMapping("/{courierId}/clear-order")
    public ResponseEntity<Courier> clearActiveOrder(@PathVariable("courierId") UUID courierId) {
        Courier courier = courierService.clearActiveOrder(new CourierId(courierId));
        return ResponseEntity.ok(courier);
    }
}

