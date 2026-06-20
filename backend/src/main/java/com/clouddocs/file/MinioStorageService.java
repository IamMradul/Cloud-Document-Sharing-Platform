package com.clouddocs.file;

import com.clouddocs.config.AppProperties;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MinioStorageService {
  private final MinioClient minioClient;
  private final AppProperties properties;

  @SneakyThrows
  public String upload(String objectKey, MultipartFile file) {
    try (InputStream inputStream = file.getInputStream()) {
      minioClient.putObject(PutObjectArgs.builder()
          .bucket(properties.minio().bucket())
          .object(objectKey)
          .stream(inputStream, file.getSize(), -1)
          .contentType(file.getContentType())
          .build());
    }
    return objectKey;
  }

  @SneakyThrows
  public String presignedDownload(String objectKey) {
    return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
        .method(Method.GET)
        .bucket(properties.minio().bucket())
        .object(objectKey)
        .expiry(60 * 10)
        .build());
  }

  @SneakyThrows
  public byte[] download(String objectKey) {
    try (InputStream inputStream = minioClient.getObject(GetObjectArgs.builder()
        .bucket(properties.minio().bucket())
        .object(objectKey)
        .build())) {
      return inputStream.readAllBytes();
    }
  }

  @SneakyThrows
  public void delete(String objectKey) {
    minioClient.removeObject(RemoveObjectArgs.builder().bucket(properties.minio().bucket()).object(objectKey).build());
  }

  public String objectKey(UUID ownerId, UUID folderId, String fileName) {
    String safeName = fileName.replaceAll("[^a-zA-Z0-9.\\-]", "_");
    return ownerId + "/" + (folderId == null ? "root" : folderId) + "/" + UUID.randomUUID() + "-" + safeName;
  }
}
