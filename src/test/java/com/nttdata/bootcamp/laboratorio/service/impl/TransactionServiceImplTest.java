package com.nttdata.bootcamp.laboratorio.service.impl;

import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.laboratorio.repository.AccountRepository;
import com.nttdata.bootcamp.laboratorio.repository.TransactionRepository;
import com.nttdata.bootcamp.laboratorio.repository.model.Account;
import com.nttdata.bootcamp.laboratorio.repository.model.Transaction;
import com.nttdata.bootcamp.laboratorio.service.RiskService;
import com.nttdata.bootcamp.laboratorio.service.dto.CreateTxRequest;
import com.nttdata.bootcamp.laboratorio.service.exception.BusinessException;
import com.nttdata.bootcamp.laboratorio.webclient.RiskRemoteClient;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

  @Mock
  AccountRepository accountRepo;

  @Mock
  TransactionRepository txRepo;

  @Mock
  RiskService riskService;

  @Mock
  RiskRemoteClient riskRemoteClient;

  Sinks.Many<Transaction> txSink;

  TransactionServiceImpl service;

  @BeforeEach
  void setup() {
    txSink = Sinks.many().multicast().onBackpressureBuffer();
    service = new TransactionServiceImpl(accountRepo, txRepo,
            riskService, txSink, riskRemoteClient);
  }

  @Test
  void create_success_shouldReturnTransaction() {
    String accNum = "ACC123";
    BigDecimal amount = BigDecimal.valueOf(150);
    CreateTxRequest req = new CreateTxRequest();
    req.setAccountNumber(accNum);
    req.setAmount(amount);
    req.setType("DEBIT");

    Account acc = new Account();
    acc.setId("acc-1");
    acc.setNumber(accNum);
    acc.setCurrency("USD");
    acc.setBalance(BigDecimal.valueOf(200));

    Transaction savedTx = Transaction.builder()
            .id("tx-1")
            .accountId(acc.getId())
            .type("DEBIT")
            .amount(amount)
            .timestamp(Instant.now())
            .status("OK")
            .build();

    when(accountRepo.findByNumber(accNum)).thenReturn(Mono.just(acc));
    when(riskRemoteClient.isAllowed(acc.getCurrency(), req.getType(), amount))
            .thenReturn(Mono.just(true));
    when(riskService.isAllowed(acc.getCurrency(), "DEBIT", amount)).thenReturn(Mono.just(true));
    when(accountRepo.save(ArgumentMatchers.any(Account.class)))
            .thenAnswer(inv -> Mono.just(inv.getArgument(0)));
    when(txRepo.save(ArgumentMatchers.any(Transaction.class))).thenReturn(Mono.just(savedTx));

    StepVerifier.create(service.create(req))
            .assertNext(tx -> {
              assert tx.getId().equals("tx-1");
              assert tx.getAmount().compareTo(amount) == 0;
            })
            .verifyComplete();
  }

  @Test
  void create_insufficientFunds_shouldEmitBusinessException() {
    String accNum = "ACC456";
    BigDecimal amount = BigDecimal.valueOf(500);
    CreateTxRequest req = new CreateTxRequest();
    req.setAccountNumber(accNum);
    req.setAmount(amount);
    req.setType("DEBIT");

    Account acc = new Account();
    acc.setId("acc-2");
    acc.setNumber(accNum);
    acc.setCurrency("USD");
    acc.setBalance(BigDecimal.valueOf(100)); // insuficiente

    when(accountRepo.findByNumber(accNum)).thenReturn(Mono.just(acc));
    when(riskRemoteClient.isAllowed(acc.getCurrency(), req.getType(), amount))
            .thenReturn(Mono.just(true));
    when(riskService.isAllowed(acc.getCurrency(), "DEBIT", amount)).thenReturn(Mono.just(true));

    StepVerifier.create(service.create(req))
            .expectErrorSatisfies(err -> {
              assert err instanceof BusinessException;
              assert "insuficient_funds".equals(err.getMessage());
            })
            .verify();
  }

  @Test
  void byAccount_shouldReturnTransactionsFlux() {
    String accNum = "ACC789";
    Account acc = new Account();
    acc.setId("acc-3");
    acc.setNumber(accNum);

    Transaction t1 = Transaction.builder().id("1")
            .accountId(acc.getId()).amount(BigDecimal.TEN).build();
    Transaction t2 = Transaction.builder().id("2")
            .accountId(acc.getId()).amount(BigDecimal.valueOf(20)).build();

    when(accountRepo.findByNumber(accNum)).thenReturn(Mono.just(acc));
    when(txRepo.findByAccountIdOrderByTimestampDesc(acc.getId())).thenReturn(Flux.just(t1, t2));

    StepVerifier.create(service.byAccount(accNum))
            .expectNextMatches(tx -> "1".equals(tx.getId()))
            .expectNextMatches(tx -> "2".equals(tx.getId()))
            .verifyComplete();
  }

  @Test
  void stream_shouldEmitServerSentEvent_onCreate() {
    String accNum = "ACC321";
    BigDecimal amount = BigDecimal.valueOf(10);
    CreateTxRequest req = new CreateTxRequest();
    req.setAccountNumber(accNum);
    req.setAmount(amount);
    req.setType("CREDIT");

    Account acc = new Account();
    acc.setId("acc-4");
    acc.setNumber(accNum);
    acc.setCurrency("USD");
    acc.setBalance(BigDecimal.valueOf(0));

    Transaction savedTx = Transaction.builder()
            .id("tx-stream-1")
            .accountId(acc.getId())
            .type("CREDIT")
            .amount(amount)
            .timestamp(Instant.now())
            .status("OK")
            .build();

    when(accountRepo.findByNumber(accNum)).thenReturn(Mono.just(acc));
    when(riskRemoteClient.isAllowed(acc.getCurrency(), req.getType(), amount))
            .thenReturn(Mono.just(true));
    when(riskService.isAllowed(acc.getCurrency(), "CREDIT", amount)).thenReturn(Mono.just(true));
    when(accountRepo.save(ArgumentMatchers.any(Account.class)))
            .thenAnswer(inv -> Mono.just(inv.getArgument(0)));
    when(txRepo.save(ArgumentMatchers.any(Transaction.class))).thenReturn(Mono.just(savedTx));

    StepVerifier.create(service.stream().take(1))
            .then(() -> service.create(req).block())
            .expectNextMatches(sse -> {
              Transaction data = sse.data();
              return data != null && "tx-stream-1".equals(data.getId());
            })
            .verifyComplete();
  }
}
