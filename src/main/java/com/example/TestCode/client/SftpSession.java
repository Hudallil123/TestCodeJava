package com.example.TestCode.client;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.sshd.client.session.ClientSession;
import org.apache.sshd.sftp.client.SftpClient;

import java.io.IOException;

@Slf4j
@Getter
public class SftpSession implements AutoCloseable {

    private final ClientSession session;

    private final SftpClient client;

    public SftpSession(
            ClientSession session,
            SftpClient client
    ) {
        this.session = session;
        this.client = client;
    }

    @Override
    public void close() {

        if (client != null) {

            try {

                client.close();

            } catch (IOException e) {

                log.warn(
                        "Failed to close SFTP client",
                        e
                );
            }
        }

        if (session != null) {

            try {

                session.close();

            } catch (IOException e) {

                log.warn(
                        "Failed to close SFTP session",
                        e
                );
            }
        }
    }
}