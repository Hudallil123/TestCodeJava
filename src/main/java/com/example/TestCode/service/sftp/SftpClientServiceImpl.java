package com.example.TestCode.service.sftp;

import com.example.TestCode.client.SftpSession;
import com.example.TestCode.config.SftpProperties;
import com.example.TestCode.dto.sftp.RemoteFile;
import com.example.TestCode.exception.SftpConnectionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.sshd.client.SshClient;
import org.apache.sshd.client.keyverifier.AcceptAllServerKeyVerifier;
import org.apache.sshd.client.keyverifier.KnownHostsServerKeyVerifier;
import org.apache.sshd.client.session.ClientSession;
import org.apache.sshd.sftp.client.SftpClient;
import org.apache.sshd.sftp.client.SftpClientFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SftpClientServiceImpl implements SftpClientService {

    private final SftpProperties sftpProperties;

    @Override
    public SftpSession connect(
            String host,
            int port,
            String username,
            String password,
            String privateKey,
            String privateKeyPassphrase,
            String knownHosts
    ) {

        SshClient client = createClient(knownHosts);

        try {

            client.start();

            ClientSession session = connectSession(
                    client,
                    host,
                    port,
                    username,
                    password,
                    privateKey,
                    privateKeyPassphrase
            );

            SftpClient sftpClient =
                    SftpClientFactory.instance()
                            .createSftpClient(session);

            log.info(
                    "SFTP connection established host={} port={} username={}",
                    host,
                    port,
                    username
            );

            return new SftpSession(
                    session,
                    sftpClient
            );

        } catch (Exception e) {

            try {
                client.stop();
            } catch (Exception stopException) {
                log.warn(
                        "Failed to stop SFTP client after connection failure",
                        stopException
                );
            }

            throw new SftpConnectionException(
                    "Failed to connect to SFTP server "
                            + host
                            + ":"
                            + port,
                    e
            );
        }
    }

    @Override
    public void testConnection(
            String host,
            int port,
            String username,
            String password,
            String privateKey,
            String privateKeyPassphrase,
            String knownHosts
    ) {

        try (
                SftpSession session =
                        connect(
                                host,
                                port,
                                username,
                                password,
                                privateKey,
                                privateKeyPassphrase,
                                knownHosts
                        )
        ) {

            log.info(
                    "SFTP connection test successful host={} port={}",
                    host,
                    port
            );

        } catch (Exception e) {
            throw new SftpConnectionException(
                    "SFTP connection test failed for "
                            + host
                            + ":"
                            + port,
                    e
            );
        }
    }

    @Override
    public List<RemoteFile> listFiles(
            SftpSession session,
            String remotePath
    ) {

        validateSession(session);

        try {

            List<RemoteFile> result = new ArrayList<>();

            for (SftpClient.DirEntry entry : session.getClient().readDir(remotePath)) {

                if (entry == null) {
                    continue;
                }

                String fileName = entry.getFilename();

                if (".".equals(fileName) || "..".equals(fileName)) {
                    continue;
                }

                SftpClient.Attributes attributes =
                        entry.getAttributes();

                if (attributes == null) {
                    continue;
                }

                if (!attributes.isRegularFile()) {
                    continue;
                }

                String fullRemotePath =
                        buildRemotePath(
                                remotePath,
                                fileName
                        );

                long size = attributes.getSize();

                Instant lastModified = attributes.getModifyTime().toInstant();

                result.add(
                        RemoteFile.builder()
                                .fileName(fileName)
                                .remotePath(fullRemotePath)
                                .size(size)
                                .lastModified(lastModified)
                                .build()
                );
            }

            log.info(
                    "SFTP remote listing completed path={} count={}",
                    remotePath,
                    result.size()
            );

            return result;

        } catch (Exception e) {
            throw new SftpConnectionException(
                    "Failed to list remote directory: "
                            + remotePath,
                    e
            );
        }
    }

    @Override
    public void download(
            SftpSession session,
            String remotePath,
            Path localPath
    ) {

        validateSession(session);

        try {

            Path parent = localPath.getParent();

            if (parent != null && sftpProperties.isCreateDirectoryIfNotExists()) {
                Files.createDirectories(parent);
            }

            try (
                    InputStream inputStream =
                            session.getClient()
                                    .read(remotePath);

                    OutputStream outputStream =
                            Files.newOutputStream(
                                    localPath
                            )
            ) {

                byte[] buffer =
                        new byte[
                                sftpProperties
                                        .getBufferSize()
                                ];

                int read;

                while ((read = inputStream.read(buffer)) != -1) {
                    outputStream.write(
                            buffer,
                            0,
                            read
                    );
                }

                outputStream.flush();
            }

            log.debug(
                    "SFTP download completed remote={} local={}",
                    remotePath,
                    localPath
            );

        } catch (Exception e) {
            throw new SftpConnectionException(
                    "Failed to download remote file: "
                            + remotePath,
                    e
            );
        }
    }

    @Override
    public void delete(
            SftpSession session,
            String remotePath
    ) {

        validateSession(session);

        try {

            session.getClient().remove(remotePath);

            log.info("SFTP remote file deleted path={}", remotePath);

        } catch (Exception e) {
            throw new SftpConnectionException(
                    "Failed to delete remote file: "
                            + remotePath,
                    e
            );
        }
    }

    @Override
    public void move(
            SftpSession session,
            String sourcePath,
            String targetPath
    ) {

        validateSession(session);

        try {

            session.getClient()
                    .rename(
                            sourcePath,
                            targetPath
                    );

            log.info(
                    "SFTP remote file moved source={} target={}",
                    sourcePath,
                    targetPath
            );

        } catch (Exception e) {
            throw new SftpConnectionException(
                    "Failed to move remote file from "
                            + sourcePath
                            + " to "
                            + targetPath,
                    e
            );
        }
    }

    private SshClient createClient(
            String knownHosts
    ) {

        SshClient client = SshClient.setUpDefaultClient();

        configureHostKeyVerification(
                client,
                knownHosts
        );

        return client;
    }

    private ClientSession connectSession(
            SshClient client,
            String host,
            int port,
            String username,
            String password,
            String privateKey,
            String privateKeyPassphrase
    ) throws Exception {

        ClientSession session =
                client.connect(
                                username,
                                host,
                                port
                        )
                        .verify(
                                sftpProperties.getConnectTimeout(),
                                TimeUnit.MILLISECONDS
                        )
                        .getSession();

        configureAuthentication(
                session,
                password,
                privateKey,
                privateKeyPassphrase
        );

        session.auth()
                .verify(
                        sftpProperties.getConnectTimeout(),
                        TimeUnit.MILLISECONDS
                );

        return session;
    }

    private void configureHostKeyVerification(
            SshClient client,
            String knownHosts
    ) {

        String knownHostsPath =
                StringUtils.hasText(knownHosts)
                        ? knownHosts
                        : sftpProperties.getKnownHosts();

        if (!sftpProperties.isStrictHostKeyChecking()) {
            log.warn("Strict host key checking is disabled");
            client.setServerKeyVerifier(AcceptAllServerKeyVerifier.INSTANCE);
            return;
        }

        if (!StringUtils.hasText(knownHostsPath)) {
            throw new SftpConnectionException(
                    "known_hosts must be configured when "
                            + "strictHostKeyChecking=true"
            );
        }

        Path knownHostsFile = Path.of(knownHostsPath);

        if (!Files.exists(knownHostsFile)) {
            throw new SftpConnectionException(
                    "known_hosts file does not exist: "
                            + knownHostsFile
            );
        }

        try {
            KnownHostsServerKeyVerifier verifier =
                    new KnownHostsServerKeyVerifier(
                            AcceptAllServerKeyVerifier.INSTANCE,
                            knownHostsFile
                    );

            client.setServerKeyVerifier(verifier);
        } catch (Exception e) {
            throw new SftpConnectionException(
                    "Failed to configure known_hosts: "
                            + knownHostsFile,
                    e
            );
        }
    }

    private void configureAuthentication(
            ClientSession session,
            String password,
            String privateKey,
            String privateKeyPassphrase
    ) throws Exception {

        boolean hasPassword = StringUtils.hasText(password);

        boolean hasPrivateKey = StringUtils.hasText(privateKey);

        if (!hasPassword && !hasPrivateKey) {
            throw new SftpConnectionException(
                    "No SFTP authentication method configured"
            );
        }

        if (hasPassword) {
            session.addPasswordIdentity(
                    password
            );
        }

        if (hasPrivateKey) {
            Path keyPath =Path.of(privateKey);

            if (!Files.exists(keyPath)) {
                throw new SftpConnectionException(
                        "Private key file does not exist: "
                                + keyPath
                );
            }

            Collection<KeyPair> keyPairs =
                    org.apache.sshd.common.util.security.SecurityUtils
                            .getKeyPairResourceParser()
                            .loadKeyPairs(
                                    session,
                                    keyPath,
                                    org.apache.sshd.common.config.keys.FilePasswordProvider
                                            .of(privateKeyPassphrase)
                            );

            if (keyPairs.isEmpty()) {
                throw new SftpConnectionException(
                        "No private key found: "
                                + keyPath
                );
            }

            for (KeyPair keyPair : keyPairs) {
                session.addPublicKeyIdentity(
                        keyPair
                );
            }
        }
    }

    private void validateSession(
            SftpSession session
    ) {

        if (session == null) {
            throw new SftpConnectionException(
                    "SFTP session is null"
            );
        }

        if (session.getSession() == null) {
            throw new SftpConnectionException(
                    "SFTP client session is null"
            );
        }

        if (session.getClient() == null) {
            throw new SftpConnectionException(
                    "SFTP client is null"
            );
        }
    }

    private String buildRemotePath(
            String directory,
            String fileName
    ) {

        if (directory.endsWith("/")) {
            return directory + fileName;
        }

        return directory + "/" + fileName;
    }
}