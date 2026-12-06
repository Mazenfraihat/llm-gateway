package com.mazen.gateway.web;

import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "up must not be null") Boolean up) {
}
