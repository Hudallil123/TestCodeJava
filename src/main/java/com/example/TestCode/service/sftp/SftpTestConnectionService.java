package com.example.TestCode.service.sftp;

import com.example.TestCode.client.SftpSession;
import com.example.TestCode.config.SftpProperties;
import com.example.TestCode.dto.sftp.SftpConnectionTestRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class SftpTestConnectionService {

    private final SftpClientService sftpClientService;

    private final SftpProperties sftpProperties;

    public void testConnection(
            SftpConnectionTestRequest request
    ) {

        int port =
                request.getPort() != null
                        ? request.getPort()
                        : sftpProperties.getDefaultPort();

        String knownHosts =
                StringUtils.hasText(
                        request.getKnownHosts()
                )
                        ? request.getKnownHosts()
                        : sftpProperties.getKnownHosts();

        try (
                SftpSession ignored =
                        sftpClientService.connect(
                                request.getHost(),
                                port,
                                request.getUsername(),
                                request.getPassword(),
                                request.getPrivateKey(),
                                request.getPrivateKeyPassphrase(),
                                knownHosts
                        )
        ) {

            // Connection successful.
        }
    }
}
