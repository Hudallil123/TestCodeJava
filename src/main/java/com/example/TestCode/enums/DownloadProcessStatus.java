package com.example.TestCode.enums;

public enum DownloadProcessStatus {

    /**
     * Semua proses berhasil.
     */
    SUCCESS,

    /**
     * Sebagian berhasil dan sebagian gagal.
     */
    PARTIAL_SUCCESS,

    /**
     * Seluruh process gagal.
     */
    FAILED,

    /**
     * Tidak ada configuration yang dapat
     * diproses atau configuration sudah
     * diambil oleh process lain.
     */
    SKIPPED
}
