package com.portfolio.llmgateway;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "Message must not be blank")
        @Size(max = 2000, message = "Message must be 2000 characters or fewer")
        String message,

        boolean simulatePrimaryFailure
) {
}