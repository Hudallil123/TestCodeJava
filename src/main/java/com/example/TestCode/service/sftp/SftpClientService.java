package com.example.TestCode.service.sftp;

import com.example.TestCode.client.SftpSession;
import com.example.TestCode.dto.sftp.RemoteFile;

import java.nio.file.Path;
import java.util.List;

public interface SftpClientService {

    SftpSession connect(
            String host,
            int port,
            String username,
            String password,
            String privateKey,
            String privateKeyPassphrase,
            String knownHosts
    );

    List<RemoteFile> listFiles(
            SftpSession session,
            String remotePath
    );

    void download(
            SftpSession session,
            String remotePath,
            Path localPath
    );

    void delete(
            SftpSession session,
            String remotePath
    );

    void move(
            SftpSession session,
            String sourcePath,
            String targetPath
    );

    void testConnection(
            String host,
            int port,
            String username,
            String password,
            String privateKey,
            String privateKeyPassphrase,
            String knownHosts
    );
}