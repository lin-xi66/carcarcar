package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.dto.SystemConfigDTO;
import com.carrental.backend.service.ManagerSystemService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager/system")
@CrossOrigin(origins = "*")
public class ManagerSystemController {

    private final ManagerSystemService systemService;

    public ManagerSystemController(ManagerSystemService systemService) {
        this.systemService = systemService;
    }

    @GetMapping("/config")
    public ApiResponse<SystemConfigDTO> getSystemConfig() {
        return ApiResponse.success(systemService.getSystemConfig());
    }

    @PutMapping("/config")
    public ApiResponse<String> updateSystemConfig(@RequestBody SystemConfigDTO config) {
        systemService.updateSystemConfig(config);
        return ApiResponse.success("系统配置更新成功");
    }

    @GetMapping("/logs")
    public ApiResponse<List<Map<String, Object>>> getSystemLogs(
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        return ApiResponse.success(systemService.getSystemLogs(limit, offset));
    }

    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> getSystemHealth() {
        return ApiResponse.success(systemService.getSystemHealth());
    }

    @PostMapping("/backup")
    public ApiResponse<String> createBackup() {
        systemService.createBackup();
        return ApiResponse.success("数据备份已开始");
    }

    @GetMapping("/backup/list")
    public ApiResponse<List<Map<String, Object>>> getBackupList() {
        return ApiResponse.success(systemService.getBackupList());
    }

    @DeleteMapping("/backup/{backupId}")
    public ApiResponse<String> deleteBackup(@PathVariable String backupId) {
        systemService.deleteBackup(backupId);
        return ApiResponse.success("备份已删除");
    }
}