package com.example.TestCode.util;

import com.example.TestCode.constant.FtpConstants;
import lombok.experimental.UtilityClass;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@UtilityClass
public class Sha256Util {

    private static final int BUFFER_SIZE = 8192;

    /**
     * Generate SHA-256 dari file.
     */
    public String calculate(
            Path file
    ) throws IOException {

        MessageDigest digest;

        try {

            digest = MessageDigest.getInstance(
                    FtpConstants.SHA_256_ALGORITHM
            );

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    e
            );
        }

        try (
                InputStream inputStream =
                        Files.newInputStream(file)
        ) {

            byte[] buffer =
                    new byte[BUFFER_SIZE];

            int read;

            while (
                    (read = inputStream.read(buffer))
                            != -1
            ) {

                digest.update(
                        buffer,
                        0,
                        read
                );
            }
        }

        return toHex(
                digest.digest()
        );
    }

    /**
     * Convert byte[] menjadi hexadecimal.
     */
    private String toHex(
            byte[] bytes
    ) {

        StringBuilder result =
                new StringBuilder(
                        bytes.length * 2
                );

        for (byte value : bytes) {

            result.append(
                    String.format(
                            "%02x",
                            value
                    )
            );
        }

        return result.toString();
    }
}