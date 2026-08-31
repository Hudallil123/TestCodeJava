package com.example.TestCode.dto.sftp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferSummaryResponse {

    /**
     * Total remote file yang ditemukan
     * sebelum filter.
     */
    private int totalFilesFound;

    /**
     * Total file setelah filename pattern filter.
     */
    private int totalFilesMatched;

    /**
     * Total file yang diproses.
     */
    private int totalFilesProcessed;

    /**
     * Berhasil.
     */
    private int successCount;

    /**
     * Gagal.
     */
    private int failedCount;

    /**
     * Di-skip karena idempotency.
     */
    private int skippedCount;

    /**
     * Apakah masih ada file yang belum
     * diproses karena limit_capacity.
     */
    private boolean capacityReached;
}
