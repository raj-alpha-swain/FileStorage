package com.example.FileStorage.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Getter
@Setter
public class SearchRequest {

    @NonNull
    private String userName;

    @NonNull
    private String searchTerm;
}
