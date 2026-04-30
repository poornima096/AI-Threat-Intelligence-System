



package com.example.demo.service;

import com.example.demo.model.ThreatLog;
import com.example.demo.repository.ThreatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ThreatService {

    @Autowired
    private ThreatRepository repo;

    public String detectPhishing(String url) {
        String lower = url.toLowerCase();
        String result;

        if (lower.contains("login") || lower.contains("verify") || lower.contains("bank")) {
            result = "⚠️ Phishing Detected";
        } else {
            result = "✅ Safe URL";
        }

        ThreatLog log = new ThreatLog();
        log.setInputData(url);
        log.setThreatType("Phishing");
        log.setResult(result);

        repo.save(log);

        return result;
    }

    public String detectMalware(String fileName) {
        String lower = fileName.toLowerCase();
        String result;

        if (lower.endsWith(".exe") || lower.endsWith(".bat") || lower.endsWith(".js")) {
            result = "⚠️ Malware Detected";
        } else if (lower.contains("crack") || lower.contains("virus")) {
            result = "⚠️ Malware Detected";
        } else {
            result = "✅ Safe File";
        }

        ThreatLog log = new ThreatLog();
        log.setInputData(fileName);
        log.setThreatType("Malware");
        log.setResult(result);

        repo.save(log);

        return result;
    }
}