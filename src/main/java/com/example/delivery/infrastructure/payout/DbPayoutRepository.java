package com.example.delivery.infrastructure.payout;

import com.example.delivery.domain.Payout;
import com.example.delivery.domain.PayoutRepository;
import com.example.delivery.infrastructure.courier.jpa.JpaCourierEntity;
import com.example.delivery.infrastructure.payout.jpa.JpaPayoutEntity;
import com.example.delivery.infrastructure.payout.jpa.JpaPayoutRepository;
import org.springframework.stereotype.Repository;

@Repository
public class DbPayoutRepository implements PayoutRepository {


}

