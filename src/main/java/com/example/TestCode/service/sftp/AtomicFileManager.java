package com.example.TestCode.service.sftp;

import com.example.TestCode.constant.FtpConstants;
import com.example.TestCode.exception.FileValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Slf4j
@Component
public class AtomicFileManager {

    /**
     * Membuat temporary path.
     *
     * Contoh:
     *
     * payment.csv
     *
     * menjadi:
     *
     * payment.csv.tmp
     */
    public Path temporaryPath(
            Path finalPath
    ) {

        return Path.of(
                finalPath.toString()
                        + FtpConstants.TEMP_FILE_SUFFIX
        );
    }

    /**
     * Atomic move temporary file menjadi
     * final file jika filesystem mendukungnya.
     */
    public void moveToFinal(
            Path temporaryPath,
            Path finalPath
    ) {

        if (!Files.exists(temporaryPath)) {

            throw new FileValidationException(
                    "Temporary file does not exist: "
                            + temporaryPath
            );
        }

        try {

            Path parent =
                    finalPath.getParent();

            if (parent != null) {

                Files.createDirectories(parent);
            }

            try {

                Files.move(
                        temporaryPath,
                        finalPath,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );

            } catch (
                    AtomicMoveNotSupportedException e
            ) {

                /*
                 * Fallback jika filesystem tidak
                 * mendukung ATOMIC_MOVE.
                 */
                log.warn(
                        "Atomic move is not supported. "
                                + "Using normal move. "
                                + "source={}, target={}",
                        temporaryPath,
                        finalPath
                );

                Files.move(
                        temporaryPath,
                        finalPath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {

            throw new FileValidationException(
                    "Failed to move temporary file "
                            + "to final path. "
                            + "source="
                            + temporaryPath
                            + ", target="
                            + finalPath,
                    e
            );
        }
    }

    /**
     * Delete temporary file jika ada.
     */
    public void deleteTemporaryFile(
            Path temporaryPath
    ) {

        if (temporaryPath == null) {
            return;
        }

        try {

            boolean deleted =
                    Files.deleteIfExists(
                            temporaryPath
                    );

            if (deleted) {

                log.debug(
                        "Temporary file deleted: {}",
                        temporaryPath
                );
            }

        } catch (IOException e) {

            log.warn(
                    "Failed to delete temporary file: {}",
                    temporaryPath,
                    e
            );
        }
    }
}
