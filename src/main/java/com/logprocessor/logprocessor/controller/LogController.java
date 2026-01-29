package com.logprocessor.logprocessor.controller;

import org.springframework.web.bind.annotation.*;
import com.logprocessor.logprocessor.service.SplunkManager;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

@RestController
@RequestMapping("/logs")
public class LogController {
    private final SplunkManager splunkManager;
    private final ObjectMapper objectMapper;

    public LogController(SplunkManager splunkManager, ObjectMapper objectMapper) {
        this.splunkManager = splunkManager;
        this.objectMapper = objectMapper;
    }

    @PostMapping(value = "/send", consumes = "application/json")
    public String send(
            @RequestBody Map<String, Object> payload) throws Exception {
        String sid = (String) payload.getOrDefault("sid", "unknown");
        String jsonMsg = objectMapper.writeValueAsString(payload);
        return splunkManager.writeLog(sid, jsonMsg);
    }

    // @GetMapping("/find/{sid}")
    // public List<Map<String, String>> find(@PathVariable String sid) throws Exception {
    // return splunkManager.readLogsBySession(sid);
    // }
}