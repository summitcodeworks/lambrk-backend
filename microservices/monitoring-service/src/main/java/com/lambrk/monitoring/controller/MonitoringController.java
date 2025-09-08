package com.lambrk.monitoring.controller;

import com.lambrk.monitoring.model.ServiceStatus;
import com.lambrk.monitoring.service.MonitoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Collection;

@Controller
public class MonitoringController {

    @Autowired
    private MonitoringService monitoringService;

    @GetMapping("/")
    public String dashboard() {
        return "redirect:/dashboard.html";
    }

    @GetMapping("/api/services/status")
    @ResponseBody
    public ResponseEntity<Collection<ServiceStatus>> getServiceStatuses() {
        return ResponseEntity.ok(monitoringService.getAllServiceStatuses());
    }
}