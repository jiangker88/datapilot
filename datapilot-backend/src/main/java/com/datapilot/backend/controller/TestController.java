package com.datapilot.backend.controller;

import com.datapilot.backend.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/hello")
    public Result<Map<String, String>> hello() {
        return Result.success(Map.of("message", "Hello from DataPilot Backend with JDK 21!"));
    }
}