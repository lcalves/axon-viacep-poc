package com.example.axonviaceppoc.app.api.dto;

import com.example.axonviaceppoc.domain.model.ProcessRecordSnapshot;

public record ProcessResponse(
    String id,
    String cep,
    String status,
    Integer attemptCep,
    Integer attemptEnrich,
    Object cepData,
    Object fakeData,
    String errorMessage
) {
  public static ProcessResponse from(ProcessRecordSnapshot s) {
    return new ProcessResponse(
        s.id(),
        s.cep(),
        s.status().name(),
        s.attemptCep(),
        s.attemptEnrich(),
        s.cepData(),
        s.fakeData(),
        s.errorMessage()
    );
  }
}
