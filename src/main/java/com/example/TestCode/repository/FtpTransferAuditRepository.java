package com.example.TestCode.repository;

import com.example.TestCode.entity.FtpTransferAudit;
import com.example.TestCode.enums.TransferFailureStage;
import com.example.TestCode.enums.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FtpTransferAuditRepository
        extends JpaRepository<FtpTransferAudit, Long> {

    Optional<FtpTransferAudit>
    findFirstByTransferKeyOrderByIdDesc(
            String transferKey
    );

    boolean existsByTransferKeyAndStatus(
            String transferKey,
            TransferStatus status
    );

    List<FtpTransferAudit>
    findByConfigIdOrderByIdDesc(
            Long configId
    );

    List<FtpTransferAudit>
    findByStatusAndStartedAtBefore(
            TransferStatus status,
            LocalDateTime startedAt
    );

    @Modifying
    @Query("""
        update FtpTransferAudit a
           set a.status = :failedStatus,
               a.failureStage = :failureStage,
               a.errorMessage = :message,
               a.finishedAt = :finishedAt
         where a.id = :id
           and a.status = :runningStatus
           and a.startedAt < :staleBefore
        """)
    int markStaleAsFailed(
            @Param("id") Long id,
            @Param("runningStatus") TransferStatus runningStatus,
            @Param("failedStatus") TransferStatus failedStatus,
            @Param("failureStage") TransferFailureStage failureStage,
            @Param("message") String message,
            @Param("finishedAt") LocalDateTime finishedAt,
            @Param("staleBefore") LocalDateTime staleBefore
    );

    @Modifying
    @Query("""
        update FtpTransferAudit a
           set a.status = :runningStatus,
               a.failureStage = :failureStage,
               a.errorMessage = null,
               a.startedAt = :startedAt,
               a.finishedAt = null,
               a.retryCount = a.retryCount + 1
         where a.id = :id
           and a.status = :failedStatus
           and a.retryCount < :maxRetryAttempts
        """)
    int claimRetry(
            @Param("id") Long id,
            @Param("failedStatus") TransferStatus failedStatus,
            @Param("runningStatus") TransferStatus runningStatus,
            @Param("failureStage") TransferFailureStage failureStage,
            @Param("startedAt") LocalDateTime startedAt,
            @Param("maxRetryAttempts") int maxRetryAttempts
    );
}