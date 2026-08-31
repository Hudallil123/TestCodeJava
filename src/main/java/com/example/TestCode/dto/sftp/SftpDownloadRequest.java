package com.example.TestCode.dto.sftp;

import jakarta.validation.constraints.Positive;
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
public class SftpDownloadRequest {

    /**
     * Optional.
     *
     * Jika null:
     * sistem akan mengambil configuration
     * berdasarkan sequence ASC, id ASC.
     *
     * Jika diisi:
     * sistem dapat diarahkan ke configuration
     * tertentu, apabila business rule mengizinkan.
     */
    private Long configId;

    /**
     * Optional override limit.
     *
     * Jika null:
     * menggunakan limit_capacity dari FtpConfig.
     *
     * Field ini belum wajib digunakan pada
     * implementation awal.
     */
    @Positive
    private Integer limit;

    /**
     * Apakah proses hanya melakukan preview/list
     * tanpa download.
     *
     * Default false.
     */
    @Builder.Default
    private Boolean dryRun = false;
}
