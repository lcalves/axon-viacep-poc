package com.example.axonviaceppoc.domain.usecase;

import com.example.axonviaceppoc.domain.model.ProcessRecordSnapshot;

public interface StartProcessUseCase {
  StartResult start(String idempotencyId, String cep);

  record StartResult(boolean alreadyExists, ProcessRecordSnapshot snapshot) {}
}
