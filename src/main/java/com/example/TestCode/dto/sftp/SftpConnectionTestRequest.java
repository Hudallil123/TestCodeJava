package com.example.TestCode.dto.sftp;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SftpConnectionTestRequest {

    @NotBlank
    private String host;

    @Min(1)
    @Max(65535)
    private Integer port;

    @NotBlank
    private String username;

    private String password;

    private String privateKey;

    private String privateKeyPassphrase;

    private String knownHosts;
}
