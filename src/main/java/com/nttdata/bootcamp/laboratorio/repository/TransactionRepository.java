package com.nttdata.bootcamp.laboratorio.repository;

import com.nttdata.bootcamp.laboratorio.repository.model.Transaction;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

/**
 * Clase TransactionRepository.
 *
 * @author NTT Data
 * @version 1.0
 */
public interface TransactionRepository extends ReactiveMongoRepository<Transaction, String> {

  Flux<Transaction> findByAccountIdOrderByTimestampDesc(String accountId);
}
