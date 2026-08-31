package com.example.TestCode.entity;

import com.example.TestCode.enums.AfterTransferAction;
import com.example.TestCode.enums.FtpConfigStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "ftp_config",
        indexes = {
                @Index(
                        name = "idx_ftp_config_status_active",
                        columnList = "status, active"
                ),
                @Index(
                        name = "idx_ftp_config_sequence",
                        columnList = "sequence_no"
                ),
                @Index(
                        name = "idx_ftp_config_host",
                        columnList = "host"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FtpConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nama konfigurasi yang mudah dikenali.
     *
     * Contoh:
     *
     * PAYMENT SFTP
     * CUSTOMER SFTP
     * REPORT SFTP
     */
    @Column(
            name = "name",
            nullable = false,
            length = 100
    )
    private String name;

    /**
     * Host SFTP server.
     */
    @Column(
            name = "host",
            nullable = false,
            length = 255
    )
    private String host;

    /**
     * Port SFTP.
     *
     * Default SFTP:
     * 22
     */
    @Column(
            name = "port",
            nullable = false
    )
    @Builder.Default
    private Integer port = 22;

    /**
     * Username SFTP.
     */
    @Column(
            name = "username",
            nullable = false,
            length = 100
    )
    private String username;

    /**
     * Password SFTP.
     *
     * Untuk production sebaiknya dienkripsi,
     * jangan disimpan plaintext.
     */
    @Column(
            name = "password",
            length = 1000
    )
    private String password;

    /**
     * Path private key.
     *
     * Contoh:
     *
     * /opt/app/keys/sftp/private_key
     */
    @Column(
            name = "private_key",
            length = 2000
    )
    private String privateKey;

    /**
     * Passphrase private key.
     *
     * Untuk production sebaiknya dienkripsi.
     */
    @Column(
            name = "private_key_passphrase",
            length = 1000
    )
    private String privateKeyPassphrase;

    /**
     * Path known_hosts.
     *
     * Contoh:
     *
     * /opt/app/keys/sftp/known_hosts
     */
    @Column(
            name = "known_hosts",
            length = 2000
    )
    private String knownHosts;

    /**
     * Remote directory yang akan dibaca.
     *
     * Contoh:
     *
     * /outgoing/payment
     */
    @Column(
            name = "remote_path",
            nullable = false,
            length = 2000
    )
    private String remotePath;

    /**
     * Pattern nama file.
     *
     * Contoh:
     *
     * PAYMENT_*.csv
     * *.txt
     * REPORT_????.csv
     */
    @Column(
            name = "filename_pattern",
            length = 500
    )
    private String filenamePattern;

    /**
     * Maximum jumlah file yang diproses
     * dalam satu execution.
     */
    @Column(
            name = "limit_capacity",
            nullable = false
    )
    @Builder.Default
    private Integer limitCapacity = 10;

    /**
     * Local directory tujuan download.
     *
     * Contoh:
     *
     * /opt/app/data/payment
     */
    @Column(
            name = "local_path",
            nullable = false,
            length = 2000
    )
    private String localPath;

    /**
     * Remote archive directory.
     *
     * Digunakan jika:
     *
     * afterTransferAction = MOVE
     *
     * Contoh:
     *
     * /archive/payment
     */
    @Column(
            name = "archive_path",
            length = 2000
    )
    private String archivePath;

    /**
     * Action setelah file berhasil
     * didownload dan divalidasi.
     */
    @Enumerated(EnumType.STRING)
    @Column(
            name = "after_transfer_action",
            nullable = false,
            length = 20
    )
    @Builder.Default
    private AfterTransferAction afterTransferAction =
            AfterTransferAction.NONE;

    /**
     * Status configuration.
     *
     * WAITING
     * RUNNING
     */
    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 20
    )
    @Builder.Default
    private FtpConfigStatus status =
            FtpConfigStatus.WAITING;

    /**
     * Menentukan apakah configuration
     * boleh diproses scheduler/service.
     */
    @Column(
            name = "active",
            nullable = false
    )
    @Builder.Default
    private Boolean active = true;

    /**
     * Sequence processing.
     *
     * Semakin kecil sequence,
     * semakin tinggi prioritas.
     */
    @Column(
            name = "sequence_no",
            nullable = false
    )
    @Builder.Default
    private Long sequenceNo = 0L;

    /**
     * Waktu terakhir configuration
     * berhasil diproses.
     */
    @Column(
            name = "last_processed_at"
    )
    private LocalDateTime lastProcessedAt;

    /**
     * Waktu terakhir configuration
     * mulai diproses.
     *
     * Berguna untuk stale RUNNING recovery.
     */
    @Column(
            name = "processing_started_at"
    )
    private LocalDateTime processingStartedAt;

    /**
     * Waktu terakhir terjadi error.
     */
    @Column(
            name = "last_error_at"
    )
    private LocalDateTime lastErrorAt;

    /**
     * Pesan error terakhir.
     */
    @Column(
            name = "last_error_message",
            columnDefinition = "TEXT"
    )
    private String lastErrorMessage;

    /**
     * Jumlah retry terakhir.
     */
    @Column(
            name = "retry_count",
            nullable = false
    )
    @Builder.Default
    private Integer retryCount = 0;

    /**
     * Timestamp pembuatan configuration.
     */
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    /**
     * Timestamp terakhir update.
     */
    @Column(
            name = "updated_at",
            nullable = false
    )
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {

        LocalDateTime now =
                LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }

        if (port == null) {
            port = 22;
        }

        if (limitCapacity == null) {
            limitCapacity = 10;
        }

        if (status == null) {
            status = FtpConfigStatus.WAITING;
        }

        if (active == null) {
            active = true;
        }

        if (sequenceNo == null) {
            sequenceNo = 0L;
        }

        if (retryCount == null) {
            retryCount = 0;
        }

        if (afterTransferAction == null) {
            afterTransferAction =
                    AfterTransferAction.NONE;
        }
    }

    @PreUpdate
    protected void onUpdate() {

        updatedAt = LocalDateTime.now();
    }
}