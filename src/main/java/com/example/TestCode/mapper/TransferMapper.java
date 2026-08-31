package com.example.TestCode.mapper;

import com.example.TestCode.dto.sftp.TransferFileResponse;
import com.example.TestCode.dto.sftp.TransferResult;
import lombok.experimental.UtilityClass;

@UtilityClass
public class TransferMapper {

    public TransferFileResponse toResponse(
            TransferResult result
    ) {

        String message =
                result.getStatus() != null
                        ? result.getStatus().name()
                        : "UNKNOWN";

        if (result.getErrorMessage() != null) {
            message = result.getErrorMessage();
        }

        return TransferFileResponse.builder()
                .fileName(result.getFileName())
                .remotePath(result.getRemotePath())
                .localPath(result.getLocalPath())
                .transferKey(result.getTransferKey())
                .size(result.getLocalSize())
                .sha256(result.getSha256())
                .status(result.getStatus())
                .message(message)
                .durationMs(result.getDurationMs())
                .build();
    }
}
