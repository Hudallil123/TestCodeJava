package com.example.TestCode.controller;

import com.example.TestCode.constant.MessageConstants;
import com.example.TestCode.dto.ApiResponse;
import com.example.TestCode.dto.sftp.SftpConnectionTestRequest;
import com.example.TestCode.dto.sftp.SftpDownloadResponse;
import com.example.TestCode.service.sftp.SftpDownloadService;
import com.example.TestCode.service.sftp.SftpTestConnectionService;
import com.example.TestCode.util.ApiResponseUtil;
import com.example.TestCode.util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sftp")
@RequiredArgsConstructor
public class SftpController {

    private final SftpDownloadService sftpDownloadService;

    private final SftpTestConnectionService sftpTestConnectionService;

    @PostMapping("/test-connection")
    public ResponseEntity<ApiResponse<Void>> testConnection(
            @RequestBody SftpConnectionTestRequest request
    ) {

        sftpTestConnectionService.testConnection(request);

        return ApiResponseUtil.success(null,"SFTP connection successful");
    }

    @PostMapping("/download")
    public ResponseEntity<ApiResponse<SftpDownloadResponse>> download() {

        SftpDownloadResponse response = sftpDownloadService.downloadNext();

        return ApiResponseUtil.success(response,"SFTP download process completed");
    }
}
