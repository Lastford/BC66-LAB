package com.nttdata.bootcamp.laboratorio.service.impl;

import com.nttdata.bootcamp.laboratorio.repository.RiskRuleRepository;
import com.nttdata.bootcamp.laboratorio.repository.model.RiskRule;
import com.nttdata.bootcamp.laboratorio.service.RiskService;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Clase RiskServiceImpl.
 *
 * @author NTT Data
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class RiskServiceImpl implements RiskService {

  private final RiskRuleRepository riskRepo;

  @Override
  public Mono<Boolean> isAllowed(String currency, String type, BigDecimal amount) {
    return Mono.fromCallable(() -> riskRepo.findFirstByCurrency(currency)
             .map(RiskRule::getMaxDebitPerTx)
             .orElse(new BigDecimal("0")))
      .subscribeOn(Schedulers.boundedElastic()) // bloqueante a elastic
      .map(max -> {
        if ("DEBIT".equalsIgnoreCase(type)) {
          return amount.compareTo(max) <= 0;
        }
        return true;
      });
  }
}
