package com.example.axonviaceppoc.domain.port;

import java.util.Map;

public interface EnrichmentPort {
  Map<String, Object> enrich(String id, String cep);
}
