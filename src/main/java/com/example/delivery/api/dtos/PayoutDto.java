package com.example.delivery.api.dtos;

import com.example.delivery.domain.*;
import com.example.delivery.domain.courier.*;

import java.math.*;
import java.time.*;

public record PayoutDto(PayoutId payoutId, CourierId courierId, BigDecimal amount, LocalDateTime time, BigDecimal runningTotal) {}

