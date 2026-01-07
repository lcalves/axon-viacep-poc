package com.example.axonviaceppoc.infra.axon.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record StartProcessCommand(@TargetAggregateIdentifier String id, String cep) {}
