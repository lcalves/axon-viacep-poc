package com.example.axonviaceppoc.infra.axon.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ReportCepLookupSuccessCommand(@TargetAggregateIdentifier String id, String cep, java.util.Map<String, Object> cepData) {}
