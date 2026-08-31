package com.example.TestCode.enums;

public enum AfterTransferAction {

    /**
     * Tidak melakukan apa-apa
     * terhadap remote file.
     */
    NONE,

    /**
     * Menghapus remote file
     * setelah transfer berhasil.
     */
    DELETE,

    /**
     * Memindahkan remote file
     * setelah transfer berhasil.
     */
    MOVE
}