package com.finpilot.common;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    @GetMapping("/api/health")
    ApiResponse<Map<String, String>> health() {
        return ApiResponse.ok(Map.of("status", "ok", "service", "finpilot-api"));
    }
}
