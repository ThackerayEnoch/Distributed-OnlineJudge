package com.doj.controller;

import com.alibaba.fastjson2.JSONObject;
import com.doj.service.StatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 判题状态Controller
 * @author ThackerayEnoch
 * @since 2025/1/3 20:24
 */
@RestController
@RequestMapping()
@RequiredArgsConstructor
public class StatusController {
    private final StatusService statusService;

    @GetMapping("/status")
    List<JSONObject> getAllStatus(@RequestParam int currentPage) {
        return statusService.getAllStatus(currentPage, 30);
    }

    @GetMapping("/status/count")
    JSONObject getStatusCount() {
        return statusService.getStatusCount();
    }
}
