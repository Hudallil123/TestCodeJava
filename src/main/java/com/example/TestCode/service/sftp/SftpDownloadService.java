package com.example.TestCode.service.sftp;


import com.example.TestCode.dto.sftp.SftpDownloadResponse;

public interface SftpDownloadService {

    SftpDownloadResponse downloadNext();

}