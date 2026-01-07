package com.example.axonviaceppoc.domain.event;

public record EnrichmentFailedEvent(String id, String reason, boolean permanent) {}
