package com.example.axonviaceppoc.infra.axon.saga;

import com.example.axonviaceppoc.domain.event.*;
import com.example.axonviaceppoc.domain.model.ProcessStatus;
import com.example.axonviaceppoc.domain.port.ProcessRepositoryPort;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;

@Saga
@ProcessingGroup("ProcessSagaProcessor")

public class ProcessSaga {

    private transient ProcessRepositoryPort repository;

    private String id;
    private int enrichAttempts;
    private int cepAttempts;

    public ProcessSaga() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getEnrichAttempts() { return enrichAttempts; }
    public void setEnrichAttempts(int enrichAttempts) { this.enrichAttempts = enrichAttempts; }

    public int getCepAttempts() { return cepAttempts; }
    public void setCepAttempts(int cepAttempts) { this.cepAttempts = cepAttempts; }


    @Autowired
    public void inject(ProcessRepositoryPort repository) {
        this.repository = repository;
    }

    // Iniciando o  fluxo após ser salvo no banco de dados e ser startado pela classe AxonStartProcessAdapter disparando um comando "command de StartProcessCommand"
    @StartSaga
    @SagaEventHandler(associationProperty = "id")
    public void on(ProcessStartedEvent evt) {
        this.id = evt.id();
        repository.markStepPending(id, ProcessStatus.ENRICH_PENDING, Instant.now());
    }

    @SagaEventHandler(associationProperty = "id")
    public void on(CepLookupSucceededEvent evt) {
//    repository.markStepPending(id, ProcessStatus.CEP_PENDING, Instant.now());
        repository.updateStatus(id, ProcessStatus.SUCCESS);
        SagaLifecycle.end();
    }

    @SagaEventHandler(associationProperty = "id")
    public void on(CepLookupFailedEvent evt) {
        if (evt.permanent()) {
            repository.saveError(id, "CEP_FAILED: " + evt.reason(), ProcessStatus.CEP_FAILED);
            SagaLifecycle.end();
        }
    }

    @SagaEventHandler(associationProperty = "id")
    public void on(EnrichmentSucceededEvent evt) {
        System.out.println("passou por aqui");
        repository.markStepPending(id, ProcessStatus.CEP_PENDING, Instant.now());
        System.out.println("passou por aqui 2");
//    repository.updateStatus(id, ProcessStatus.SUCCESS);
//    SagaLifecycle.end();
    }

    @SagaEventHandler(associationProperty = "id")
    public void on(EnrichmentFailedEvent evt) {
        if (evt.permanent()) {
            repository.saveError(id, "ENRICH_FAILED: " + evt.reason(), ProcessStatus.FAILED_IRREVERSIBLE);
            SagaLifecycle.end();
        }
    }


}
