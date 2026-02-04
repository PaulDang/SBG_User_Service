package com.example.sbg.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordVerificationResponse {
    private boolean valid;
    private String message;
    private UserResponse user;
}
