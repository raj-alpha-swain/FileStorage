package com.example.FileStorage.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UploadResponse {
    public UploadResponse(boolean b, String string, String originalFilename, String key2) {
    }
    private boolean success;
    private String message;
    private String fileName;
    private String key;
}
