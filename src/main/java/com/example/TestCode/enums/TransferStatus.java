package com.example.TestCode.enums;

public enum TransferStatus {

    /**
     * Transfer sedang diproses.
     */
    RUNNING,

    /**
     * Transfer berhasil.
     */
    SUCCESS,

    /**
     * Transfer gagal.
     */
    FAILED,

    /**
     * File dilewati karena
     * sudah pernah diproses.
     */
    SKIPPED
}