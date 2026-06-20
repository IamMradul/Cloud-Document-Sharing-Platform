package com.clouddocs.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartupRunner implements CommandLineRunner {
  private final MinioClient minioClient;
  private final AppProperties properties;

  @Override
  @SneakyThrows
  public void run(String... args) {
    boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(properties.minio().bucket()).build());
    if (!exists) {
      minioClient.makeBucket(MakeBucketArgs.builder().bucket(properties.minio().bucket()).build());
    }
  }
}
