package com.example.TestCode.util;

import lombok.experimental.UtilityClass;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;

@UtilityClass
public class FilePatternMatcher {

    /**
     * Check apakah filename sesuai dengan pattern.
     *
     * Pattern menggunakan glob.
     *
     * Contoh:
     *
     * *.csv
     * PAYMENT_*.csv
     * REPORT_????.txt
     */
    public boolean matches(
            String fileName,
            String pattern
    ) {

        if (fileName == null || fileName.isBlank()) {
            return false;
        }

        /*
         * Jika pattern kosong/null,
         * anggap semua file match.
         */
        if (pattern == null || pattern.isBlank()) {
            return true;
        }

        PathMatcher matcher =
                FileSystems.getDefault()
                        .getPathMatcher(
                                "glob:" + pattern
                        );

        return matcher.matches(
                Path.of(fileName)
        );
    }
}