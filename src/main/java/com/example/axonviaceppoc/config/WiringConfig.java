package com.example.axonviaceppoc.config;

import com.example.axonviaceppoc.app.service.PocAppService;
import com.example.axonviaceppoc.domain.port.ProcessRepositoryPort;
import com.example.axonviaceppoc.domain.port.StartProcessPort;
import com.example.axonviaceppoc.domain.usecase.StartProcessUseCase;
import com.example.axonviaceppoc.domain.usecase.impl.StartProcessUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WiringConfig {

  @Bean
  public StartProcessUseCase startProcessUseCase(ProcessRepositoryPort repo, StartProcessPort starter) {
    return new StartProcessUseCaseImpl(repo, starter);
  }

  @Bean
  public PocAppService pocAppService(StartProcessUseCase startUseCase, ProcessRepositoryPort repo) {
    return new PocAppService(startUseCase, repo);
  }
}
