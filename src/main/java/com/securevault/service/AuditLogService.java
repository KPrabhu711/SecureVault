package com.securevault.service;

import com.securevault.dto.AuditLogDto;
import com.securevault.model.enums.AuditActionType;
import java.util.List;

public interface AuditLogService {

    void log(String actorEmail, AuditActionType actionType, String targetType, String targetId, String metadata, String ipAddress, boolean success);

    List<AuditLogDto> getRecentLogs();
}
