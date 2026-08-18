package com.example.TestCode.util;

import com.example.TestCode.exception.PaymentRejectedException;
import com.example.TestCode.exception.PaymentServiceUnavailableException;
import feign.Response;
import feign.codec.ErrorDecoder;

public class PaymentErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(
            String methodKey,
            Response response
    ) {

        if (response.status() == 400 ||
                response.status() == 422) {

            return new PaymentRejectedException(
                    "Payment rejected. HTTP status=" +
                            response.status()
            );
        }

        if (response.status() == 500 ||
                response.status() == 502 ||
                response.status() == 503 ||
                response.status() == 504) {

            return new PaymentServiceUnavailableException(
                    "Payment service unavailable. HTTP status=" +
                            response.status()
            );
        }

        return new RuntimeException(
                "Payment request failed. HTTP status=" +
                        response.status()
        );
    }
}
