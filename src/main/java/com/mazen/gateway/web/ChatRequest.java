package com.mazen.gateway.web;

import com.mazen.gateway.domain.model.Mode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ChatRequest(@NotBlank(message = "prompt must not be blank") String prompt,
                          @NotNull(message = "mode must not be null") Mode mode) {
}
