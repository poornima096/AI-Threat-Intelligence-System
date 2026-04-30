package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import com.example.demo.service.PacketCaptureService;


@SpringBootApplication
@EnableScheduling   // 🔥 ADD THIS
public class DemoApplication {
	@Bean
	CommandLineRunner run(PacketCaptureService service) {
	    return args -> {
	        new Thread(service::startCapture).start();
	    };
	}
    public static void main(String[] args) {
    	
        SpringApplication.run(DemoApplication.class, args);
        
    }
}