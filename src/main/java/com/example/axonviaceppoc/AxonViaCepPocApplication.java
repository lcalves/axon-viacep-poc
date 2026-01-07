package com.example.axonviaceppoc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class AxonViaCepPocApplication {

  public static void main(String[] args) {
    SpringApplication.run(AxonViaCepPocApplication.class, args);
  }
}
