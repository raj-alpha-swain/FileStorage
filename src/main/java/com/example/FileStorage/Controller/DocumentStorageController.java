package com.example.FileStorage.Controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.FileStorage.DTO.DocumentInfo;
import com.example.FileStorage.DTO.SearchRequest;
import com.example.FileStorage.DTO.UploadResponse;
import com.example.FileStorage.Service.DocumentStorageService;

public class DocumentStorageController {

    private final DocumentStorageService storageService;

    public DocumentStorageController(DocumentStorageService storageService) {
        this.storageService = storageService;
    }

    @GetMapping("/search")
    public ResponseEntity<List<DocumentInfo>> searchFiles(
            @RequestParam String userName,
            @RequestParam String searchTerm) {

        List<DocumentInfo> documents = storageService.searchFiles(userName, searchTerm);
        return ResponseEntity.ok(documents);
    }

    @PostMapping("/search")
    public ResponseEntity<List<DocumentInfo>> searchFilesPost(@RequestBody SearchRequest request) {

        List<DocumentInfo> documents = storageService.searchFiles(request.getUserName(), request.getSearchTerm());
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/download")
    public ResponseEntity<Map<String, String>> downloadFile(
            @RequestParam String userName,
            @RequestParam String fileName) {

        String downloadUrl = storageService.generateDownloadUrl(userName, fileName);

        Map<String, String> response = new HashMap<>();
        response.put("downloadUrl", downloadUrl);
        response.put("fileName", fileName);
        response.put("expiresIn", "1 hour");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload")
    public ResponseEntity<UploadResponse> uploadFile(
            @RequestParam String userName,
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new UploadResponse(false, "File is empty", null, null));
        }
        UploadResponse response = storageService.uploadFile(userName, file);

        return response.isSuccess() ? ResponseEntity.ok(response)
                : ResponseEntity.status(HttpStatus.SC_BAD_REQUEST).body(response);
    }
}
