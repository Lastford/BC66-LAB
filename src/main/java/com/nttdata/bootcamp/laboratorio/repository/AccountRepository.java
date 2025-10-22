package com.nttdata.bootcamp.laboratorio.repository;

import com.nttdata.bootcamp.laboratorio.repository.model.Account;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

/**
 * Clase AccountRepository.
 *
 * @author NTT Data
 * @version 1.0
 */
public interface AccountRepository extends ReactiveMongoRepository<Account, String> {

  Mono<Account> findByNumber(String number);
}
