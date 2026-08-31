package com.example.TestCode.dto.sftp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileSelectionResult {

    /**
     * Semua file yang ditemukan dari remote.
     */
    private List<RemoteFile> allFiles;

    /**
     * File yang lolos filename pattern.
     */
    private List<RemoteFile> matchedFiles;

    /**
     * File yang benar-benar dipilih
     * setelah limit_capacity.
     */
    private List<RemoteFile> selectedFiles;

    /**
     * Apakah limit capacity tercapai.
     */
    private boolean capacityReached;
}
