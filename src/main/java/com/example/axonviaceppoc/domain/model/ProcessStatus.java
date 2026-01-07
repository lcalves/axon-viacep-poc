package com.example.axonviaceppoc.domain.model;

public enum ProcessStatus {
  STARTED,
  CEP_PENDING,
  CEP_OK,
  CEP_FAILED,
  ENRICH_PENDING,
  ENRICH_OK,
  ENRICH_FAILED,
  SUCCESS,
  FAILED_IRREVERSIBLE
}
