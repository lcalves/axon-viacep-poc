package com.example.axonviaceppoc.domain.usecase;

import com.example.axonviaceppoc.domain.model.ProcessRecordSnapshot;
import com.example.axonviaceppoc.domain.model.ProcessStatus;
import com.example.axonviaceppoc.domain.port.ProcessRepositoryPort;
import com.example.axonviaceppoc.domain.port.StartProcessPort;
import com.example.axonviaceppoc.domain.usecase.impl.StartProcessUseCaseImpl;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class StartProcessUseCaseTest {

  @Test
  void returnsExistingWhenAlreadyExists() {
    ProcessRepositoryPort repo = new ProcessRepositoryPort() {
      @Override public Optional<ProcessRecordSnapshot> findById(String id) { return Optional.empty(); }
      @Override public CreateResult createIfAbsent(String id, String cep) {
        return new CreateResult(false, new ProcessRecordSnapshot(id, cep, ProcessStatus.STARTED, 0, 0, Instant.now(), Instant.now(), Map.of(), Map.of(), null));
      }
      @Override public void updateStatus(String id, ProcessStatus status) {}
      @Override public void saveCepData(String id, Map<String, Object> cepData) {}
      @Override public void saveFakeData(String id, Map<String, Object> fakeData) {}
      @Override public void saveError(String id, String errorMessage, ProcessStatus status) {}
      @Override public Optional<ProcessRecordSnapshot> lockNext(ProcessStatus status, Instant now, Instant lockUntil, String lockedBy) { return Optional.empty(); }
      @Override public void bumpCepAttemptAndScheduleNext(String id, int attempt, Instant nextAttemptAt, String errorMessage) {}
      @Override public void bumpEnrichAttemptAndScheduleNext(String id, int attempt, Instant nextAttemptAt, String errorMessage) {}
      @Override public void markStepPending(String id, ProcessStatus pendingStatus, Instant nextAttemptAt) {}
    };

    AtomicBoolean started = new AtomicBoolean(false);
    StartProcessPort starter = (id, cep) -> started.set(true);

    var uc = new StartProcessUseCaseImpl(repo, starter);
    var r = uc.start("ID1", "01001000");

    assertTrue(r.alreadyExists());
    assertFalse(started.get());
  }

  @Test
  void startsWhenCreated() {
    ProcessRepositoryPort repo = new ProcessRepositoryPort() {
      @Override public Optional<ProcessRecordSnapshot> findById(String id) { return Optional.empty(); }
      @Override public CreateResult createIfAbsent(String id, String cep) {
        return new CreateResult(true, new ProcessRecordSnapshot(id, cep, ProcessStatus.STARTED, 0, 0, Instant.now(), Instant.now(), null, null, null));
      }
      @Override public void updateStatus(String id, ProcessStatus status) {}
      @Override public void saveCepData(String id, Map<String, Object> cepData) {}
      @Override public void saveFakeData(String id, Map<String, Object> fakeData) {}
      @Override public void saveError(String id, String errorMessage, ProcessStatus status) {}
      @Override public Optional<ProcessRecordSnapshot> lockNext(ProcessStatus status, Instant now, Instant lockUntil, String lockedBy) { return Optional.empty(); }
      @Override public void bumpCepAttemptAndScheduleNext(String id, int attempt, Instant nextAttemptAt, String errorMessage) {}
      @Override public void bumpEnrichAttemptAndScheduleNext(String id, int attempt, Instant nextAttemptAt, String errorMessage) {}
      @Override public void markStepPending(String id, ProcessStatus pendingStatus, Instant nextAttemptAt) {}
    };

    AtomicBoolean started = new AtomicBoolean(false);
    StartProcessPort starter = (id, cep) -> started.set(true);

    var uc = new StartProcessUseCaseImpl(repo, starter);
    var r = uc.start("ID2", "01001000");

    assertFalse(r.alreadyExists());
    assertTrue(started.get());
  }
}
