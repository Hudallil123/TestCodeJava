package com.example.TestCode.controller;

import com.example.TestCode.service.thread.ThreadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/test")
public class ThreadController {

    private final ThreadService threadService;

    @GetMapping("/thread")
    public String testThread() {

        log.info("Main thread: {}",
                Thread.currentThread().getName());

        Thread thread = new Thread(() -> {

            log.info("New thread: {}",
                    Thread.currentThread().getName());

            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            log.info("New thread finished");

        });

        thread.start();

        log.info("Main thread finished");

        return "Thread test started";
    }

    @GetMapping("/executor")
    public String testExecutor() {

        threadService.process();

        return "Tasks submitted";
    }
}