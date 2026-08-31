package com.example.TestCode.dto.sftp;

import com.example.TestCode.entity.FtpTransferAudit;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditRecoveryResult {

    private boolean recoverable;

    private FtpTransferAudit audit;

    private String message;

    public static AuditRecoveryResult recoverable(
            FtpTransferAudit audit
    ) {

        return AuditRecoveryResult.builder()
                .recoverable(true)
                .audit(audit)
                .message("Audit is eligible for recovery")
                .build();
    }

    public static AuditRecoveryResult notRecoverable(
            String message
    ) {

        return AuditRecoveryResult.builder()
                .recoverable(false)
                .message(message)
                .build();
    }
}
