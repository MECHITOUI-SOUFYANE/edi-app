package org.local.edi.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ApiError {

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    private int status;             // HTTP status code
    private String error;           // short status text (e.g. "Bad Request")
    private String message;         // explicated message for client
    private String path;            // request URI
    private List<String> details;   // optional extra details (validation errors, etc.)
}
