package com.example.axonviaceppoc.infra.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProcessRecordMongoRepository extends MongoRepository<ProcessRecordDocument, String> {
}
