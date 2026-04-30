package com.example.demo.service;

import org.pcap4j.core.*;
import org.pcap4j.packet.IpPacket;
import org.pcap4j.packet.Packet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.example.demo.model.NetworkLog;
import com.example.demo.repository.NetworkRepository;

import java.net.InetAddress;
import java.util.*;

@Service
public class PacketCaptureService {

    @Autowired
    private NetworkRepository repo;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private Map<String, List<Long>> requestTimes = new HashMap<>();
    private Map<String, Integer> burstCounter = new HashMap<>();

    private List<String> trustedDomains = Arrays.asList(
            "google", "youtube", "facebook", "amazon",
            "microsoft", "cloudflare", "akamai", "1e100"
    );

    private Set<String> blacklistedIps = new HashSet<>(Arrays.asList(
            "185.234.219.12",
            "45.67.89.10"
    ));

    public void startCapture() {
        try {
            List<PcapNetworkInterface> devices = Pcaps.findAllDevs();

            if (devices == null || devices.isEmpty()) {
                System.out.println("No devices found");
                return;
            }

            PcapNetworkInterface nif = devices.get(3);

            PcapHandle handle = nif.openLive(
                    65536,
                    PcapNetworkInterface.PromiscuousMode.PROMISCUOUS,
                    10
            );

            handle.loop(-1, new PacketListener() {
                @Override
                public void gotPacket(Packet packet) {
                    processPacket(packet);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processPacket(Packet packet) {

        if (packet.contains(IpPacket.class)) {

            IpPacket ipPacket = packet.get(IpPacket.class);

            String srcIp = ipPacket.getHeader().getSrcAddr().getHostAddress();
            String destIp = ipPacket.getHeader().getDstAddr().getHostAddress();

            String result = analyzeTraffic(srcIp, destIp);

            NetworkLog log = new NetworkLog();
            log.setIpAddress(srcIp);
            log.setStatus(result);
            repo.save(log);

            // 🔥 REAL-TIME SEND TO UI
            messagingTemplate.convertAndSend("/topic/traffic", log);
        }
    }

    private String analyzeTraffic(String srcIp, String destIp) {

        long now = System.currentTimeMillis();

        if (isLocalIp(srcIp)) {
            return "Safe Local Network";
        }

        if (blacklistedIps.contains(srcIp)) {
            return "Malicious IP";
        }

        requestTimes.putIfAbsent(srcIp, new ArrayList<>());
        requestTimes.get(srcIp).add(now);
        requestTimes.get(srcIp).removeIf(time -> now - time > 1000);

        int count = requestTimes.get(srcIp).size();

        if (count > 200) {
            burstCounter.put(srcIp, burstCounter.getOrDefault(srcIp, 0) + 1);

            if (burstCounter.get(srcIp) > 3) {
                return "DoS Attack";
            }
        } else {
            burstCounter.put(srcIp, 0);
        }

        try {
            InetAddress addr = InetAddress.getByName(srcIp);
            String host = addr.getHostName().toLowerCase();

            for (String t : trustedDomains) {
                if (host.contains(t)) {
                    return "Trusted Traffic";
                }
            }

            return "Unknown External Traffic";

        } catch (Exception e) {
            return "External Traffic";
        }
    }

    private boolean isLocalIp(String ip) {
        return ip.startsWith("192.168") ||
               ip.startsWith("10.") ||
               ip.startsWith("172.");
    }
}