package com.example.TestCode.service.thread;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
public class ThreadService {

    private final ExecutorService executor =
            Executors.newFixedThreadPool(3);

    public void process() {

        for (int i = 1; i <= 10; i++) {

            int taskNumber = i;

            executor.submit(() -> {

                log.info(
                        "Processing task {} on thread {}",
                        taskNumber,
                        Thread.currentThread().getName()
                );

                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                log.info(
                        "Task {} finished",
                        taskNumber
                );
            });
        }
    }
}
