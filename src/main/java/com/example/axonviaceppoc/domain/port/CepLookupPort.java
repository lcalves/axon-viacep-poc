package com.example.axonviaceppoc.domain.port;

import java.util.Map;

public interface CepLookupPort {
  Map<String, Object> lookup(String cep);
}
