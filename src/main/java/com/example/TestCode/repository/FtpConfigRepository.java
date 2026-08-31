package com.example.TestCode.repository;

import com.example.TestCode.entity.FtpConfig;
import com.example.TestCode.enums.FtpConfigStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FtpConfigRepository extends JpaRepository<FtpConfig, Long> {

    /**
     * ============================================================
     * FIND WAITING CONFIG
     * ============================================================
     *
     * Mengambil configuration yang:
     *
     * 1. active = true
     * 2. status = WAITING
     *
     * kemudian diurutkan:
     *
     * 1. sequence ASC
     * 2. id ASC
     *
     * ID digunakan sebagai tie breaker apabila
     * dua configuration memiliki sequence yang sama.
     */
    List<FtpConfig> findByActiveTrueAndStatusOrderBySequenceNoAscIdAsc(
            FtpConfigStatus status
    );


    /**
     * ============================================================
     * FIND FIRST WAITING CONFIG
     * ============================================================
     *
     * Mengambil hanya satu configuration pertama
     * berdasarkan:
     *
     * sequence ASC
     * id ASC
     */
    Optional<FtpConfig> findFirstByActiveTrueAndStatusOrderBySequenceNoAscIdAsc(
            FtpConfigStatus status
    );


    /**
     * ============================================================
     * FIND BY TRANSFER KEY
     * ============================================================
     *
     * Digunakan untuk mencari configuration berdasarkan
     * transfer key.
     */
//    Optional<FtpConfig> findByTransferKey(String transferKey);


    /**
     * ============================================================
     * ATOMIC CLAIM
     * ============================================================
     *
     * Ini adalah bagian penting untuk concurrency.
     *
     * Hanya configuration dengan status WAITING
     * yang boleh berubah menjadi RUNNING.
     *
     * Jika request lain sudah lebih dahulu mengubah
     * status menjadi RUNNING, query ini akan menghasilkan
     * updatedRows = 0.
     *
     * Contoh:
     *
     * Request A:
     * WAITING -> RUNNING
     * updatedRows = 1
     *
     * Request B:
     * WAITING -> RUNNING
     * updatedRows = 0
     *
     * Request B tidak boleh memproses configuration.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE FtpConfig f
               SET f.status = :runningStatus
             WHERE f.id = :id
               AND f.status = :waitingStatus
               AND f.active = true
            """)
    int claim(
            @Param("id") Long id,
            @Param("waitingStatus") FtpConfigStatus waitingStatus,
            @Param("runningStatus") FtpConfigStatus runningStatus
    );


    /**
     * ============================================================
     * RELEASE CONFIG
     * ============================================================
     *
     * Setelah proses selesai:
     *
     * RUNNING -> WAITING
     *
     * Digunakan agar configuration dapat diproses
     * kembali pada execution berikutnya.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE FtpConfig f
               SET f.status = :waitingStatus
             WHERE f.id = :id
               AND f.status = :runningStatus
            """)
    int release(
            @Param("id") Long id,
            @Param("runningStatus") FtpConfigStatus runningStatus,
            @Param("waitingStatus") FtpConfigStatus waitingStatus
    );


    /**
     * ============================================================
     * INCREMENT SEQUENCE
     * ============================================================
     *
     * Flow:
     *
     * sequence + 1
     *
     * Dilakukan setelah configuration berhasil diproses.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE FtpConfig f
               SET f.sequenceNo = f.sequenceNo + 1
             WHERE f.id = :id
            """)
    int incrementSequence(
            @Param("id") Long id
    );


    /**
     * ============================================================
     * UPDATE LAST PROCESSED
     * ============================================================
     *
     * Menyimpan waktu terakhir configuration berhasil
     * diproses.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE FtpConfig f
               SET f.lastProcessedAt = CURRENT_TIMESTAMP
             WHERE f.id = :id
            """)
    int updateLastProcessedAt(
            @Param("id") Long id
    );


    /**
     * ============================================================
     * FIND CONFIG BY ID WITH PESSIMISTIC LOCK
     * ============================================================
     *
     * Method ini optional dan akan digunakan jika pada
     * bagian service kita membutuhkan locking database
     * untuk operasi tertentu.
     *
     * Catatan:
     *
     * Atomic claim tetap menjadi mekanisme utama.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT f
              FROM FtpConfig f
             WHERE f.id = :id
            """)
    Optional<FtpConfig> findByIdForUpdate(
            @Param("id") Long id
    );
}