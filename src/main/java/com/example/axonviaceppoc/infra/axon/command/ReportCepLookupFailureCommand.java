package com.example.axonviaceppoc.infra.axon.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ReportCepLookupFailureCommand(@TargetAggregateIdentifier String id, String cep, String reason, boolean permanent) {}
