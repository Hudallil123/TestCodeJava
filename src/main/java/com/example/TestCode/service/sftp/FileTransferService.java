package com.example.TestCode.service.sftp;

import com.example.TestCode.client.SftpSession;
import com.example.TestCode.config.SftpProperties;
import com.example.TestCode.dto.sftp.RemoteFile;
import com.example.TestCode.dto.sftp.TransferResult;
import com.example.TestCode.enums.TransferFailureStage;
import com.example.TestCode.enums.TransferStatus;
import com.example.TestCode.util.Sha256Util;
import com.example.TestCode.validator.FileDownloadValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileTransferService {

    private final SftpClientService sftpClientService;

    private final FileDownloadValidator fileDownloadValidator;

    private final AtomicFileManager atomicFileManager;

    private final SftpProperties properties;

    public TransferResult download(
            SftpSession session,
            RemoteFile remoteFile,
            Path finalPath
    ) {

        LocalDateTime startedAt = LocalDateTime.now();
        long startTime = System.currentTimeMillis();
        Path temporaryPath = atomicFileManager.temporaryPath(finalPath);

        try {

            Path parent = temporaryPath.getParent();

            if (
                    parent != null
                            && properties.isCreateDirectoryIfNotExists()
            ) {

                Files.createDirectories(parent);
            }

            atomicFileManager.deleteTemporaryFile(
                    temporaryPath
            );

            sftpClientService.download(
                    session,
                    remoteFile.getRemotePath(),
                    temporaryPath
            );

            fileDownloadValidator.validate(
                    temporaryPath,
                    remoteFile.getSize()
            );

            String sha256 =
                    Sha256Util.calculate(
                            temporaryPath
                    );

            atomicFileManager.moveToFinal(
                    temporaryPath,
                    finalPath
            );

            long localSize =
                    Files.size(finalPath);

            long durationMs =
                    System.currentTimeMillis()
                            - startTime;

            LocalDateTime finishedAt =
                    LocalDateTime.now();

            return TransferResult.builder()
                    .fileName(remoteFile.getFileName())
                    .remotePath(remoteFile.getRemotePath())
                    .localPath(finalPath.toString())
                    .transferKey(remoteFile.getTransferKey())
                    .remoteSize(remoteFile.getSize())
                    .localSize(localSize)
                    .sha256(sha256)
                    .status(TransferStatus.SUCCESS)
                    .failureStage(TransferFailureStage.NONE)
                    .startedAt(startedAt)
                    .finishedAt(finishedAt)
                    .durationMs(durationMs)
                    .build();

        } catch (Exception e) {

            long durationMs =
                    System.currentTimeMillis()
                            - startTime;

            atomicFileManager.deleteTemporaryFile(
                    temporaryPath
            );

            return TransferResult.builder()
                    .fileName(remoteFile.getFileName())
                    .remotePath(remoteFile.getRemotePath())
                    .localPath(finalPath.toString())
                    .transferKey(remoteFile.getTransferKey())
                    .remoteSize(remoteFile.getSize())
                    .status(TransferStatus.FAILED)
                    .failureStage(
                            determineFailureStage(e)
                    )
                    .errorMessage(e.getMessage())
                    .startedAt(startedAt)
                    .finishedAt(LocalDateTime.now())
                    .durationMs(durationMs)
                    .build();
        }
    }

    private TransferFailureStage determineFailureStage(
            Exception exception
    ) {

        String message =
                exception.getMessage();

        if (message == null) {

            return TransferFailureStage.DOWNLOAD;
        }

        String lower =
                message.toLowerCase();

        if (
                lower.contains("validation")
                        || lower.contains("size")
        ) {

            return TransferFailureStage.VALIDATION;
        }

        if (
                lower.contains("sha")
                        || lower.contains("hash")
        ) {

            return TransferFailureStage.HASH;
        }

        if (
                lower.contains("move")
                        || lower.contains("rename")
        ) {

            return TransferFailureStage.ATOMIC_MOVE;
        }

        return TransferFailureStage.DOWNLOAD;
    }
}