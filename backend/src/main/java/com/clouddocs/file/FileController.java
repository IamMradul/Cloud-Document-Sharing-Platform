package com.clouddocs.file;

import com.clouddocs.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {
  private final AuthService authService;
  private final FileService fileService;

  @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public List<FileResponse> upload(Authentication authentication, @RequestParam(required = false) UUID folderId,
                                   @RequestParam("files") List<MultipartFile> files) {
    return fileService.upload(authService.currentUser(authentication.getName()), folderId, files);
  }

  @GetMapping
  public Page<FileResponse> list(Authentication authentication,
                                 @RequestParam(required = false) UUID folderId,
                                 @RequestParam(defaultValue = "false") boolean deleted,
                                 @RequestParam(required = false) String q,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "20") int size,
                                 @RequestParam(defaultValue = "updatedAt,desc") String sort) {
    String[] sortParts = sort.split(",");
    Sort springSort = Sort.by(Sort.Direction.fromString(sortParts.length > 1 ? sortParts[1] : "desc"), sortParts[0]);
    return fileService.list(authService.currentUser(authentication.getName()), folderId, deleted, q, PageRequest.of(page, size, springSort));
  }

  @GetMapping("/{fileId}")
  public FileMetadataResponse metadata(Authentication authentication, @PathVariable UUID fileId) {
    return fileService.get(authService.currentUser(authentication.getName()), fileId);
  }

  @GetMapping("/{fileId}/download")
  public ResponseEntity<byte[]> download(Authentication authentication, @PathVariable UUID fileId) {
    FileMetadataResponse metadata = fileService.get(authService.currentUser(authentication.getName()), fileId);
    byte[] content = fileService.download(authService.currentUser(authentication.getName()), fileId);
    return ResponseEntity.status(HttpStatus.OK)
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + metadata.name() + "\"")
        .contentType(MediaType.parseMediaType(metadata.mimeType()))
        .body(content);
  }

  @DeleteMapping("/{fileId}")
  public void delete(Authentication authentication, @PathVariable UUID fileId) {
    fileService.softDelete(authService.currentUser(authentication.getName()), fileId);
  }

  @PostMapping("/{fileId}/restore")
  public void restore(Authentication authentication, @PathVariable UUID fileId) {
    fileService.restore(authService.currentUser(authentication.getName()), fileId);
  }

  @DeleteMapping("/{fileId}/permanent")
  public void permanent(Authentication authentication, @PathVariable UUID fileId) {
    fileService.permanentDelete(authService.currentUser(authentication.getName()), fileId);
  }
}
