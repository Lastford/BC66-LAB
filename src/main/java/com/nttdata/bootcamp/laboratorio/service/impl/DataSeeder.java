package com.nttdata.bootcamp.laboratorio.service.impl;

import com.nttdata.bootcamp.laboratorio.repository.AccountRepository;
import com.nttdata.bootcamp.laboratorio.repository.RiskRuleRepository;
import com.nttdata.bootcamp.laboratorio.repository.model.Account;
import com.nttdata.bootcamp.laboratorio.repository.model.RiskRule;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * Clase DataSeeder.
 *
 * @author NTT Data
 * @version 1.0
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

  private final RiskRuleRepository riskRepo;
  private final AccountRepository accountRepo;

  @Override
  public void run(String... args) {
    // Bloqueante (JPA)
    riskRepo.save(RiskRule.builder().currency("PEN").maxDebitPerTx(new BigDecimal("1500")).build());
    riskRepo.save(RiskRule.builder().currency("USD").maxDebitPerTx(new BigDecimal("500")).build());
    // Reactivo (Mongo)
    accountRepo.deleteAll()
      .thenMany(Flux.just(
          Account.builder().number("001-0001").holderName("AnaPeru").currency("PEN")
                  .balance(new BigDecimal("2000")).build(),
          Account.builder().number("001-0002").holderName("LuisAcuña").currency("PEN")
                  .balance(new BigDecimal("800")).build()))
      .flatMap(accountRepo::save).blockLast(); // solo para seed en arranque
  }
}
