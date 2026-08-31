package com.example.TestCode.dto.sftp;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SftpDownloadResponse {

    private Long configId;

    private int totalRemoteFiles;

    private int matchedFiles;

    private int selectedFiles;

    private long successCount;

    private long failedCount;

    private long skippedCount;

    private boolean capacityReached;

    private long durationMs;

    private String status;

    private String message;

    private List<TransferFileResponse> files;

    public static SftpDownloadResponse noConfiguration() {

        return SftpDownloadResponse.builder()
                .status("NO_CONFIGURATION")
                .message(
                        "No active WAITING FTP configuration found"
                )
                .files(List.of())
                .build();
    }

    public static SftpDownloadResponse skipped(
            String message
    ) {

        return SftpDownloadResponse.builder()
                .status("SKIPPED")
                .message(message)
                .files(List.of())
                .build();
    }

    public static SftpDownloadResponse failed(
            Long configId,
            String message
    ) {

        return SftpDownloadResponse.builder()
                .configId(configId)
                .status("FAILED")
                .message(message)
                .files(List.of())
                .build();
    }
}