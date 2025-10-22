package com.nttdata.bootcamp.laboratorio.config;

import org.apache.logging.log4j.ThreadContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Clase LogContext.
 *
 * @author NTT Data
 * @version 1.0
 */
@Component
public class LogContext {

  /**
   * Entrada.
   *
   * @param mono argumento de entrada Mono
   */
  public <T> Mono<T> withMdc(Mono<T> mono) {
    return mono.deferContextual(ctx -> {
      String corr = ctx.getOrDefault("corrId", "na");
      ThreadContext.put("corrId", corr);
      return mono.doFinally(sig -> ThreadContext.remove("corrId"));
    });
  }
}
