package com.monitor.model;

import java.util.List;

public class SystemMetrics {

    private long timestamp;
    private CpuInfo cpu;
    private MemoryInfo memory;
    private NetworkInfo network;
    private List<DiskInfo> disks;
    private List<ProcessInfo> processes;

    public SystemMetrics() {}

    public SystemMetrics(long timestamp, CpuInfo cpu, MemoryInfo memory,
                         NetworkInfo network, List<DiskInfo> disks,
                         List<ProcessInfo> processes) {
        this.timestamp = timestamp;
        this.cpu = cpu;
        this.memory = memory;
        this.network = network;
        this.disks = disks;
        this.processes = processes;
    }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public CpuInfo getCpu() { return cpu; }
    public void setCpu(CpuInfo cpu) { this.cpu = cpu; }

    public MemoryInfo getMemory() { return memory; }
    public void setMemory(MemoryInfo memory) { this.memory = memory; }

    public NetworkInfo getNetwork() { return network; }
    public void setNetwork(NetworkInfo network) { this.network = network; }

    public List<DiskInfo> getDisks() { return disks; }
    public void setDisks(List<DiskInfo> disks) { this.disks = disks; }

    public List<ProcessInfo> getProcesses() { return processes; }
    public void setProcesses(List<ProcessInfo> processes) { this.processes = processes; }

    public static class CpuInfo {
        private double usage;       // 0-100
        private int cores;
        private String model;

        public double getUsage() { return usage; }
        public void setUsage(double usage) { this.usage = usage; }

        public int getCores() { return cores; }
        public void setCores(int cores) { this.cores = cores; }

        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
    }

    public static class MemoryInfo {
        private long total;      // bytes
        private long used;       // bytes
        private long available;  // bytes
        private double usage;    // 0-100

        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }

        public long getUsed() { return used; }
        public void setUsed(long used) { this.used = used; }

        public long getAvailable() { return available; }
        public void setAvailable(long available) { this.available = available; }

        public double getUsage() { return usage; }
        public void setUsage(double usage) { this.usage = usage; }
    }

    public static class NetworkInfo {
        private long uploadBytes;
        private long downloadBytes;
        private double uploadSpeed;    // bytes/s
        private double downloadSpeed;  // bytes/s

        public long getUploadBytes() { return uploadBytes; }
        public void setUploadBytes(long uploadBytes) { this.uploadBytes = uploadBytes; }

        public long getDownloadBytes() { return downloadBytes; }
        public void setDownloadBytes(long downloadBytes) { this.downloadBytes = downloadBytes; }

        public double getUploadSpeed() { return uploadSpeed; }
        public void setUploadSpeed(double uploadSpeed) { this.uploadSpeed = uploadSpeed; }

        public double getDownloadSpeed() { return downloadSpeed; }
        public void setDownloadSpeed(double downloadSpeed) { this.downloadSpeed = downloadSpeed; }
    }

    public static class DiskInfo {
        private String mount;
        private long total;
        private long used;
        private double usage;  // 0-100

        public String getMount() { return mount; }
        public void setMount(String mount) { this.mount = mount; }

        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }

        public long getUsed() { return used; }
        public void setUsed(long used) { this.used = used; }

        public double getUsage() { return usage; }
        public void setUsage(double usage) { this.usage = usage; }
    }

    public static class ProcessInfo {
        private int pid;
        private String name;
        private double cpuUsage;
        private long memoryBytes;
        private String state;

        public int getPid() { return pid; }
        public void setPid(int pid) { this.pid = pid; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public double getCpuUsage() { return cpuUsage; }
        public void setCpuUsage(double cpuUsage) { this.cpuUsage = cpuUsage; }

        public long getMemoryBytes() { return memoryBytes; }
        public void setMemoryBytes(long memoryBytes) { this.memoryBytes = memoryBytes; }

        public String getState() { return state; }
        public void setState(String state) { this.state = state; }
    }
}
