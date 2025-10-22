package com.nttdata.bootcamp.laboratorio.webclient;

import java.math.BigDecimal;
import reactor.core.publisher.Mono;

/**
 * Clase RiskRemoteClient.
 *
 * @author NTT Data
 * @version 1.0
 */
public interface RiskRemoteClient {

  Mono<Boolean> isAllowed(String currency, String type, BigDecimal amount);
}
