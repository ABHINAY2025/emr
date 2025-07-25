package com.fisec_sse.exception;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {
    private boolean error;
    private String message;
    private String code;
    private String timestamp;
    private Map<String, Object> details;
}
