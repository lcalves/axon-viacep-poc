package com.example.axonviaceppoc.domain.port;

import com.example.axonviaceppoc.domain.model.ProcessRecordSnapshot;
import com.example.axonviaceppoc.domain.model.ProcessStatus;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

public interface ProcessRepositoryPort {
  Optional<ProcessRecordSnapshot> findById(String id);

  CreateResult createIfAbsent(String id, String cep);

  void updateStatus(String id, ProcessStatus status);

  void saveCepData(String id, Map<String, Object> cepData);

  void saveFakeData(String id, Map<String, Object> fakeData);

  void saveError(String id, String errorMessage, ProcessStatus status);

  Optional<ProcessRecordSnapshot> lockNext(ProcessStatus status, Instant now, Instant lockUntil, String lockedBy);

  void bumpCepAttemptAndScheduleNext(String id, int attempt, Instant nextAttemptAt, String errorMessage);

  void bumpEnrichAttemptAndScheduleNext(String id, int attempt, Instant nextAttemptAt, String errorMessage);

  void markStepPending(String id, ProcessStatus pendingStatus, Instant nextAttemptAt);

  record CreateResult(boolean created, ProcessRecordSnapshot snapshot) {}
}
