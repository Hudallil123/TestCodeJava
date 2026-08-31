package com.example.TestCode.service.sftp;

import com.example.TestCode.dto.sftp.FileSelectionResult;
import com.example.TestCode.dto.sftp.RemoteFile;
import com.example.TestCode.util.FilePatternMatcher;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class FileSelectionService {

    public FileSelectionResult select(
            List<RemoteFile> files,
            String filenamePattern,
            int limitCapacity
    ) {

        if (files == null || files.isEmpty()) {

            return FileSelectionResult.builder()
                    .allFiles(List.of())
                    .matchedFiles(List.of())
                    .selectedFiles(List.of())
                    .capacityReached(false)
                    .build();
        }

        List<RemoteFile> matched =
                files.stream()
                        .filter(
                                file ->
                                        FilePatternMatcher.matches(
                                                file.getFileName(),
                                                filenamePattern
                                        )
                        )
                        .sorted(
                                Comparator
                                        .comparing(
                                                RemoteFile::getLastModified,
                                                Comparator.nullsLast(
                                                        Comparator.naturalOrder()
                                                )
                                        )
                                        .thenComparing(
                                                RemoteFile::getFileName,
                                                Comparator.nullsLast(
                                                        Comparator.naturalOrder()
                                                )
                                        )
                        )
                        .toList();

        int safeLimit =
                Math.max(
                        limitCapacity,
                        0
                );

        List<RemoteFile> selected =
                new ArrayList<>(
                        matched.stream()
                                .limit(safeLimit)
                                .toList()
                );

        boolean capacityReached =
                matched.size() > safeLimit;

        return FileSelectionResult.builder()
                .allFiles(files)
                .matchedFiles(matched)
                .selectedFiles(selected)
                .capacityReached(capacityReached)
                .build();
    }
}