package com.carrental.backend.service;

import com.carrental.backend.dto.SystemConfigDTO;
import com.carrental.backend.mapper.SystemConfigMapper;

import java.util.List;
import java.util.Map;

public interface ManagerSystemService {

    SystemConfigDTO getSystemConfig();

    void updateSystemConfig(SystemConfigDTO config);

    List<Map<String, Object>> getSystemLogs(int limit, int offset);

    Map<String, Object> getSystemHealth();

    void createBackup();

    List<Map<String, Object>> getBackupList();

    void deleteBackup(String backupId);
}