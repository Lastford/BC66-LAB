package com.nttdata.bootcamp.laboratorio.config;

import com.nttdata.bootcamp.laboratorio.repository.model.Transaction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Sinks;

/**
 * Clase SinkConfig.
 *
 * @author NTT Data
 * @version 1.0
 */
@Configuration
class SinkConfig {

  /**
   * txSink.
   */
  @Bean
  public Sinks.Many<Transaction> txSink() {
    return Sinks.many().multicast().onBackpressureBuffer();
  }
}