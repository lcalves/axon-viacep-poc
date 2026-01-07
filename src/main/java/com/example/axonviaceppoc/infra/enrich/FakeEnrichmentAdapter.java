package com.example.axonviaceppoc.infra.enrich;

import com.example.axonviaceppoc.domain.port.EnrichmentPort;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class FakeEnrichmentAdapter implements EnrichmentPort {

  @Override
  public Map<String, Object> enrich(String id, String cep) {
    Map<String, Object> out = new HashMap<>();
    out.put("fakeId", UUID.randomUUID().toString());
    out.put("score", Math.abs(id.hashCode()) % 100);
    out.put("enrichedAt", Instant.now().toString());
    out.put("cep", cep);
    return out;
  }
}
