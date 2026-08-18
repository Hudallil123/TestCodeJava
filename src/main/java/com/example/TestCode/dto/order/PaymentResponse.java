package com.example.TestCode.dto.order;

import com.example.TestCode.constant.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long orderId;

    private PaymentStatus status;

    private String transactionId;

    private String message;
}
