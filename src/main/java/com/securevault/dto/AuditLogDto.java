package com.securevault.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuditLogDto {

    private String actorEmail;
    private String actionType;
    private String targetType;
    private String targetId;
    private String metadata;
    private boolean success;
    private String timestamp;
}
