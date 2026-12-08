package org.example.worktable.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatusController {

    @GetMapping("/teste")
    public String teste() {
        return "Spring Boot funcionando!";
    }

    @GetMapping("/api/status")
    public Map<String, String> status() {
        return Map.of(
                "aplicacao", "WorkTable",
                "status", "UP");
    }
}
