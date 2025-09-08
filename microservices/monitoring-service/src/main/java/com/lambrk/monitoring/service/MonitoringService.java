package com.lambrk.monitoring.service;

import com.lambrk.monitoring.model.LogEntry;
import com.lambrk.monitoring.model.ServiceStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MonitoringService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private final WebClient webClient;
    private final Map<String, ServiceStatus> serviceStatuses = new ConcurrentHashMap<>();
    private final Map<String, Long> lastLogPosition = new ConcurrentHashMap<>();

    // Define services to monitor
    private final Map<String, String> services = Map.of(
        "eureka-server", "http://localhost:8761",
        "api-gateway", "http://localhost:8080",
        "user-service", "http://localhost:8081",
        "post-service", "http://localhost:8082",
        "chat-service", "http://localhost:8083",
        "feed-service", "http://localhost:8084"
    );

    public MonitoringService() {
        this.webClient = WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                .build();
    }

    @Scheduled(fixedRate = 5000) // Check every 5 seconds
    public void checkServiceHealth() {
        services.forEach((serviceName, baseUrl) -> {
            checkServiceStatus(serviceName, baseUrl + "/actuator/health");
        });
    }

    @Scheduled(fixedRate = 2000) // Check logs every 2 seconds
    public void streamLogs() {
        File logsDir = new File("logs");
        if (logsDir.exists() && logsDir.isDirectory()) {
            File[] logFiles = logsDir.listFiles((dir, name) -> name.endsWith(".log"));
            if (logFiles != null) {
                for (File logFile : logFiles) {
                    String serviceName = logFile.getName().replace(".log", "");
                    readAndStreamLogs(serviceName, logFile);
                }
            }
        }
    }

    private void checkServiceStatus(String serviceName, String healthUrl) {
        long startTime = System.currentTimeMillis();
        
        webClient.get()
                .uri(healthUrl)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(5))
                .subscribe(
                    response -> {
                        long responseTime = System.currentTimeMillis() - startTime;
                        ServiceStatus status = new ServiceStatus(serviceName, "UP", responseTime, healthUrl);
                        updateServiceStatus(status);
                    },
                    error -> {
                        long responseTime = System.currentTimeMillis() - startTime;
                        ServiceStatus status = new ServiceStatus(serviceName, "DOWN", responseTime, healthUrl);
                        updateServiceStatus(status);
                    }
                );
    }

    private void updateServiceStatus(ServiceStatus status) {
        serviceStatuses.put(status.getServiceName(), status);
        messagingTemplate.convertAndSend("/topic/service-status", status);
    }

    private void readAndStreamLogs(String serviceName, File logFile) {
        try {
            long currentPosition = lastLogPosition.getOrDefault(serviceName, 0L);
            
            try (BufferedReader reader = new BufferedReader(new FileReader(logFile))) {
                // Skip to last position
                reader.skip(currentPosition);
                
                String line;
                long newPosition = currentPosition;
                
                while ((line = reader.readLine()) != null) {
                    LogEntry logEntry = parseLogLine(serviceName, line);
                    if (logEntry != null) {
                        messagingTemplate.convertAndSend("/topic/logs", logEntry);
                    }
                    newPosition += line.length() + 1; // +1 for newline
                }
                
                lastLogPosition.put(serviceName, newPosition);
            }
        } catch (IOException e) {
            // Log parsing error
        }
    }

    private LogEntry parseLogLine(String serviceName, String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        LogEntry entry = new LogEntry();
        entry.setServiceName(serviceName);
        entry.setTimestamp(System.currentTimeMillis());
        entry.setMessage(line);

        // Parse log level
        if (line.contains("ERROR")) {
            entry.setLevel("ERROR");
        } else if (line.contains("WARN")) {
            entry.setLevel("WARN");
        } else if (line.contains("INFO")) {
            entry.setLevel("INFO");
        } else if (line.contains("DEBUG")) {
            entry.setLevel("DEBUG");
        } else {
            entry.setLevel("INFO");
        }

        // Parse HTTP requests
        if (line.contains("HTTP") || line.contains("GET") || line.contains("POST")) {
            parseHttpRequest(entry, line);
        }

        return entry;
    }

    private void parseHttpRequest(LogEntry entry, String line) {
        // Simple parsing - you can make this more sophisticated
        if (line.contains("GET ")) {
            entry.setMethod("GET");
        } else if (line.contains("POST ")) {
            entry.setMethod("POST");
        } else if (line.contains("PUT ")) {
            entry.setMethod("PUT");
        } else if (line.contains("DELETE ")) {
            entry.setMethod("DELETE");
        }
    }

    public Collection<ServiceStatus> getAllServiceStatuses() {
        return serviceStatuses.values();
    }
}