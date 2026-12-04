package com.hookrelay.repository;

import com.hookrelay.entity.DeliveryAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeliveryAttemptRepository
        extends JpaRepository<DeliveryAttempt, UUID> {

    List<DeliveryAttempt> findByDelivery_DeliveryIdOrderByAttemptNumberAsc(
            UUID deliveryId
    );

    Optional<DeliveryAttempt> findByDelivery_DeliveryIdAndAttemptNumber(
            UUID deliveryId,
            Integer attemptNumber
    );
}