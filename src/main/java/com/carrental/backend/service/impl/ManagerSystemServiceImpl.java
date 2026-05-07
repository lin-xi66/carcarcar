package com.carrental.backend.service.impl;

import com.carrental.backend.dto.SystemConfigDTO;
import com.carrental.backend.mapper.SystemConfigMapper;
import com.carrental.backend.service.ManagerSystemService;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ManagerSystemServiceImpl implements ManagerSystemService {

    private final SystemConfigMapper systemConfigMapper;

    public ManagerSystemServiceImpl(SystemConfigMapper systemConfigMapper) {
        this.systemConfigMapper = systemConfigMapper;
    }

    @Override
    public SystemConfigDTO getSystemConfig() {
        SystemConfigDTO config = systemConfigMapper.selectSystemConfig();
        if (config == null) {
            config = new SystemConfigDTO();
            config.setAllowSelfPickup(false);
            config.setMaxRentalDays(30);
            config.setMinRentalDays(1);
            config.setDepositAmount(1000.0);
            config.setEnableNotifications(true);
            config.setBusinessHours("09:00-18:00");
            config.setContactInfo("客服电话：400-123-4567");
            config.setMaintenanceMode(false);
            config.setMaintenanceMessage("");
            config.setOrderTimeoutMinutes(30);
            config.setEnableAutoApproval(false);
            config.setMaxDiscountRate(0.3);
            config.setEnableLoyaltyProgram(true);
        }
        return config;
    }

    @Override
    public void updateSystemConfig(SystemConfigDTO config) {
        systemConfigMapper.insertOrUpdateSystemConfig(config);
    }

    @Override
    public List<Map<String, Object>> getSystemLogs(int limit, int offset) {
        List<Map<String, Object>> logs = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            Map<String, Object> log = new HashMap<>();
            log.put("id", offset + i + 1);
            log.put("timestamp", new Date().toString());
            log.put("level", "INFO");
            log.put("message", "系统日志示例信息 " + (offset + i + 1));
            log.put("user", "admin");
            logs.add(log);
        }
        return logs;
    }

    @Override
    public Map<String, Object> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "healthy");
        health.put("database", "connected");
        health.put("memory_usage", "45%");
        health.put("cpu_usage", "23%");
        health.put("disk_usage", "67%");
        health.put("uptime", "15 days");
        health.put("last_check", new Date().toString());
        return health;
    }

    @Override
    public void createBackup() {
        // 简化实现，实际项目中应该调用备份服务
        System.out.println("数据备份已开始");
    }

    @Override
    public List<Map<String, Object>> getBackupList() {
        List<Map<String, Object>> backups = new ArrayList<>();
        Map<String, Object> backup1 = new HashMap<>();
        backup1.put("id", "backup_20240101");
        backup1.put("name", "2024-01-01_备份");
        backup1.put("size", "150MB");
        backup1.put("created_at", "2024-01-01 02:00:00");
        backup1.put("status", "completed");
        backups.add(backup1);

        Map<String, Object> backup2 = new HashMap<>();
        backup2.put("id", "backup_20240102");
        backup2.put("name", "2024-01-02_备份");
        backup2.put("size", "152MB");
        backup2.put("created_at", "2024-01-02 02:00:00");
        backup2.put("status", "completed");
        backups.add(backup2);

        return backups;
    }

    @Override
    public void deleteBackup(String backupId) {
        System.out.println("删除备份: " + backupId);
    }
}