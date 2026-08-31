package com.example.TestCode.entity;

import com.example.TestCode.enums.TransferFailureStage;
import com.example.TestCode.enums.TransferStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "ftp_transfer_audit",
        indexes = {
                @Index(
                        name = "idx_ftp_audit_transfer_key",
                        columnList = "transfer_key"
                ),
                @Index(
                        name = "idx_ftp_audit_status_started",
                        columnList = "status, started_at"
                ),
                @Index(
                        name = "idx_ftp_audit_config_id",
                        columnList = "config_id"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FtpTransferAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_id",nullable = false)
    private Long configId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(
            name = "transfer_key",
            nullable = false,
            unique = true,
            length = 500
    )
    private String transferKey;

    @Column(name = "file_name",nullable = false,length = 500)
    private String fileName;

    @Column(name = "remote_path",nullable = false,length = 1000)
    private String remotePath;

    @Column(name = "local_path",length = 1000)
    private String localPath;

    @Column(name = "remote_size")
    private Long remoteSize;

    @Column(name = "local_size")
    private Long localSize;

    @Column(name = "sha256",length = 64)
    private String sha256;

    @Enumerated(EnumType.STRING)
    @Column(name = "status",nullable = false,length = 20)
    private TransferStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "failure_stage",length = 30)
    private TransferFailureStage failureStage;

    @Column(name = "error_message",length = 2000)
    private String errorMessage;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @Column(name = "retry_count",nullable = false)
    @Builder.Default
    private int retryCount = 0;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (startedAt == null) {
            startedAt = now;
        }
    }
}