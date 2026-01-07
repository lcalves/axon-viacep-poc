package com.example.axonviaceppoc.infra.http;

import com.example.axonviaceppoc.domain.port.CepLookupPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.Map;

@Component
public class ViaCepClientAdapter implements CepLookupPort {

  private final WebClient client;
  private final Duration timeout;

  public ViaCepClientAdapter(@Value("${poc.cep.baseUrl}") String baseUrl,
                             @Value("${poc.cep.timeoutMs}") long timeoutMs) {
    this.client = WebClient.builder().baseUrl(baseUrl).build();
    this.timeout = Duration.ofMillis(timeoutMs);
  }

  @Override
  @SuppressWarnings("unchecked")
  public Map<String, Object> lookup(String cep) {
    try {
      return client.get()
          .uri("/ws/{cep}/json/", cep)
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .bodyToMono(Map.class)
          .timeout(timeout)
          .block();
    } catch (WebClientResponseException e) {
      throw new RuntimeException("ViaCEP HTTP error: status=" + e.getRawStatusCode(), e);
    } catch (Exception e) {
      throw new RuntimeException("ViaCEP error: " + e.getMessage(), e);
    }
  }
}
