package com.nttdata.bootcamp.laboratorio.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Clase SinkConfig.
 *
 * @author NTT Data
 * @version 1.0
 */
@Configuration
class WebClientConfig {

  @Bean
  WebClient riskWebClient() {
    return WebClient.builder().baseUrl("http://localhost:8080/mock/risk").build();
  }
}
