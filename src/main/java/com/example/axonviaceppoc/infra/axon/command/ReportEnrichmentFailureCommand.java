package com.example.axonviaceppoc.infra.axon.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ReportEnrichmentFailureCommand(@TargetAggregateIdentifier String id, String reason, boolean permanent) {}
