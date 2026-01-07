# Axon + Mongo + ViaCEP POC (Hexagonal)

## What you get
- Controller returns **202** and the flow continues asynchronously.
- Process state is saved in Mongo, so a pod restart does not lose the in-flight request.
- Multi-pod safe workers using a simple Mongo lock (`lockUntil`, `lockedBy`).
- Saga orchestrates state transitions; workers do the HTTP call + retry/backoff and report results back to Axon via commands.

## Run
```bash
docker compose up -d
mvn clean spring-boot:run
```

## Try
Start:
```bash
curl -s -X POST http://localhost:8099/poc \
  -H 'Content-Type: application/json' \
  -d '{"id":"123","cep":"01001000"}'
```

Check:
```bash
curl -s http://localhost:8099/poc/123
```

### Simulated enrichment errors
- `ERI*` -> irrecoverable error in enrichment
- `ERR*` -> fails twice, succeeds on the 3rd attempt

Example:
```bash
curl -s -X POST http://localhost:8099/poc \
  -H 'Content-Type: application/json' \
  -d '{"id":"ERR-1","cep":"01001000"}'
```
