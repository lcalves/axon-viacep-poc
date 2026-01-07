package com.example.axonviaceppoc.config;

import com.mongodb.client.MongoClient;
import org.axonframework.eventsourcing.eventstore.EventStorageEngine;
import org.axonframework.extensions.mongo.MongoTemplate;
import org.axonframework.extensions.mongo.eventhandling.saga.repository.MongoSagaStore;
import org.axonframework.extensions.mongo.eventsourcing.eventstore.MongoEventStorageEngine;
import org.axonframework.extensions.mongo.eventsourcing.tokenstore.MongoTokenStore;
import org.axonframework.modelling.saga.repository.SagaStore;
import org.axonframework.serialization.Serializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.axonframework.extensions.mongo.spring.SpringMongoTemplate;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;


@Configuration
public class AxonMongoConfig {


  /**
   * Axon vai usar o DB "axon" (separado do seu DB principal, se quiser).
   */
  @Bean
  public MongoTemplate axonMongoTemplate(MongoClient mongoClient) {
    MongoDatabaseFactory axonFactory = new SimpleMongoClientDatabaseFactory(mongoClient, "axon");
    return SpringMongoTemplate.builder()
            .factory(axonFactory)
            .build();
  }



  @Bean
  public EventStorageEngine eventStorageEngine(MongoTemplate axonMongoTemplate,  @Qualifier("eventSerializer")Serializer eventSerializer) {
    return MongoEventStorageEngine.builder()
            .mongoTemplate(axonMongoTemplate)
            .eventSerializer(eventSerializer)
            .snapshotSerializer(eventSerializer) // <- essencial
            .build();
  }

  @Bean
  public MongoTokenStore tokenStore(MongoTemplate axonMongoTemplate, Serializer serializer) {
    return MongoTokenStore.builder()
        .mongoTemplate(axonMongoTemplate)
        .serializer(serializer)
        .build();
  }


  @Bean
  public SagaStore<Object> sagaStore(MongoTemplate axonMongoTemplate,  Serializer serializer) {
    return MongoSagaStore.builder()
            .mongoTemplate(axonMongoTemplate)
            .serializer(serializer)
            .build();
  }
}
