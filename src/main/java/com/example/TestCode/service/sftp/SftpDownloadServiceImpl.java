package com.example.TestCode.service.sftp;

import com.example.TestCode.client.SftpSession;
import com.example.TestCode.dto.sftp.*;
import com.example.TestCode.entity.FtpConfig;
import com.example.TestCode.entity.FtpTransferAudit;
import com.example.TestCode.enums.AfterTransferAction;
import com.example.TestCode.enums.TransferFailureStage;
import com.example.TestCode.enums.TransferStatus;
import com.example.TestCode.mapper.TransferMapper;
import com.example.TestCode.util.TransferKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SftpDownloadServiceImpl
        implements SftpDownloadService {

    private final FtpConfigService ftpConfigService;

    private final SftpClientService sftpClientService;

    private final FileSelectionService fileSelectionService;

    private final FileTransferService fileTransferService;

    private final FtpTransferAuditService auditService;

    @Override
    public SftpDownloadResponse downloadNext() {

        long startTime =System.currentTimeMillis();

        Optional<FtpConfig> optionalConfig = ftpConfigService.findNextWaiting();

        if (optionalConfig.isEmpty()) {
            return SftpDownloadResponse.noConfiguration();
        }

        FtpConfig config = optionalConfig.get();

        ClaimResult claimResult = ftpConfigService.claim(config);

        if (!claimResult.isClaimed()) {
            return SftpDownloadResponse.skipped(claimResult.getMessage());
        }

        FtpConfig claimedConfig = claimResult.getConfig();

        try {
            SftpDownloadResponse response =
                    processConfiguration(
                            claimedConfig,
                            startTime
                    );

            ftpConfigService.complete(claimedConfig.getId());
            return response;
        } catch (Exception e) {
            log.error(
                    "SFTP configuration processing failed configId={}",
                    claimedConfig.getId(),
                    e
            );

            ftpConfigService.release(claimedConfig.getId());

            return SftpDownloadResponse.failed(
                    claimedConfig.getId(),
                    e.getMessage()
            );
        }
    }

    private SftpDownloadResponse processConfiguration(
            FtpConfig config,
            long startTime
    ) throws IOException {
        List<TransferResult> results = new ArrayList<>();
        try (
                SftpSession session =
                        sftpClientService.connect(
                                config.getHost(),
                                config.getPort(),
                                config.getUsername(),
                                config.getPassword(),
                                config.getPrivateKey(),
                                config.getPrivateKeyPassphrase(),
                                config.getKnownHosts()
                        )
        ) {

            List<RemoteFile> remoteFiles =
                    sftpClientService.listFiles(
                            session,
                            config.getRemotePath()
                    );

            FileSelectionResult selection =
                    fileSelectionService.select(
                            remoteFiles,
                            config.getFilenamePattern(),
                            config.getLimitCapacity()
                    );

            log.info(
                    "SFTP files selected configId={} total={} matched={} selected={}",
                    config.getId(),
                    remoteFiles.size(),
                    selection.getMatchedFiles().size(),
                    selection.getSelectedFiles().size()
            );

            for (RemoteFile remoteFile :selection.getSelectedFiles()) {
                TransferResult result =
                        processFile(
                                config,
                                session,
                                remoteFile
                        );
                results.add(result);
            }

            return buildResponse(
                    config,
                    results,
                    selection,
                    startTime
            );
        }
    }

    private TransferResult processFile(
            FtpConfig config,
            SftpSession session,
            RemoteFile remoteFile
    ) {

        String transferKey =
                TransferKeyGenerator.generate(
                        config.getId(),
                        remoteFile
                );

        remoteFile.setTransferKey(transferKey);

        Optional<FtpTransferAudit> existing = auditService.findExisting(transferKey);

        if (existing.isPresent()) {

            FtpTransferAudit audit = existing.get();

            if (audit.getStatus() == TransferStatus.SUCCESS) {

                return auditService.createAlreadyTransferredResult(
                        remoteFile
                );
            }

            if (audit.getStatus() == TransferStatus.RUNNING) {

                return auditService.createAlreadyProcessingResult(
                        remoteFile
                );
            }

            if (audit.getStatus() == TransferStatus.FAILED) {

                audit = auditService.retry(audit);

                return processClaimedFile(
                        config,
                        session,
                        remoteFile,
                        audit
                );
            }

            return auditService.createSkippedResult(
                    remoteFile,
                    "Transfer skipped because of current audit status"
            );
        }

        AuditClaimResult claimResult =
                auditService.tryClaim(
                        config.getId(),
                        remoteFile
                );

        if (!claimResult.isClaimed()) {

            return auditService.createAlreadyProcessingResult(
                    remoteFile
            );
        }

        return processClaimedFile(
                config,
                session,
                remoteFile,
                claimResult.getAudit()
        );
    }

    private TransferResult processClaimedFile(
            FtpConfig config,
            SftpSession session,
            RemoteFile remoteFile,
            FtpTransferAudit audit
    ) {

        Path finalPath =
                buildLocalPath(
                        config,
                        remoteFile
                );

        TransferResult result =
                fileTransferService.download(
                        session,
                        remoteFile,
                        finalPath
                );

        if (result.getStatus() != TransferStatus.SUCCESS) {

            auditService.completeAudit(
                    audit,
                    result
            );

            return result;
        }

        try {

            executeAfterTransferAction(
                    config,
                    session,
                    remoteFile
            );

            auditService.completeAudit(
                    audit,
                    result
            );

            return result;

        } catch (Exception e) {

            TransferResult failedResult =
                    TransferResult.builder()
                            .fileName(remoteFile.getFileName())
                            .remotePath(remoteFile.getRemotePath())
                            .localPath(finalPath.toString())
                            .transferKey(remoteFile.getTransferKey())
                            .remoteSize(remoteFile.getSize())
                            .localSize(result.getLocalSize())
                            .sha256(result.getSha256())
                            .status(TransferStatus.FAILED)
                            .failureStage(
                                    TransferFailureStage.AFTER_TRANSFER_ACTION
                            )
                            .errorMessage(
                                    "File downloaded but after-transfer action failed: "
                                            + e.getMessage()
                            )
                            .startedAt(result.getStartedAt())
                            .finishedAt(LocalDateTime.now())
                            .durationMs(result.getDurationMs())
                            .build();

            auditService.completeAudit(
                    audit,
                    failedResult
            );

            return failedResult;
        }
    }

    private TransferResult handleExistingAudit(
            RemoteFile remoteFile,
            FtpTransferAudit audit
    ) {

        if (audit.getStatus() == TransferStatus.SUCCESS) {

            return auditService.createAlreadyTransferredResult(
                    remoteFile
            );
        }

        if (audit.getStatus() == TransferStatus.RUNNING) {

            return auditService.createAlreadyProcessingResult(
                    remoteFile
            );
        }

        /*
         * FAILED untuk sementara kita return retry
         * menggunakan flow berikutnya.
         */
        if (audit.getStatus() == TransferStatus.FAILED) {

            return TransferResult.builder()
                    .fileName(remoteFile.getFileName())
                    .remotePath(remoteFile.getRemotePath())
                    .transferKey(remoteFile.getTransferKey())
                    .status(TransferStatus.SKIPPED)
                    .errorMessage(
                            "Previous transfer failed and requires retry handling"
                    )
                    .build();
        }

        return TransferResult.builder()
                .fileName(remoteFile.getFileName())
                .remotePath(remoteFile.getRemotePath())
                .transferKey(remoteFile.getTransferKey())
                .status(TransferStatus.SKIPPED)
                .errorMessage(
                        "Transfer skipped"
                )
                .build();
    }

    private void executeAfterTransferAction(
            FtpConfig config,
            SftpSession session,
            RemoteFile remoteFile
    ) {

        AfterTransferAction action = config.getAfterTransferAction();

        if (action == null) {

            return;
        }

        switch (action) {

            case NONE -> {

                log.debug(
                        "No after-transfer action file={}",
                        remoteFile.getFileName()
                );
            }

            case DELETE -> {

                sftpClientService.delete(
                        session,
                        remoteFile.getRemotePath()
                );

                log.info(
                        "Remote file deleted after successful transfer file={}",
                        remoteFile.getFileName()
                );
            }

            case MOVE -> {

                String targetPath =
                        buildArchivePath(
                                config,
                                remoteFile
                        );

                sftpClientService.move(
                        session,
                        remoteFile.getRemotePath(),
                        targetPath
                );

                log.info(
                        "Remote file moved after successful transfer source={} target={}",
                        remoteFile.getRemotePath(),
                        targetPath
                );
            }
        }
    }

    private Path buildLocalPath(
            FtpConfig config,
            RemoteFile remoteFile
    ) {

        return Path.of(
                config.getLocalPath(),
                remoteFile.getFileName()
        );
    }

    private String buildArchivePath(
            FtpConfig config,
            RemoteFile remoteFile
    ) {

        String archivePath = config.getArchivePath();

        if (archivePath.endsWith("/")) {

            return archivePath
                    + remoteFile.getFileName();
        }

        return archivePath
                + "/"
                + remoteFile.getFileName();
    }

    private SftpDownloadResponse buildResponse(
            FtpConfig config,
            List<TransferResult> results,
            FileSelectionResult selection,
            long startTime
    ) {

        long durationMs =
                System.currentTimeMillis()
                        - startTime;

        long successCount =
                results.stream()
                        .filter(
                                result ->
                                        result.getStatus()
                                                == TransferStatus.SUCCESS
                        )
                        .count();

        long failedCount =
                results.stream()
                        .filter(
                                result ->
                                        result.getStatus()
                                                == TransferStatus.FAILED
                        )
                        .count();

        long skippedCount =
                results.stream()
                        .filter(
                                result ->
                                        result.getStatus()
                                                == TransferStatus.SKIPPED
                        )
                        .count();

        return SftpDownloadResponse.builder()
                .configId(config.getId())
                .totalRemoteFiles(
                        selection.getAllFiles().size()
                )
                .matchedFiles(
                        selection.getMatchedFiles().size()
                )
                .selectedFiles(
                        selection.getSelectedFiles().size()
                )
                .successCount(
                        successCount
                )
                .failedCount(
                        failedCount
                )
                .skippedCount(
                        skippedCount
                )
                .capacityReached(
                        selection.isCapacityReached()
                )
                .durationMs(durationMs)
                .files(
                        results.stream()
                                .map(TransferMapper::toResponse)
                                .toList()
                )
                .build();
    }
}
