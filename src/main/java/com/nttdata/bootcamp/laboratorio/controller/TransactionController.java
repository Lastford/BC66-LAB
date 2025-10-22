package com.nttdata.bootcamp.laboratorio.controller;

import com.nttdata.bootcamp.laboratorio.config.LogContext;
import com.nttdata.bootcamp.laboratorio.repository.model.Transaction;
import com.nttdata.bootcamp.laboratorio.service.TransactionService;
import com.nttdata.bootcamp.laboratorio.service.dto.CreateTxRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Clase TransactionController.
 *
 * @author NTT Data
 * @version 1.0
 */
@Log4j2
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TransactionController {

  private final TransactionService service;
  private final LogContext logContext;

  /**
   * Crear.
   *
   * @param req argumento de entrada
   */
  @PostMapping("/transactions")
  public Mono<ResponseEntity<Transaction>> create(@Valid @RequestBody CreateTxRequest req) {
    log.debug("Creating tx {}", req);
    return logContext.withMdc(service.create(req)
      .map(t -> ResponseEntity.status(HttpStatus.CREATED).body(t)))
      .doOnSuccess(tx -> log.info("tx_created account={} amount={}",
            req.getAccountNumber(), req.getAmount()));
  }

  @GetMapping("/transactions")
  public Flux<Transaction> list(@RequestParam String accountNumber) {
    return service.byAccount(accountNumber);
  }

  @GetMapping(value = "/stream/transactions", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public Flux<ServerSentEvent<Transaction>> stream() {
    return service.stream();
  }
}
