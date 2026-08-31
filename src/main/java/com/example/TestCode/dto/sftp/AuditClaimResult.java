package com.example.TestCode.dto.sftp;

import com.example.TestCode.entity.FtpTransferAudit;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditClaimResult {

    private boolean claimed;

    private FtpTransferAudit audit;

    private String message;

    public static AuditClaimResult claimed(
            FtpTransferAudit audit
    ) {

        return AuditClaimResult.builder()
                .claimed(true)
                .audit(audit)
                .message("Transfer audit claimed")
                .build();
    }

    public static AuditClaimResult skipped(
            String message
    ) {

        return AuditClaimResult.builder()
                .claimed(false)
                .message(message)
                .build();
    }
}
