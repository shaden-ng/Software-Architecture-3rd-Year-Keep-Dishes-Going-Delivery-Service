package com.example.delivery.application;

import com.example.delivery.api.dtos.PayoutDto;
import com.example.delivery.domain.courier.Courier;
import com.example.delivery.domain.courier.CourierId;
import com.example.delivery.domain.courier.CourierRepository;
import com.example.delivery.domain.Payout;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class PayoutService {

    private final CourierRepository courierRepository;

    public PayoutService(CourierRepository courierRepository) {
        this.courierRepository = courierRepository;
    }

    public List<PayoutDto> getCompletedDeliveries(CourierId courierId) {
        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new IllegalArgumentException("Courier not found: " + courierId));

        List<PayoutDto> result = new ArrayList<>();
        BigDecimal runningTotal = BigDecimal.ZERO;

        for (Payout payout : courier.getPayoutHistory()) {
            runningTotal = runningTotal.add(payout.getAmount());
            result.add(new PayoutDto(
                    payout.getPayoutId(),
                    payout.getCourier().getId(),
                    payout.getAmount(),
                    payout.getPayoutTime(),
                    runningTotal
            ));
        }
        return result;
    }
}

