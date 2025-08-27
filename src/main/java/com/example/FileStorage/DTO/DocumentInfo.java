package com.example.FileStorage.DTO;

import java.sql.Date;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class DocumentInfo {

    public DocumentInfo(String fileName2, String key2, long size2, java.util.Date lastModified2, String contentType2,
            Object object) {
       
    }
    private String fileName;
    private String key;
    private long size;
    private Date lastModified;
    private String contentType;
    private String downloadUrl;
}
