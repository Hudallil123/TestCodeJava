package com.example.TestCode.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "app.sftp")
public class SftpProperties {

    @Min(1)
    @Max(65535)
    private int defaultPort = 22;

    @Min(1000)
    private int connectTimeout = 10000;

    @Min(1000)
    private int socketTimeout = 30000;

    @Min(1000)
    private int channelTimeout = 10000;

    @NotBlank
    private String tempDirectory = "/opt/app/sftp/tmp";

    @NotBlank
    private String downloadDirectory = "/opt/app/sftp/files";

    private String knownHosts;

    private boolean strictHostKeyChecking = true;

    @Min(1)
    private int defaultLimitCapacity = 10;

    @Min(1)
    private long maxFileSize = 1073741824L;

    @Min(1024)
    private int bufferSize = 8192;

    private boolean createDirectoryIfNotExists = true;

    @Min(0)
    private int maxRetryAttempts = 3;

    @Min(0)
    private long retryBackoffMs = 1000L;

    private boolean keepAlive = true;

    @Min(1000)
    private int keepAliveIntervalMs = 30000;

    @Min(1)
    private long staleTimeoutMinutes = 30;

    @Min(1)
    private int recoveryBatchSize = 10;
}