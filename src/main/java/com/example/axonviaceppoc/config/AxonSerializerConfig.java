package com.example.axonviaceppoc.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.axonframework.serialization.Serializer;
import org.axonframework.serialization.json.JacksonSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AxonSerializerConfig {

  @Bean(name = "eventSerializer")
  @Primary
  public Serializer eventSerializer(ObjectMapper objectMapper) {
    return JacksonSerializer.builder()
        .objectMapper(objectMapper)
        .build();
  }


  @Bean(name = "messageSerializer")
  public Serializer messageSerializer(ObjectMapper objectMapper) {
    return JacksonSerializer.builder()
        .objectMapper(objectMapper)
        .build();
  }

  @Bean(name = "generalSerializer")
  public Serializer generalSerializer(ObjectMapper objectMapper) {
    return JacksonSerializer.builder()
        .objectMapper(objectMapper)
        .build();
  }
}
