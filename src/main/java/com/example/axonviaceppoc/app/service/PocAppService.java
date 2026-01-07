package com.example.axonviaceppoc.app.service;

import com.example.axonviaceppoc.domain.port.ProcessRepositoryPort;
import com.example.axonviaceppoc.domain.usecase.StartProcessUseCase;

import java.util.Objects;
import java.util.Optional;

public class PocAppService {

  private final StartProcessUseCase startUseCase;
  private final ProcessRepositoryPort repository;

  public PocAppService(StartProcessUseCase startUseCase, ProcessRepositoryPort repository) {
    this.startUseCase = Objects.requireNonNull(startUseCase);
    this.repository = Objects.requireNonNull(repository);
  }

  public StartProcessUseCase.StartResult start(String id, String cep) {
    return startUseCase.start(id, cep);
  }

  public Optional<com.example.axonviaceppoc.domain.model.ProcessRecordSnapshot> get(String id) {
    return repository.findById(id);
  }
}
