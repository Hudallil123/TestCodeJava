package com.example.TestCode.config;

import com.example.TestCode.exception.PaymentRejectedException;
import com.example.TestCode.exception.PaymentServiceUnavailableException;
import com.example.TestCode.util.PaymentErrorDecoder;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    public ErrorDecoder errorDecoder() {
        return new PaymentErrorDecoder();
    }

    @Bean
    public ErrorDecoder paymentErrorDecoder() {

        return (methodKey, response) -> {

            int status = response.status();

            if (status >= 400 && status < 500) {

                return new PaymentRejectedException(
                        "Payment rejected. HTTP status=" + status
                );
            }

            if (status >= 500) {

                return new PaymentServiceUnavailableException(
                        "Payment service error. HTTP status=" + status
                );
            }

            return new ErrorDecoder.Default()
                    .decode(methodKey, response);
        };
    }
}
