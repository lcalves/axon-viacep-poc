package com.example.axonviaceppoc.infra.axon.aggregate;

import com.example.axonviaceppoc.domain.event.*;
import com.example.axonviaceppoc.infra.axon.command.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class ProcessAggregate {

  @AggregateIdentifier
  private String id;
  private String cep;

  protected ProcessAggregate() {}

  @CommandHandler
  public ProcessAggregate(StartProcessCommand cmd) {
    apply(new ProcessStartedEvent(cmd.id(), cmd.cep()));
  }

  @CommandHandler
  public void handle(ReportCepLookupSuccessCommand cmd) {
    apply(new CepLookupSucceededEvent(cmd.id(), cmd.cep(), cmd.cepData() ));
  }

  @CommandHandler
  public void handle(ReportCepLookupFailureCommand cmd) {
    apply(new CepLookupFailedEvent(cmd.id(), cmd.cep(), cmd.reason(), cmd.permanent()));
  }

  @CommandHandler
  public void handle(ReportEnrichmentSuccessCommand cmd) {
    apply(new EnrichmentSucceededEvent(cmd.id(), cmd.cep()));
  }

  @CommandHandler
  public void handle(ReportEnrichmentFailureCommand cmd) {
    apply(new EnrichmentFailedEvent(cmd.id(), cmd.reason(), cmd.permanent()));
  }

  @EventSourcingHandler
  public void on(ProcessStartedEvent evt) {
    this.id = evt.id();
    this.cep = evt.cep();
  }
}
