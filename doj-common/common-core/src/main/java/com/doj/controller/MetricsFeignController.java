package com.doj.controller;

import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/28 16:06
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class MetricsFeignController {

    private final SystemInfo systemInfo;

    @GetMapping("/metrics/system")
    public ResponseEntity<JSONObject> metrics() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("cpu", getCurrentCpuUsage());
        jsonObject.put("mem", getCurrentMemoryUsed());
        jsonObject.put("uptime", getProcessUptime());
        return ResponseEntity.ok(jsonObject);
    }

    private int getCurrentCpuUsage() {
        CentralProcessor cpu = systemInfo.getHardware().getProcessor();
        double usage = cpu.getSystemCpuLoad(1000) * 100;
        return (int) usage;
    }

    private int getCurrentMemoryUsed() {
        GlobalMemory memory = systemInfo.getHardware().getMemory();
        return 100 - (int) (memory.getAvailable() * 100.0 / memory.getTotal());
    }

    public static long getProcessUptime() {
        SystemInfo systemInfo = new SystemInfo();
        OperatingSystem os = systemInfo.getOperatingSystem();
        int pid = os.getProcessId();
        OSProcess currentProcess = os.getProcess(pid);
        long startTime = currentProcess.getStartTime();
        return (System.currentTimeMillis() - startTime) / 1000;
    }
}
