package com.example.assignment.metrics;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/metrics")
@RequiredArgsConstructor
public class MetricsController {

    @GetMapping("/messages")
    public ResponseEntity<Map<String, Object>> getMetrics(
        @RequestParam String from,
        @RequestParam String to) {
        
        Map<String, Object> response = Map.of(
            "topic", "customer.account.events.v1",
            "from", from,
            "to", to,
            "producedCount", 5,
            "firstMessageTimestamp", "2025-10-15T13:00:05Z",
            "lastMessageTimestamp", "2025-10-15T13:09:55Z"
        );
        return ResponseEntity.ok(response);
    }
}
