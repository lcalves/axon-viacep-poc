package com.example.axonviaceppoc.infra.mongo;

import com.example.axonviaceppoc.domain.model.ProcessStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Document("process_records")
public class ProcessRecordDocument {

  @Id
  private String id;

  private String cep;

  @Indexed
  private ProcessStatus status;

  private Integer attemptCep;
  private Integer attemptEnrich;

  private Instant nextAttemptAt;

  private String lockedBy;
  private Instant lockUntil;

  private Instant createdAt;
  private Instant updatedAt;

  private Map<String, Object> cepData;
  private Map<String, Object> fakeData;

  private String errorMessage;

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }

  public String getCep() { return cep; }
  public void setCep(String cep) { this.cep = cep; }

  public ProcessStatus getStatus() { return status; }
  public void setStatus(ProcessStatus status) { this.status = status; }

  public Integer getAttemptCep() { return attemptCep; }
  public void setAttemptCep(Integer attemptCep) { this.attemptCep = attemptCep; }

  public Integer getAttemptEnrich() { return attemptEnrich; }
  public void setAttemptEnrich(Integer attemptEnrich) { this.attemptEnrich = attemptEnrich; }

  public Instant getNextAttemptAt() { return nextAttemptAt; }
  public void setNextAttemptAt(Instant nextAttemptAt) { this.nextAttemptAt = nextAttemptAt; }

  public String getLockedBy() { return lockedBy; }
  public void setLockedBy(String lockedBy) { this.lockedBy = lockedBy; }

  public Instant getLockUntil() { return lockUntil; }
  public void setLockUntil(Instant lockUntil) { this.lockUntil = lockUntil; }

  public Instant getCreatedAt() { return createdAt; }
  public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

  public Instant getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

  public Map<String, Object> getCepData() { return cepData; }
  public void setCepData(Map<String, Object> cepData) { this.cepData = cepData; }

  public Map<String, Object> getFakeData() { return fakeData; }
  public void setFakeData(Map<String, Object> fakeData) { this.fakeData = fakeData; }

  public String getErrorMessage() { return errorMessage; }
  public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
