package com.graphql.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeleteResponse {
    
    private boolean success;
    private String message;
    private boolean deleted;
    private String timestamp;
    private Integer code;
    
    public static DeleteResponse success(String message) {
        return DeleteResponse.builder()
                .success(true)
                .message(message)
                .deleted(true)
                .code(200)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }
    
    public static DeleteResponse error(String message) {
        return DeleteResponse.builder()
                .success(false)
                .message(message)
                .deleted(false)
                .code(400)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }
    
    public static DeleteResponse notFound(String message) {
        return DeleteResponse.builder()
                .success(false)
                .message(message)
                .deleted(false)
                .code(404)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }
}