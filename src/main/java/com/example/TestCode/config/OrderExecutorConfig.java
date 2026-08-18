package com.example.TestCode.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class OrderExecutorConfig {

    @Bean(name = "orderPaymentExecutor")
    public ThreadPoolTaskExecutor orderPaymentExecutor() {

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(10);

        executor.setThreadNamePrefix("order-payment-");

        executor.initialize();

        return executor;
    }
}