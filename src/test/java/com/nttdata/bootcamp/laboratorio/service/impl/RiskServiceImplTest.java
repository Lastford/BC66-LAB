package com.nttdata.bootcamp.laboratorio.service.impl;

import com.nttdata.bootcamp.laboratorio.service.RiskService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

@SpringBootTest
class RiskServiceImplTest {

  @Autowired
  RiskService riskService;

  @Test
  void allowsDebitUnderLimit() {

    StepVerifier.create(riskService.isAllowed("PEN", "DEBIT", new BigDecimal("100")))
      .expectNext(true).verifyComplete();
  }
}
