package com.example.axonviaceppoc.domain.event;

public record CepLookupSucceededEvent(String id, String cep, java.util.Map<String, Object> cepData) {}
