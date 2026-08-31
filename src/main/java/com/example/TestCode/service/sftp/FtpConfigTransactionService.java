package com.example.TestCode.service.sftp;

import com.example.TestCode.dto.sftp.ClaimResult;
import com.example.TestCode.entity.FtpConfig;
import com.example.TestCode.enums.FtpConfigStatus;
import com.example.TestCode.repository.FtpConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FtpConfigTransactionService {

    private final FtpConfigRepository repository;

    /**
     * Atomic claim dengan transaction sendiri.
     *
     * Transaction harus commit sebelum
     * SFTP processing dimulai.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ClaimResult claim(Long configId) {

        if (configId == null) {
            return ClaimResult.failed(
                    "FTP configuration id is null"
            );
        }

        int updatedRows =
                repository.claim(
                        configId,
                        FtpConfigStatus.WAITING,
                        FtpConfigStatus.RUNNING
                );

        if (updatedRows != 1) {
            log.info(
                    "FTP configuration claim failed configId={} updatedRows={}",
                    configId,
                    updatedRows
            );

            return ClaimResult.failed("FTP configuration is already claimed");
        }

        FtpConfig config = repository.findById(configId).orElse(null);

        if (config == null) {
            return ClaimResult.failed("FTP configuration not found after claim");
        }

        log.info(
                "FTP configuration claimed configId={} sequence={}",
                config.getId(),
                config.getSequenceNo()
        );

        return ClaimResult.success(config);
    }

    /**
     * Complete configuration.
     *
     * Semua operasi database di sini
     * dilakukan dalam satu transaction.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(Long configId) {

        if (configId == null) {
            return;
        }

        repository.incrementSequence(configId);

        repository.updateLastProcessedAt(configId);

        repository.release(
                configId,
                FtpConfigStatus.RUNNING,
                FtpConfigStatus.WAITING
        );

        log.info("FTP configuration completed configId={}", configId);
    }

    /**
     * Release configuration ketika proses gagal.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void release(Long configId) {

        if (configId == null) {
            return;
        }

        int updatedRows =
                repository.release(
                        configId,
                        FtpConfigStatus.RUNNING,
                        FtpConfigStatus.WAITING
                );

        if (updatedRows == 1) {

            log.info(
                    "FTP configuration released configId={}",
                    configId
            );

        } else {

            log.warn(
                    "FTP configuration release skipped configId={} updatedRows={}",
                    configId,
                    updatedRows
            );
        }
    }
}