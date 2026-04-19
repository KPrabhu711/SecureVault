package com.securevault.model.entity;

import com.securevault.model.enums.CertificateStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "certificates", indexes = {
    @Index(name = "idx_certificate_identifier", columnList = "certificateId"),
    @Index(name = "idx_certificate_student", columnList = "studentIdentifier"),
    @Index(name = "idx_certificate_status", columnList = "status")
})
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String certificateId;

    @Column(nullable = false)
    private String studentName;

    @Column(nullable = false)
    private String studentIdentifier;

    @Column(nullable = false)
    private String courseName;

    @Column(nullable = false)
    private String institutionName;

    @Column(nullable = false)
    private Integer yearOfIssue;

    @Column(nullable = false)
    private LocalDate issueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CertificateStatus status;

    @Column(nullable = false, length = 128)
    private String payloadHash;

    @Column(nullable = false)
    private String documentFileName;

    @Column(nullable = false, columnDefinition = "CLOB")
    private String documentData;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String digitalSignature;

    @Column(nullable = false, unique = true)
    private String qrToken;

    @Column(columnDefinition = "TEXT")
    private String revokeReason;

    private LocalDateTime revokedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institution_id", nullable = false)
    private Institution institution;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
