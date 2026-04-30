package com.example.demo.repository;

import com.example.demo.model.NetworkLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NetworkRepository extends JpaRepository<NetworkLog, Long> {
}