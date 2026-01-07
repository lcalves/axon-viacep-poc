package com.example.axonviaceppoc.app.api;

import com.example.axonviaceppoc.app.api.dto.ProcessResponse;
import com.example.axonviaceppoc.app.api.dto.StartRequest;
import com.example.axonviaceppoc.app.service.PocAppService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/poc")
public class PocController {

  private final PocAppService service;

  public PocController(PocAppService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<ProcessResponse> start(@Valid @RequestBody StartRequest req) {
    var result = service.start(req.id(), req.cep());
    var body = ProcessResponse.from(result.snapshot());

    if (result.alreadyExists()) {
      return ResponseEntity.ok(body);
    }
    return ResponseEntity.accepted().body(body);
  }

  @GetMapping("/{id}")
  public ResponseEntity<ProcessResponse> get(@PathVariable String id) {
    return service.get(id)
        .map(s -> ResponseEntity.ok(ProcessResponse.from(s)))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }
}
