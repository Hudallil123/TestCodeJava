package com.example.TestCode.dto.sftp;

import com.example.TestCode.enums.TransferFailureStage;
import com.example.TestCode.enums.TransferStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferResult {

    private String fileName;

    private String remotePath;

    private String localPath;

    private String transferKey;

    private Long remoteSize;

    private Long localSize;

    private String sha256;

    private TransferStatus status;

    private TransferFailureStage failureStage;

    private String errorMessage;

    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;

    private Long durationMs;
}