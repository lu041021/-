package com.monitor.controller;

import com.monitor.model.SystemMetrics;
import com.monitor.service.MetricsCollector;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MetricsController {

    private final MetricsCollector collector;

    public MetricsController(MetricsCollector collector) {
        this.collector = collector;
    }

    @GetMapping("/metrics/current")
    public Map<String, Object> current() {
        SystemMetrics metrics = collector.getCurrent();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("data", metrics);
        return result;
    }

    @GetMapping("/metrics/history")
    public Map<String, Object> history() {
        List<SystemMetrics> history = collector.getHistory();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("data", history);
        result.put("total", history.size());
        return result;
    }
}
