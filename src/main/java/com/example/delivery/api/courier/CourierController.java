package com.example.delivery.api.courier;

import com.example.delivery.api.dtos.PayoutDto;
import com.example.delivery.application.CourierService;
import com.example.delivery.domain.courier.Courier;
import com.example.delivery.domain.courier.CourierId;
import com.example.delivery.domain.order.OrderId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/couriers")
public class CourierController {

    private final CourierService courierService;

    public CourierController(CourierService courierService) {
        this.courierService = courierService;
    }

    @GetMapping("/{courierId}/completed-deliveries")
    public List<PayoutDto> getCompletedDeliveries(@PathVariable String courierId) {
        return courierService.getCompletedDeliveries(new CourierId(UUID.fromString(courierId)));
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

    @PostMapping("/{courierId}/pickup")
    public ResponseEntity<Courier> pickUpOrder(@PathVariable("courierId") UUID courierId) {
        Courier courier = courierService.pickUpOrder(new CourierId(courierId));
        return ResponseEntity.ok(courier);
    }

    @PostMapping("/{courierId}/deliver")
    public ResponseEntity<Courier> completeDelivery(@PathVariable("courierId") UUID courierId) {
        Courier courier = courierService.completeDelivery(new CourierId(courierId));
        return ResponseEntity.ok(courier);
    }

    @PostMapping("/{courierId}/cancel")
    public ResponseEntity<Courier> cancelAssignedOrder(@PathVariable("courierId") UUID courierId) {
        Courier courier = courierService.cancelAssignedOrder(new CourierId(courierId));
        return ResponseEntity.ok(courier);
    }
}
