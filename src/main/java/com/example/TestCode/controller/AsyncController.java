package com.example.TestCode.controller;

import com.example.TestCode.service.thread.AsyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/test")
public class AsyncController {

    private final AsyncService asyncService;

    @GetMapping("/async")
    public String testAsync() {

        asyncService.processTask("Task A");

        return "Task submitted";
    }

    @GetMapping("/async/multiple")
    public String testMultipleAsync() {

        for (int i = 1; i <= 20; i++) {
            asyncService.processTask("Task-" + i);
        }

        return "20 tasks submitted";
    }
}
