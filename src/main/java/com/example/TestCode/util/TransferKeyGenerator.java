package com.example.TestCode.util;

import com.example.TestCode.dto.sftp.RemoteFile;
import lombok.experimental.UtilityClass;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@UtilityClass
public class TransferKeyGenerator {

    /**
     * Generate deterministic transfer key.
     *
     * Input:
     *
     * configId
     * remotePath
     * fileName
     * size
     * lastModified
     *
     * Output:
     *
     * SHA-256 hexadecimal.
     */
    public String generate(
            Long configId,
            RemoteFile remoteFile
    ) {

        String rawKey =
                buildRawKey(
                        configId,
                        remoteFile
                );

        return sha256(rawKey);
    }

    /**
     * Membentuk raw key sebelum hashing.
     */
    private String buildRawKey(
            Long configId,
            RemoteFile remoteFile
    ) {

        return String.join(
                "|",
                String.valueOf(configId),
                safe(remoteFile.getRemotePath()),
                safe(remoteFile.getFileName()),
                String.valueOf(remoteFile.getSize()),
                remoteFile.getLastModified() != null
                        ? remoteFile.getLastModified().toString()
                        : ""
        );
    }

    /**
     * Generate SHA-256 dari string.
     */
    private String sha256(
            String value
    ) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance(
                            "SHA-256"
                    );

            byte[] hash =
                    digest.digest(
                            value.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            StringBuilder result =
                    new StringBuilder(
                            hash.length * 2
                    );

            for (byte b : hash) {

                result.append(
                        String.format(
                                "%02x",
                                b
                        )
                );
            }

            return result.toString();

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    e
            );
        }
    }

    private String safe(
            String value
    ) {

        return value == null
                ? ""
                : value;
    }
}
