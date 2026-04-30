package com.example.demo.service;

import com.example.demo.model.NetworkLog;
import com.example.demo.repository.NetworkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NetworkService {

    @Autowired
    private NetworkRepository repo;

    // Track requests per IP
    private Map<String, List<Long>> requestMap = new ConcurrentHashMap<>();

    private static final int REQUEST_LIMIT = 5; // max 5 requests
    private static final long TIME_WINDOW = 10000; // 10 seconds

    public String analyzeIP(String ip) {
    	

    	    String result;

    	    if (ip.startsWith("192.168") || ip.startsWith("10.") || ip.startsWith("127.")) {
    	        result = "Safe Network (Local)";
    	    } 
    	    else if (ip.equals("0:0:0:0:0:0:0:1")) {
    	        result = "Safe Network (Localhost IPv6)";
    	    } 
    	    else {
    	        result = "⚠ Suspicious External Traffic";
    	    }

    	    // 👉 ADD THIS LINE
    	    String country = getCountry(ip);

    	    // 👉 UPDATE RESULT
    	    result = result + " | Country: " + country;

    	    NetworkLog log = new NetworkLog();
    	    log.setIpAddress(ip);
    	    log.setStatus(result);

    	    repo.save(log);

    	    return result;
    	}
    
    
    public String getCountry(String ip) {
        try {
            // Fake mapping (simple demo)
            if (ip.startsWith("192.") || ip.startsWith("10.")) return "Local Network";
            if (ip.startsWith("8.")) return "USA";
            if (ip.startsWith("1.")) return "Australia";
            if (ip.startsWith("91.")) return "Europe";
            return "Unknown Country";
        } catch (Exception e) {
            return "Unknown";
        }
    }
}