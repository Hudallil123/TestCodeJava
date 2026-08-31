package com.example.TestCode.service.sftp;

import com.example.TestCode.dto.sftp.RemoteFile;
import com.example.TestCode.dto.sftp.TransferResult;
import com.example.TestCode.entity.FtpTransferAudit;
import com.example.TestCode.enums.TransferFailureStage;
import com.example.TestCode.enums.TransferStatus;
import com.example.TestCode.repository.FtpTransferAuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FtpTransferAuditTransactionService {

    private final FtpTransferAuditRepository repository;

    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    public FtpTransferAudit createRunning(
            Long configId,
            RemoteFile remoteFile
    ) {

        FtpTransferAudit audit =
                FtpTransferAudit.builder()
                        .configId(configId)
                        .transferKey(remoteFile.getTransferKey())
                        .fileName(remoteFile.getFileName())
                        .remotePath(remoteFile.getRemotePath())
                        .remoteSize(remoteFile.getSize())
                        .status(TransferStatus.RUNNING)
                        .failureStage(TransferFailureStage.NONE)
                        .startedAt(LocalDateTime.now())
                        .build();

        return repository.saveAndFlush(audit);
    }

    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    public FtpTransferAudit retry(
            Long auditId,
            int maxRetryAttempts
    ) {

        int updatedRows =
                repository.claimRetry(
                        auditId,
                        TransferStatus.FAILED,
                        TransferStatus.RUNNING,
                        TransferFailureStage.NONE,
                        LocalDateTime.now(),
                        maxRetryAttempts
                );

        if (updatedRows != 1) {

            throw new IllegalStateException(
                    "Transfer cannot be retried. "
                            + "Audit may have reached maximum retry attempts."
            );
        }

        return repository.findById(auditId)
                .orElseThrow(
                        () -> new IllegalStateException(
                                "Transfer audit not found: "
                                        + auditId
                        )
                );
    }

    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    public FtpTransferAudit complete(
            Long auditId,
            TransferResult result
    ) {

        FtpTransferAudit audit =
                repository.findById(auditId)
                        .orElseThrow(
                                () ->
                                        new IllegalStateException(
                                                "Transfer audit not found: "
                                                        + auditId
                                        )
                        );

        audit.setLocalPath(
                result.getLocalPath()
        );

        audit.setLocalSize(
                result.getLocalSize()
        );

        audit.setSha256(
                result.getSha256()
        );

        audit.setStatus(
                result.getStatus()
        );

        audit.setFailureStage(
                result.getFailureStage()
        );

        audit.setErrorMessage(
                result.getErrorMessage()
        );

        audit.setFinishedAt(
                result.getFinishedAt()
        );

        return repository.saveAndFlush(
                audit
        );
    }

    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    public boolean markStaleAsFailed(
            Long auditId,
            LocalDateTime staleBefore
    ) {

        int updatedRows =
                repository.markStaleAsFailed(
                        auditId,
                        TransferStatus.RUNNING,
                        TransferStatus.FAILED,
                        TransferFailureStage.AUDIT,
                        "Transfer became stale and requires retry",
                        LocalDateTime.now(),
                        staleBefore
                );

        return updatedRows == 1;
    }
}