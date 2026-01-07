package com.example.axonviaceppoc.infra.axon.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.Map;

public record ReportEnrichmentSuccessCommand(@TargetAggregateIdentifier String id, String cep) {}
