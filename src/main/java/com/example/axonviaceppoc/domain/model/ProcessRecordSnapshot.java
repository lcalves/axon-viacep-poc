package com.example.axonviaceppoc.domain.model;

import java.time.Instant;
import java.util.Map;

public record ProcessRecordSnapshot(
    String id,
    String cep,
    ProcessStatus status,
    Integer attemptCep,
    Integer attemptEnrich,
    Instant createdAt,
    Instant updatedAt,
    Map<String, Object> cepData,
    Map<String, Object> fakeData,
    String errorMessage
) {}
