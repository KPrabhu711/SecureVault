package com.securevault.service.impl;

import com.securevault.dto.AuditLogDto;
import com.securevault.model.entity.AuditLog;
import com.securevault.model.enums.AuditActionType;
import com.securevault.repository.AuditLogRepository;
import com.securevault.service.AuditLogService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void log(String actorEmail, AuditActionType actionType, String targetType, String targetId, String metadata, String ipAddress, boolean success) {
        AuditLog log = new AuditLog();
        log.setActorEmail(actorEmail == null ? "anonymous" : actorEmail);
        log.setActionType(actionType);
        log.setTargetType(targetType);
        log.setTargetId(targetId == null ? "N/A" : targetId);
        log.setMetadata(metadata);
        log.setIpAddress(ipAddress);
        log.setSuccess(success);
        auditLogRepository.save(log);
    }

    @Override
    public List<AuditLogDto> getRecentLogs() {
        return auditLogRepository.findTop100ByOrderByTimestampDesc().stream()
            .map(log -> AuditLogDto.builder()
                .actorEmail(log.getActorEmail())
                .actionType(log.getActionType().name())
                .targetType(log.getTargetType())
                .targetId(log.getTargetId())
                .metadata(log.getMetadata())
                .success(log.isSuccess())
                .timestamp(log.getTimestamp().toString())
                .build())
            .toList();
    }
}
