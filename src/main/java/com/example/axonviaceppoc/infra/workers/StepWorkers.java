package com.example.axonviaceppoc.infra.workers;

import com.example.axonviaceppoc.domain.model.ProcessStatus;
import com.example.axonviaceppoc.domain.port.CepLookupPort;
import com.example.axonviaceppoc.domain.port.EnrichmentPort;
import com.example.axonviaceppoc.domain.port.ProcessRepositoryPort;
import com.example.axonviaceppoc.infra.axon.command.ReportCepLookupFailureCommand;
import com.example.axonviaceppoc.infra.axon.command.ReportCepLookupSuccessCommand;
import com.example.axonviaceppoc.infra.axon.command.ReportEnrichmentFailureCommand;
import com.example.axonviaceppoc.infra.axon.command.ReportEnrichmentSuccessCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

@Component
public class StepWorkers {

  private static final Logger log = LoggerFactory.getLogger(StepWorkers.class);

  private final ProcessRepositoryPort repo;
  private final CepLookupPort cepLookup;
  private final EnrichmentPort enrichment;
  private final CommandGateway gateway;

  private final int lockSeconds;
  private final int cepMaxAttempts;
  private final int enrichMaxAttempts;

  private final String lockedBy;

  public StepWorkers(ProcessRepositoryPort repo,
                     CepLookupPort cepLookup,
                     EnrichmentPort enrichment,
                     CommandGateway gateway,
                     @Value("${poc.workers.lockSeconds}") int lockSeconds,
                     @Value("${poc.cep.maxAttempts}") int cepMaxAttempts,
                     @Value("${poc.enrich.maxAttempts}") int enrichMaxAttempts) {
    this.repo = repo;
    this.cepLookup = cepLookup;
    this.enrichment = enrichment;
    this.gateway = gateway;
    this.lockSeconds = lockSeconds;
    this.cepMaxAttempts = cepMaxAttempts;
    this.enrichMaxAttempts = enrichMaxAttempts;
    this.lockedBy = resolveLockedBy();
  }

  private String resolveLockedBy() {
    try {
      return InetAddress.getLocalHost().getHostName();
    } catch (Exception e) {
      return "pod-" + System.currentTimeMillis();
    }
  }

  @Scheduled(fixedDelayString = "${poc.workers.pollDelayMs}")
  public void runCepStep() {
    var now = Instant.now();
    var lockUntil = now.plusSeconds(lockSeconds);

    repo.lockNext(ProcessStatus.CEP_PENDING, now, lockUntil, lockedBy).ifPresent(snapshot -> {
      try {
        int attempt = (snapshot.attemptCep() == null ? 0 : snapshot.attemptCep()) + 1;
        log.info("[CEP] Processing id={} attempt={}", snapshot.id(), attempt);

        Map<String, Object> data = cepLookup.lookup(snapshot.cep());
        Object erro = data.get("erro");
        if (Objects.nonNull(erro) && Boolean.parseBoolean(erro.toString())) {
          repo.saveError(snapshot.id(), "CEP inválido", ProcessStatus.CEP_FAILED);
          gateway.send(new ReportCepLookupFailureCommand(snapshot.id(), snapshot.cep(), "CEP inválido", true));
          return;
        }

        repo.saveCepData(snapshot.id(), data);
        gateway.send(new ReportCepLookupSuccessCommand(snapshot.id(), snapshot.cep(), data));

      } catch (Exception ex) {
        handleCepFailure(snapshot.id(), snapshot.cep(), snapshot.attemptCep(), ex);
      }
    });
  }

  private void handleCepFailure(String id, String cep, Integer currentAttempt, Exception ex) {
    int attempt = (currentAttempt == null ? 0 : currentAttempt) + 1;
    String msg = ex.getMessage();
    boolean permanent = attempt >= cepMaxAttempts;

    if (permanent) {
      repo.saveError(id, "ViaCEP indisponível: " + msg, ProcessStatus.CEP_FAILED);
      gateway.send(new ReportCepLookupFailureCommand(id, cep, msg, true));
      return;
    }

    long backoffSeconds = switch (attempt) {
      case 1 -> 2;
      case 2 -> 5;
      default -> 10;
    };
    repo.bumpCepAttemptAndScheduleNext(id, attempt, Instant.now().plusSeconds(backoffSeconds), "ViaCEP error: " + msg);
    gateway.send(new ReportCepLookupFailureCommand(id, cep, msg, false));
  }

  @Scheduled(fixedDelayString = "${poc.workers.pollDelayMs}")
  public void runEnrichStep() {
    var now = Instant.now();
    var lockUntil = now.plusSeconds(lockSeconds);

    repo.lockNext(ProcessStatus.ENRICH_PENDING, now, lockUntil, lockedBy).ifPresent(snapshot -> {
      int attempt = (snapshot.attemptEnrich() == null ? 0 : snapshot.attemptEnrich()) + 1;
      log.info("[ENRICH] Processing id={} attempt={}", snapshot.id(), attempt);

      try {
        if (snapshot.id().startsWith("ERI")) {
          repo.saveError(snapshot.id(), "Erro irrevogável (regra ERI)", ProcessStatus.FAILED_IRREVERSIBLE);
          gateway.send(new ReportEnrichmentFailureCommand(snapshot.id(), "Regra ERI", true));
          return;
        }

        if (snapshot.id().startsWith("ERR") && attempt < 3) {
          throw new RuntimeException("Falha simulada (regra ERR), tentativa " + attempt);
        }

        Map<String, Object> fake = enrichment.enrich(snapshot.id(), snapshot.cep());
        repo.saveFakeData(snapshot.id(), fake);
          gateway.send(new ReportEnrichmentSuccessCommand(snapshot.id(), snapshot.cep()));

      } catch (Exception ex) {
        handleEnrichFailure(snapshot.id(), attempt, ex);
      }
    });
  }

  private void handleEnrichFailure(String id, int attempt, Exception ex) {
    String msg = ex.getMessage();
    boolean permanent = attempt >= enrichMaxAttempts;

    if (permanent) {
      repo.saveError(id, "Enrichment failed: " + msg, ProcessStatus.ENRICH_FAILED);
      gateway.send(new ReportEnrichmentFailureCommand(id, msg, true));
      return;
    }

    repo.bumpEnrichAttemptAndScheduleNext(id, attempt, Instant.now().plusSeconds(2), "Enrich error: " + msg);
    gateway.send(new ReportEnrichmentFailureCommand(id, msg, false));
  }
}
