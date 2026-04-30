package com.example.demo.controller;

import com.example.demo.model.NetworkLog;
import com.example.demo.repository.NetworkRepository;
import com.example.demo.service.NetworkService;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/network")
public class NetworkController {

    @Autowired
    private NetworkService service;

    // 👉 ADD THIS
    @Autowired
    private NetworkRepository repo;

    @GetMapping("/check")
    public String check(HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        return service.analyzeIP(ip);
    }

    // 👉 ADD THIS METHOD HERE
    @GetMapping("/logs")
    public List<NetworkLog> getLogs() {
        return repo.findAll();
    }
}