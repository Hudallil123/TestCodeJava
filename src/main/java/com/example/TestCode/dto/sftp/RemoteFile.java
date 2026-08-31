package com.example.TestCode.dto.sftp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteFile {

    /**
     * Nama file.
     *
     * Contoh:
     * payment_20260820.csv
     */
    private String fileName;

    /**
     * Full remote path.
     *
     * Contoh:
     * /outgoing/payment/payment_20260820.csv
     */
    private String remotePath;

    /**
     * Ukuran file dalam bytes.
     */
    private long size;

    /**
     * Last modified time dari remote file.
     */
    private Instant lastModified;

    /**
     * Transfer key yang digunakan untuk idempotency.
     */
    private String transferKey;

    /**
     * Apakah file sudah pernah berhasil ditransfer sebelumnya.
     */
    @Builder.Default
    private boolean alreadyTransferred = false;
}