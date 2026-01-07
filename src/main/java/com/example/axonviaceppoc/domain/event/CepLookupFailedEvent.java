package com.example.axonviaceppoc.domain.event;

public record CepLookupFailedEvent(String id, String cep, String reason, boolean permanent) {}
