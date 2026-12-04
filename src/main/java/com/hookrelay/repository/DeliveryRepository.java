package com.hookrelay.repository;

import com.hookrelay.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DeliveryRepository extends JpaRepository<Delivery, UUID> {

    List<Delivery> findByEvent_EventId(UUID eventId);

    List<Delivery> findByEndpoint_EndpointId(UUID endpointId);

    List<Delivery> findByStatus(Delivery.DeliveryStatus status);
}