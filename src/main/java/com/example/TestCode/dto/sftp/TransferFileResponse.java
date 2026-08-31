package com.example.TestCode.dto.sftp;

import com.example.TestCode.enums.TransferStatus;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferFileResponse {

    private String fileName;

    private String remotePath;

    private String localPath;

    private String transferKey;

    private Long size;

    private String sha256;

    private TransferStatus status;

    private String message;

    private Long durationMs;
}