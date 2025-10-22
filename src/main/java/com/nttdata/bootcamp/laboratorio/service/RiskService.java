package com.nttdata.bootcamp.laboratorio.service;

import java.math.BigDecimal;
import reactor.core.publisher.Mono;

/**
 * Clase RiskService.
 *
 * @author NTT Data
 * @version 1.0
 */
public interface RiskService {

  Mono<Boolean> isAllowed(String currency, String type, BigDecimal amount);
}
