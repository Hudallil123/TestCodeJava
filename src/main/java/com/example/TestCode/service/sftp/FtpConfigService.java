package com.example.TestCode.service.sftp;

import com.example.TestCode.dto.sftp.ClaimResult;
import com.example.TestCode.entity.FtpConfig;

import java.util.Optional;

public interface FtpConfigService {

    /**
     * Mencari configuration WAITING pertama
     * berdasarkan sequence ASC dan id ASC.
     */
    Optional<FtpConfig> findNextWaiting();

    /**
     * Melakukan atomic claim:
     *
     * WAITING -> RUNNING
     */
    ClaimResult claim(FtpConfig config);

    /**
     * Mengembalikan status:
     *
     * RUNNING -> WAITING
     */
    void release(Long configId);


    /**
     * Menyelesaikan configuration setelah
     * proses berhasil.
     */
    void complete(Long configId);


}
