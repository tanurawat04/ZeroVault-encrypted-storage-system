package com.zerovault.controller;

import com.zerovault.dto.FileInfoResponse;
import com.zerovault.service.DownloadedFile;
import com.zerovault.service.FileStorageService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<FileInfoResponse> upload(
        @RequestParam("file") MultipartFile file,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(fileStorageService.upload(file, userDetails.getUsername()));
    }

    @GetMapping
    public ResponseEntity<List<FileInfoResponse>> listFiles(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(fileStorageService.listFiles(userDetails.getUsername()));
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<byte[]> download(
        @PathVariable Long fileId,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        DownloadedFile file = fileStorageService.download(fileId, userDetails.getUsername());

        MediaType mediaType = file.contentType() == null
            ? MediaType.APPLICATION_OCTET_STREAM
            : MediaType.parseMediaType(file.contentType());

        return ResponseEntity.ok()
            .contentType(mediaType)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename(file.originalName())
                .build()
                .toString())
            .body(file.data());
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> delete(
        @PathVariable Long fileId,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        fileStorageService.delete(fileId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
