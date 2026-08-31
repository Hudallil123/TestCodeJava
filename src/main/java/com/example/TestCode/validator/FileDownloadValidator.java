package com.example.TestCode.validator;

import com.example.TestCode.config.SftpProperties;
import com.example.TestCode.exception.FileValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
@RequiredArgsConstructor
public class FileDownloadValidator {

    private final SftpProperties sftpProperties;

    /**
     * Validasi file lokal setelah download.
     */
    public void validate(
            Path localFile,
            long expectedSize
    ) {

        validateExists(localFile);

        validateRegularFile(localFile);

        long actualSize =
                getFileSize(localFile);

        validateSize(
                actualSize,
                expectedSize
        );

        validateMaximumSize(
                actualSize
        );
    }

    /**
     * File harus exist.
     */
    private void validateExists(
            Path localFile
    ) {

        if (!Files.exists(localFile)) {

            throw new FileValidationException(
                    "Downloaded file does not exist: "
                            + localFile
            );
        }
    }

    /**
     * File harus regular file.
     */
    private void validateRegularFile(
            Path localFile
    ) {

        if (!Files.isRegularFile(localFile)) {

            throw new FileValidationException(
                    "Downloaded path is not a regular file: "
                            + localFile
            );
        }
    }

    /**
     * Ambil ukuran file.
     */
    private long getFileSize(
            Path localFile
    ) {

        try {

            return Files.size(localFile);

        } catch (IOException e) {

            throw new FileValidationException(
                    "Failed to read downloaded file size: "
                            + localFile,
                    e
            );
        }
    }

    /**
     * Ukuran lokal harus sama dengan ukuran remote.
     */
    private void validateSize(
            long actualSize,
            long expectedSize
    ) {

        if (actualSize != expectedSize) {

            throw new FileValidationException(
                    "Downloaded file size mismatch. "
                            + "Expected="
                            + expectedSize
                            + ", actual="
                            + actualSize
            );
        }
    }

    /**
     * File tidak boleh melebihi maximum configured size.
     */
    private void validateMaximumSize(
            long actualSize
    ) {

        long maxFileSize =
                sftpProperties.getMaxFileSize();

        if (actualSize > maxFileSize) {

            throw new FileValidationException(
                    "Downloaded file exceeds maximum "
                            + "allowed size. "
                            + "size="
                            + actualSize
                            + ", max="
                            + maxFileSize
            );
        }
    }

    public boolean isValidExistingFile(
            Path localFile,
            long expectedSize
    ) {

        if (!Files.exists(localFile)) {
            return false;
        }

        if (!Files.isRegularFile(localFile)) {
            return false;
        }

        try {

            return Files.size(localFile) == expectedSize;

        } catch (IOException e) {

            return false;
        }
    }
}
