package com.example.axonviaceppoc.infra.axon;

import com.example.axonviaceppoc.domain.port.StartProcessPort;
import com.example.axonviaceppoc.infra.axon.command.StartProcessCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Component;

@Component
public class AxonStartProcessAdapter implements StartProcessPort {

  private final CommandGateway gateway;

  public AxonStartProcessAdapter(CommandGateway gateway) {
    this.gateway = gateway;
  }

  @Override
  public void start(String id, String cep) {
    gateway.send(new StartProcessCommand(id, cep));
  }
}
