package com.clouddocs.share;

import com.clouddocs.file.FileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public-links")
@RequiredArgsConstructor
public class PublicLinkController {
  private final ShareService shareService;
  private final com.clouddocs.file.FileService fileService;

  @GetMapping("/{token}")
  public PublicFileResponse metadata(@PathVariable String token) {
    return shareService.publicMetadata(token);
  }

  @GetMapping("/{token}/download")
  public ResponseEntity<byte[]> download(@PathVariable String token) {
    PublicFileResponse metadata = shareService.publicMetadata(token);
    byte[] content = fileService.downloadPublic(shareService.publicObjectKey(token));
    return ResponseEntity.status(HttpStatus.OK)
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + metadata.name() + "\"")
        .contentType(MediaType.parseMediaType(metadata.mimeType()))
        .body(content);
  }
}