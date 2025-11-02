package com.example.delivery.api.courier;

import com.example.delivery.api.dtos.PayoutDto;
import com.example.delivery.application.PayoutService;
import com.example.delivery.domain.courier.CourierId;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payouts")
public class PayoutController {

    private final PayoutService payoutService;

    public PayoutController(PayoutService payoutService) {
        this.payoutService = payoutService;
    }

    @GetMapping("/{courierId}/completed")
    public List<PayoutDto> getCompletedDeliveries(@PathVariable UUID courierId) {
        return payoutService.getCompletedDeliveries(new CourierId(courierId));
    }
}
