package com.example.axonviaceppoc.infra.mongo;

import com.example.axonviaceppoc.domain.model.ProcessRecordSnapshot;
import com.example.axonviaceppoc.domain.model.ProcessStatus;
import com.example.axonviaceppoc.domain.port.ProcessRepositoryPort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@Component
public class MongoProcessRepositoryAdapter implements ProcessRepositoryPort {

  private final MongoTemplate template;

  public MongoProcessRepositoryAdapter(MongoTemplate template) {
    this.template = template;
  }

  @Override
  public Optional<ProcessRecordSnapshot> findById(String id) {
    var doc = template.findById(id, ProcessRecordDocument.class);
    return Optional.ofNullable(doc).map(MongoProcessRepositoryAdapter::toSnapshot);
  }

  @Override
  public CreateResult createIfAbsent(String id, String cep) {
    var existing = template.findById(id, ProcessRecordDocument.class);
    if (existing != null) {
      return new CreateResult(false, toSnapshot(existing));
    }

    var now = Instant.now();
    var doc = new ProcessRecordDocument();
    doc.setId(id);
    doc.setCep(cep);
    doc.setStatus(ProcessStatus.STARTED);
    doc.setAttemptCep(0);
    doc.setAttemptEnrich(0);
    doc.setNextAttemptAt(now);
    doc.setCreatedAt(now);
    doc.setUpdatedAt(now);
    template.insert(doc);
    return new CreateResult(true, toSnapshot(doc));
  }

  @Override
  public void updateStatus(String id, ProcessStatus status) {
    var q = Query.query(Criteria.where("_id").is(id));
    var u = new Update().set("status", status).set("updatedAt", Instant.now())
        .unset("lockedBy").unset("lockUntil");
    template.updateFirst(q, u, ProcessRecordDocument.class);
  }

  @Override
  public void saveCepData(String id, Map<String, Object> cepData) {
    var q = Query.query(Criteria.where("_id").is(id));
    var u = new Update().set("cepData", cepData)
        .set("status", ProcessStatus.CEP_OK)
        .set("updatedAt", Instant.now())
        .unset("lockedBy").unset("lockUntil");
    template.updateFirst(q, u, ProcessRecordDocument.class);
  }

  @Override
  public void saveFakeData(String id, Map<String, Object> fakeData) {
    var q = Query.query(Criteria.where("_id").is(id));
    var u = new Update().set("fakeData", fakeData)
        .set("status", ProcessStatus.ENRICH_OK)
        .set("updatedAt", Instant.now())
        .unset("lockedBy").unset("lockUntil");
    template.updateFirst(q, u, ProcessRecordDocument.class);
  }

  @Override
  public void saveError(String id, String errorMessage, ProcessStatus status) {
    var q = Query.query(Criteria.where("_id").is(id));
    var u = new Update().set("errorMessage", errorMessage)
        .set("status", status)
        .set("updatedAt", Instant.now())
        .unset("lockedBy").unset("lockUntil");
    template.updateFirst(q, u, ProcessRecordDocument.class);
  }

  @Override
  public Optional<ProcessRecordSnapshot> lockNext(ProcessStatus status, Instant now, Instant lockUntil, String lockedBy) {
    var criteria = Criteria.where("status").is(status)
        .and("nextAttemptAt").lte(now)
        .andOperator(new Criteria().orOperator(
            Criteria.where("lockUntil").exists(false),
            Criteria.where("lockUntil").lt(now)
        ));

    var q = new Query(criteria).limit(1);

    var u = new Update()
        .set("lockedBy", lockedBy)
        .set("lockUntil", lockUntil)
        .set("updatedAt", now);

    var opts = FindAndModifyOptions.options().returnNew(true);

    var doc = template.findAndModify(q, u, opts, ProcessRecordDocument.class);
    return Optional.ofNullable(doc).map(MongoProcessRepositoryAdapter::toSnapshot);
  }

  @Override
  public void bumpCepAttemptAndScheduleNext(String id, int attempt, Instant nextAttemptAt, String errorMessage) {
    var q = Query.query(Criteria.where("_id").is(id));
    var u = new Update()
        .set("attemptCep", attempt)
        .set("nextAttemptAt", nextAttemptAt)
        .set("errorMessage", errorMessage)
        .set("status", ProcessStatus.CEP_PENDING)
        .set("updatedAt", Instant.now())
        .unset("lockedBy")
        .unset("lockUntil");
    template.updateFirst(q, u, ProcessRecordDocument.class);
  }

  @Override
  public void bumpEnrichAttemptAndScheduleNext(String id, int attempt, Instant nextAttemptAt, String errorMessage) {
    var q = Query.query(Criteria.where("_id").is(id));
    var u = new Update()
        .set("attemptEnrich", attempt)
        .set("nextAttemptAt", nextAttemptAt)
        .set("errorMessage", errorMessage)
        .set("status", ProcessStatus.ENRICH_PENDING)
        .set("updatedAt", Instant.now())
        .unset("lockedBy")
        .unset("lockUntil");
    template.updateFirst(q, u, ProcessRecordDocument.class);
  }

  @Override
  public void markStepPending(String id, ProcessStatus pendingStatus, Instant nextAttemptAt) {
    var q = Query.query(Criteria.where("_id").is(id));
    var u = new Update()
        .set("status", pendingStatus)
        .set("nextAttemptAt", nextAttemptAt)
        .set("updatedAt", Instant.now())
        .unset("lockedBy")
        .unset("lockUntil");
    template.updateFirst(q, u, ProcessRecordDocument.class);
  }

  private static ProcessRecordSnapshot toSnapshot(ProcessRecordDocument d) {
    return new ProcessRecordSnapshot(
        d.getId(),
        d.getCep(),
        d.getStatus(),
        d.getAttemptCep(),
        d.getAttemptEnrich(),
        d.getCreatedAt(),
        d.getUpdatedAt(),
        d.getCepData(),
        d.getFakeData(),
        d.getErrorMessage()
    );
  }
}
