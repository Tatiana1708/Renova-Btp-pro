package com.renova.gestion.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, Object> health() {
        return Map.of("statut", "OK", "application", "RENOVA GESTION PRO", "date", Instant.now().toString());
    }
}
