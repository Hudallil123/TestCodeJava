package com.example.TestCode.service.sftp;

import com.example.TestCode.config.SftpProperties;
import com.example.TestCode.entity.FtpTransferAudit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SftpRecoveryService {

    private final FtpTransferAuditService auditService;

    private final SftpProperties sftpProperties;

    public int recoverStaleTransfers() {

        List<FtpTransferAudit> staleAudits =
                auditService.findStaleRunning();

        if (staleAudits.isEmpty()) {

            log.debug(
                    "No stale SFTP transfers found"
            );

            return 0;
        }

        int batchSize =
                Math.max(
                        sftpProperties
                                .getRecoveryBatchSize(),
                        1
                );

        int recovered = 0;

        for (
                FtpTransferAudit audit :
                staleAudits.stream()
                        .limit(batchSize)
                        .toList()
        ) {

            boolean markedFailed =
                    auditService.markStaleAsFailed(
                            audit
                    );

            if (!markedFailed) {

                log.debug(
                        "Stale audit was already handled auditId={}",
                        audit.getId()
                );

                continue;
            }

            recovered++;

            log.warn(
                    "Stale SFTP transfer marked FAILED for retry auditId={} transferKey={}",
                    audit.getId(),
                    audit.getTransferKey()
            );
        }

        return recovered;
    }
}