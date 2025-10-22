package com.nttdata.bootcamp.laboratorio.service;

import com.nttdata.bootcamp.laboratorio.repository.model.Transaction;
import com.nttdata.bootcamp.laboratorio.service.dto.CreateTxRequest;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Clase TransactionService.
 *
 * @author NTT Data
 * @version 1.0
 */
public interface TransactionService {

  Mono<Transaction> create(CreateTxRequest req);

  Flux<Transaction> byAccount(String accountNumber);

  Flux<ServerSentEvent<Transaction>> stream();
}
