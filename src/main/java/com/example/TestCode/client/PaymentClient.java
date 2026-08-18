package com.example.TestCode.client;

import com.example.TestCode.config.FeignConfig;
import com.example.TestCode.dto.order.PaymentRequest;
import com.example.TestCode.dto.order.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "payment",
        url = "${clients.payment.url}",
        configuration = FeignConfig.class
)
public interface PaymentClient {

    @PostMapping("/api/payment/process")
    PaymentResponse pay(@RequestBody PaymentRequest request);

}