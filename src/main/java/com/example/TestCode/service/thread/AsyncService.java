package com.example.TestCode.service.thread;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AsyncService {

    @Async("taskExecutor")
    public void processTask(String taskName) {

        log.info(
                "START task={} thread={}",
                taskName,
                Thread.currentThread().getName()
        );

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info(
                "END task={} thread={}",
                taskName,
                Thread.currentThread().getName()
        );
    }
}
