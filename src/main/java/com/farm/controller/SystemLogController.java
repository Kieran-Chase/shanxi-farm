package com.farm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.annotation.Log;
import com.farm.entity.SystemLog;
import com.farm.service.SystemLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/log")
public class SystemLogController {

    @Autowired
    private SystemLogService systemLogService;

    @GetMapping("/page")
    public Map<String, Object> getLogPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime
    ) {
        Page<SystemLog> logPage = systemLogService.getLogPage(page, size, module, username, startTime, endTime);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", logPage.getRecords());
        result.put("total", logPage.getTotal());
        return result;
    }

    @GetMapping("/modules")
    public Map<String, Object> getModules() {
        List<String> modules = systemLogService.getModules();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", modules);
        return result;
    }

    @DeleteMapping("/{id}")
    @Log(module = "系统日志", operation = "删除日志")
    public Map<String, Object> deleteLog(@PathVariable Long id) {
        systemLogService.deleteLog(id);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "删除成功");
        return result;
    }

    @DeleteMapping("/clear")
    @Log(module = "系统日志", operation = "清空日志")
    public Map<String, Object> clearLogs(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime before
    ) {
        systemLogService.clearLogs(before);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "清空成功");
        return result;
    }
}
