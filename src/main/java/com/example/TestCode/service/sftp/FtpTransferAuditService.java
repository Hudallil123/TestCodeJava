package com.example.TestCode.service.sftp;

import com.example.TestCode.config.SftpProperties;
import com.example.TestCode.dto.sftp.AuditClaimResult;
import com.example.TestCode.dto.sftp.RemoteFile;
import com.example.TestCode.dto.sftp.TransferResult;
import com.example.TestCode.entity.FtpTransferAudit;
import com.example.TestCode.enums.TransferStatus;
import com.example.TestCode.repository.FtpTransferAuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FtpTransferAuditService {

    private final FtpTransferAuditRepository repository;

    private final FtpTransferAuditTransactionService transactionService;

    private final SftpProperties properties;

    public Optional<FtpTransferAudit> findExisting(
            String transferKey
    ) {

        return repository
                .findFirstByTransferKeyOrderByIdDesc(
                        transferKey
                );
    }

    public boolean isAlreadyTransferred(
            String transferKey
    ) {

        return repository.existsByTransferKeyAndStatus(
                transferKey,
                TransferStatus.SUCCESS
        );
    }

    public AuditClaimResult tryClaim(
            Long configId,
            RemoteFile remoteFile
    ) {

        try {

            FtpTransferAudit audit =
                    transactionService.createRunning(
                            configId,
                            remoteFile
                    );

            return AuditClaimResult.claimed(
                    audit
            );

        } catch (DataIntegrityViolationException e) {

            return AuditClaimResult.skipped(
                    "Transfer is already being processed"
            );
        }
    }

    public FtpTransferAudit retry(
            FtpTransferAudit audit
    ) {

        return transactionService.retry(
                audit.getId(),
                properties.getMaxRetryAttempts()
        );
    }

    public FtpTransferAudit completeAudit(
            FtpTransferAudit audit,
            TransferResult result
    ) {

        return transactionService.complete(
                audit.getId(),
                result
        );
    }

    public List<FtpTransferAudit> findStaleRunning() {

        LocalDateTime staleBefore =
                LocalDateTime.now()
                        .minusMinutes(
                                properties
                                        .getStaleTimeoutMinutes()
                        );

        return repository
                .findByStatusAndStartedAtBefore(
                        TransferStatus.RUNNING,
                        staleBefore
                );
    }

    public boolean markStaleAsFailed(
            FtpTransferAudit audit
    ) {

        LocalDateTime staleBefore =
                LocalDateTime.now()
                        .minusMinutes(
                                properties
                                        .getStaleTimeoutMinutes()
                        );

        return transactionService.markStaleAsFailed(
                audit.getId(),
                staleBefore
        );
    }

    public TransferResult createAlreadyTransferredResult(
            RemoteFile remoteFile
    ) {

        return TransferResult.builder()
                .fileName(remoteFile.getFileName())
                .remotePath(remoteFile.getRemotePath())
                .transferKey(remoteFile.getTransferKey())
                .status(TransferStatus.SKIPPED)
                .errorMessage(
                        "File has already been transferred"
                )
                .build();
    }

    public TransferResult createAlreadyProcessingResult(
            RemoteFile remoteFile
    ) {

        return TransferResult.builder()
                .fileName(remoteFile.getFileName())
                .remotePath(remoteFile.getRemotePath())
                .transferKey(remoteFile.getTransferKey())
                .status(TransferStatus.SKIPPED)
                .errorMessage(
                        "File is currently being processed"
                )
                .build();
    }

    public TransferResult createSkippedResult(
            RemoteFile remoteFile,
            String message
    ) {

        return TransferResult.builder()
                .fileName(remoteFile.getFileName())
                .remotePath(remoteFile.getRemotePath())
                .transferKey(remoteFile.getTransferKey())
                .status(TransferStatus.SKIPPED)
                .errorMessage(message)
                .build();
    }
}