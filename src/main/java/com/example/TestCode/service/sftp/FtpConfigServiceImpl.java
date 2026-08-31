package com.example.TestCode.service.sftp;

import com.example.TestCode.dto.sftp.ClaimResult;
import com.example.TestCode.entity.FtpConfig;
import com.example.TestCode.enums.FtpConfigStatus;
import com.example.TestCode.repository.FtpConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FtpConfigServiceImpl implements FtpConfigService {

    private final FtpConfigRepository repository;

    private final FtpConfigTransactionService transactionService;

    @Override
    @Transactional(readOnly = true)
    public Optional<FtpConfig> findNextWaiting() {

        return repository
                .findFirstByActiveTrueAndStatusOrderBySequenceNoAscIdAsc(
                        FtpConfigStatus.WAITING
                );
    }

    @Override
    public ClaimResult claim(FtpConfig config) {

        if (config == null) {
            return ClaimResult.failed(
                    "FTP configuration is null"
            );
        }

        if (config.getId() == null) {
            return ClaimResult.failed(
                    "FTP configuration id is null"
            );
        }

        return transactionService.claim(config.getId());
    }

    @Override
    public void complete(Long configId) {
        transactionService.complete(configId);
    }

    @Override
    public void release(Long configId) {
        transactionService.release(configId);
    }
}