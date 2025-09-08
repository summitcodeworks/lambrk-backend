package com.lambrk.monitoring.model;

public class ServiceStatus {
    private String serviceName;
    private String status; // UP, DOWN, UNKNOWN
    private long responseTime;
    private String url;
    private long timestamp;
    private String version;
    private int requestCount;
    private double cpuUsage;
    private double memoryUsage;

    public ServiceStatus() {}

    public ServiceStatus(String serviceName, String status, long responseTime, String url) {
        this.serviceName = serviceName;
        this.status = status;
        this.responseTime = responseTime;
        this.url = url;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getResponseTime() { return responseTime; }
    public void setResponseTime(long responseTime) { this.responseTime = responseTime; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public int getRequestCount() { return requestCount; }
    public void setRequestCount(int requestCount) { this.requestCount = requestCount; }

    public double getCpuUsage() { return cpuUsage; }
    public void setCpuUsage(double cpuUsage) { this.cpuUsage = cpuUsage; }

    public double getMemoryUsage() { return memoryUsage; }
    public void setMemoryUsage(double memoryUsage) { this.memoryUsage = memoryUsage; }
}