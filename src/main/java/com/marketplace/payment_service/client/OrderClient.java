package com.marketplace.payment_service.client;

import com.marketplace.payment_service.integration.OrderInfo;
import com.marketplace.payment_service.integration.OrderStatusUpdate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/** Client OpenFeign vers order-service. */
@FeignClient(name = "order-service")
public interface OrderClient {

    @GetMapping("/api/orders/{id}")
    OrderInfo getOrder(@PathVariable("id") Long id);

    @PutMapping("/api/orders/{id}/status")
    void updateStatus(@PathVariable("id") Long id, @RequestBody OrderStatusUpdate body);
}