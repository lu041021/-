package com.monitor.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.monitor.model.SystemMetrics;
import com.monitor.model.SystemMetrics.*;
import com.monitor.websocket.MetricsWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.NetworkIF;
import oshi.software.os.OSFileStore;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MetricsCollector {

    private static final Logger log = LoggerFactory.getLogger(MetricsCollector.class);
    private static final int HISTORY_SIZE = 300;
    private static final int TOP_PROCESSES = 10;

    private final SystemInfo systemInfo;
    private final HardwareAbstractionLayer hal;
    private final OperatingSystem os;
    private final ObjectMapper mapper;
    private final MetricsWebSocketHandler wsHandler;

    private final LinkedList<SystemMetrics> history = new LinkedList<>();
    private long[] prevCpuTicks;
    private long prevNetUpload;
    private long prevNetDownload;
    private long prevNetTime;
    private CentralProcessor processor;
    private List<NetworkIF> networks;

    public MetricsCollector(MetricsWebSocketHandler wsHandler) {
        this.wsHandler = wsHandler;
        this.mapper = new ObjectMapper();
        this.systemInfo = new SystemInfo();
        this.hal = systemInfo.getHardware();
        this.os = systemInfo.getOperatingSystem();
        this.processor = hal.getProcessor();
        this.networks = hal.getNetworkIFs();
        this.prevCpuTicks = processor.getSystemCpuLoadTicks();
        this.prevNetTime = System.currentTimeMillis();
        initNetBytes();
    }

    private void initNetBytes() {
        networks = hal.getNetworkIFs();
        prevNetUpload = 0;
        prevNetDownload = 0;
        for (NetworkIF net : networks) {
            net.updateAttributes();
            prevNetUpload += net.getBytesSent();
            prevNetDownload += net.getBytesRecv();
        }
    }

    @Scheduled(fixedRate = 2000)
    public void collect() {
        try {
            SystemMetrics metrics = new SystemMetrics();
            metrics.setTimestamp(System.currentTimeMillis());
            metrics.setCpu(collectCpu());
            metrics.setMemory(collectMemory());
            metrics.setNetwork(collectNetwork());
            metrics.setDisks(collectDisks());
            metrics.setProcesses(collectProcesses());

            synchronized (history) {
                history.addLast(metrics);
                if (history.size() > HISTORY_SIZE) {
                    history.removeFirst();
                }
            }

            String json = mapper.writeValueAsString(metrics);
            wsHandler.broadcast(json);
        } catch (Exception e) {
            log.error("Failed to collect metrics: {}", e.getMessage());
        }
    }

    private CpuInfo collectCpu() {
        CpuInfo cpu = new CpuInfo();
        try {
            double usage = processor.getSystemCpuLoadBetweenTicks(prevCpuTicks);
            prevCpuTicks = processor.getSystemCpuLoadTicks();
            cpu.setUsage(Math.max(0, Math.min(100, usage * 100)));
            cpu.setCores(processor.getLogicalProcessorCount());
            cpu.setModel(processor.getProcessorIdentifier().getName());
        } catch (Exception e) {
            cpu.setUsage(0);
            cpu.setCores(1);
            cpu.setModel("Unknown");
        }
        return cpu;
    }

    private MemoryInfo collectMemory() {
        MemoryInfo mem = new MemoryInfo();
        try {
            GlobalMemory memory = hal.getMemory();
            long total = memory.getTotal();
            long available = memory.getAvailable();
            long used = total - available;
            mem.setTotal(total);
            mem.setUsed(used);
            mem.setAvailable(available);
            mem.setUsage(total > 0 ? (used * 100.0 / total) : 0);
        } catch (Exception e) {
            mem.setTotal(0);
            mem.setUsed(0);
            mem.setAvailable(0);
            mem.setUsage(0);
        }
        return mem;
    }

    private NetworkInfo collectNetwork() {
        NetworkInfo net = new NetworkInfo();
        try {
            networks = hal.getNetworkIFs();
            long now = System.currentTimeMillis();
            long totalUp = 0, totalDown = 0;
            for (NetworkIF nif : networks) {
                nif.updateAttributes();
                totalUp += nif.getBytesSent();
                totalDown += nif.getBytesRecv();
            }
            double elapsed = (now - prevNetTime) / 1000.0;
            if (elapsed > 0 && prevNetUpload > 0) {
                net.setUploadSpeed((totalUp - prevNetUpload) / elapsed);
                net.setDownloadSpeed((totalDown - prevNetDownload) / elapsed);
            }
            net.setUploadBytes(totalUp);
            net.setDownloadBytes(totalDown);
            prevNetUpload = totalUp;
            prevNetDownload = totalDown;
            prevNetTime = now;
        } catch (Exception e) {
            net.setUploadSpeed(0);
            net.setDownloadSpeed(0);
        }
        return net;
    }

    private List<DiskInfo> collectDisks() {
        List<DiskInfo> disks = new ArrayList<>();
        try {
            for (OSFileStore fs : os.getFileSystem().getFileStores()) {
                DiskInfo disk = new DiskInfo();
                disk.setMount(fs.getMount());
                disk.setTotal(fs.getTotalSpace());
                disk.setUsed(fs.getTotalSpace() - fs.getUsableSpace());
                disk.setUsage(fs.getTotalSpace() > 0
                        ? ((fs.getTotalSpace() - fs.getUsableSpace()) * 100.0 / fs.getTotalSpace())
                        : 0);
                disks.add(disk);
            }
        } catch (Exception e) {
            // disk info unavailable
        }
        return disks;
    }

    private List<ProcessInfo> collectProcesses() {
        List<ProcessInfo> processes = new ArrayList<>();
        try {
            List<OSProcess> procs = os.getProcesses(p -> true, OperatingSystem.ProcessSorting.CPU_DESC, TOP_PROCESSES);
            for (OSProcess p : procs) {
                ProcessInfo pi = new ProcessInfo();
                pi.setPid(p.getProcessID());
                pi.setName(p.getName());
                pi.setCpuUsage(Math.min(100, 100.0 * p.getProcessCpuLoadCumulative()));
                pi.setMemoryBytes(p.getResidentSetSize());
                pi.setState(p.getState().name());
                processes.add(pi);
            }
        } catch (Exception e) {
            // process list unavailable
        }
        return processes;
    }

    public List<SystemMetrics> getHistory() {
        synchronized (history) {
            return new ArrayList<>(history);
        }
    }

    public SystemMetrics getCurrent() {
        synchronized (history) {
            return history.isEmpty() ? null : history.getLast();
        }
    }
}
