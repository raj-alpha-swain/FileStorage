package com.example.FileStorage.Service;

import java.net.URL;
import java.sql.Date;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
import com.amazonaws.services.s3.model.ListObjectsV2Request;
import com.amazonaws.services.s3.model.ListObjectsV2Result;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.example.FileStorage.DTO.DocumentInfo;
import com.example.FileStorage.DTO.UploadResponse;

public class DocumentStorageService {
    


    private final AmazonS3 s3Client;
    private final String bucketName;
    
    public DocumentStorageService(AmazonS3 s3Client, @Qualifier("bucketName") String bucketName) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
    }

    public List<DocumentInfo> searchFiles(String userName, String searchTerm) {
        try {
            String userPrefix = userName + "/";
            
            ListObjectsV2Request request = new ListObjectsV2Request()
                    .withBucketName(bucketName)
                    .withPrefix(userPrefix)
                    .withMaxKeys(1000);
            
            List<DocumentInfo> documents = new ArrayList<>();
            ListObjectsV2Result result;
            
            do {
                result = s3Client.listObjectsV2(request);
                
                documents.addAll(result.getObjectSummaries().stream()
                        .filter(obj -> obj.getKey().toLowerCase().contains(searchTerm.toLowerCase()))
                        .map(this::convertToDocumentInfo)
                        .collect(Collectors.toList()));
                
                request.setContinuationToken(result.getNextContinuationToken());
            } while (result.isTruncated());
            
    
            
            return documents;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to search files", e);
        }
    }
    
    public String generateDownloadUrl(String userName, String fileName) {
        try {
            String key = userName + "/" + fileName;
            
            if (!s3Client.doesObjectExist(bucketName, key)) {
                throw new RuntimeException("File not found: " + fileName);
            }
            
            GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(bucketName, key)
                    .withMethod(HttpMethod.GET)
                    .withExpiration(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)));
            
            URL url = s3Client.generatePresignedUrl(request);
            
            return url.toString();
            
        } catch (Exception e) {

            throw new RuntimeException("Failed to generate download URL", e);
        }
    }
    
    public UploadResponse uploadFile(String userName, MultipartFile file) {
        try {
            String key = userName + "/" + file.getOriginalFilename();
            
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());
            
            s3Client.putObject(new PutObjectRequest(bucketName, key, file.getInputStream(), metadata));
            
            
            
            return new UploadResponse(true, "File uploaded successfully", 
                    file.getOriginalFilename(), key);
            
        } catch (Exception e) {
            return new UploadResponse(false, "Failed to upload file: " + e.getMessage(), 
                    file.getOriginalFilename(), null);
        }
    }
    
    private DocumentInfo convertToDocumentInfo(S3ObjectSummary obj) {
        String fileName = obj.getKey().substring(obj.getKey().lastIndexOf('/') + 1);
        return new DocumentInfo(
                fileName,
                obj.getKey(),
                obj.getSize(),
                obj.getLastModified(),
                getContentType(fileName),
                null
        );
    }
    
    private String getContentType(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        switch (extension) {
            case "pdf": return "application/pdf";
            case "doc": return "application/msword";
            case "docx": return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "txt": return "text/plain";
            case "jpg": case "jpeg": return "image/jpeg";
            case "png": return "image/png";
            default: return "application/octet-stream";
        }
    }
}
