package com.example.axonviaceppoc.app.api.dto;

import jakarta.validation.constraints.NotBlank;

public record StartRequest(
    @NotBlank String id,
    @NotBlank String cep
) {}
