package com.example.TestCode.dto.sftp;

import com.example.TestCode.entity.FtpConfig;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimResult {

    private boolean claimed;

    private FtpConfig config;

    private String message;

    public static ClaimResult success(FtpConfig config) {

        return ClaimResult.builder()
                .claimed(true)
                .config(config)
                .message("Configuration successfully claimed")
                .build();
    }

    public static ClaimResult failed(String message) {

        return ClaimResult.builder()
                .claimed(false)
                .message(message)
                .build();
    }
}