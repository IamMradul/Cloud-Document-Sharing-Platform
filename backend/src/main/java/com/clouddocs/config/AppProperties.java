package com.clouddocs.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
    Cors cors,
    Jwt jwt,
    Minio minio,
    Storage storage
) {
  public record Cors(String allowedOrigins) {}
  public record Jwt(String secret, long accessMinutes, long refreshDays) {}
  public record Minio(String url, String accessKey, String secretKey, String bucket) {}
  public record Storage(long quotaBytes) {}
}
