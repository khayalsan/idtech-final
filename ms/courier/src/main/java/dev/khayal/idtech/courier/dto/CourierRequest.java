package dev.khayal.idtech.courier.dto;

import jakarta.validation.constraints.NotBlank;

public record CourierRequest(
    @NotBlank String name) {
}
