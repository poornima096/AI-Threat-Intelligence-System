package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.demo.repository.NetworkRepository;
import com.example.demo.repository.ThreatRepository;
import com.example.demo.service.ThreatService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class ThreatController {

    @Autowired
    private ThreatService service;

    @Autowired
    private NetworkRepository networkRepo;

    @Autowired
    private ThreatRepository threatRepo;

    // 🔎 PHISHING
 
    
    
    @PostMapping("/phishing")
    public String phishing(@RequestBody String url) {
        return service.detectPhishing(url.trim());
    }

    @PostMapping("/malware")
    public String malware(@RequestBody String input) {
        return service.detectMalware(input.trim());
    }

    // 🌐 DASHBOARD DATA
    @GetMapping("/all-logs")
    public Map<String, Object> getAllLogs() {

        Map<String, Object> data = new HashMap<>();

        data.put("networkLogs", networkRepo.findAll());
        data.put("threatLogs", threatRepo.findAll());

        return data;
    }
}