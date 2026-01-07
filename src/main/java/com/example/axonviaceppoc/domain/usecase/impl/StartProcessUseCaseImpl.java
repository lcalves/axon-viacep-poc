package com.example.axonviaceppoc.domain.usecase.impl;

import com.example.axonviaceppoc.domain.port.ProcessRepositoryPort;
import com.example.axonviaceppoc.domain.port.StartProcessPort;
import com.example.axonviaceppoc.domain.usecase.StartProcessUseCase;

import java.util.Objects;

public class StartProcessUseCaseImpl implements StartProcessUseCase {

  private final ProcessRepositoryPort repository;
  private final StartProcessPort starter;

  public StartProcessUseCaseImpl(ProcessRepositoryPort repository, StartProcessPort starter) {
    this.repository = Objects.requireNonNull(repository);
    this.starter = Objects.requireNonNull(starter);
  }

  @Override
  public StartResult start(String idempotencyId, String cep) {
    var create = repository.createIfAbsent(idempotencyId, cep);
    if (!create.created()) {
      return new StartResult(true, create.snapshot());
    }

    starter.start(idempotencyId, cep);
    return new StartResult(false, create.snapshot());
  }
}
