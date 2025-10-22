package com.nttdata.bootcamp.laboratorio.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.laboratorio.config.LogContext;
import com.nttdata.bootcamp.laboratorio.repository.model.Transaction;
import com.nttdata.bootcamp.laboratorio.service.TransactionService;
import com.nttdata.bootcamp.laboratorio.service.dto.CreateTxRequest;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@SpringBootTest
class TransactionControllerTest {

  WebTestClient webTestClient;

  @Mock
  private TransactionService service;

  @Mock
  private LogContext logContext;

  @BeforeEach
  void setUp() {
    TransactionController controller = new TransactionController(service, logContext);
    webTestClient = WebTestClient.bindToController(controller).build();
  }

  @Test
  void create_shouldReturnCreatedAndBody() {
    // preparar request y respuesta esperada
    CreateTxRequest req = new CreateTxRequest();
    req.setType("DEBIT");
    req.setAccountNumber("ACC123");
    req.setAmount(BigDecimal.valueOf(150));

    Transaction tx = new Transaction();
    // ajustar nombres de setters según la entidad real si difieren
    tx.setId("1");
    tx.setAmount(BigDecimal.valueOf(150));

    when(service.create(any(CreateTxRequest.class))).thenReturn(Mono.just(tx));
    // si logContext.withMdc envuelve el Mono, mockear para devolver directamente el Mono
    when(logContext.withMdc(any())).thenAnswer(invocation -> invocation.getArgument(0));

    webTestClient.post()
            .uri("/api/transactions")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(req)
            .exchange()
            .expectStatus().isCreated()
            .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id").isEqualTo("1")
            .jsonPath("$.amount").isEqualTo(150);
  }

  @Test
  void list_shouldReturnFluxOfTransactions() {
    Transaction t1 = new Transaction();
    t1.setId("1");
    t1.setAmount(BigDecimal.valueOf(10));
    Transaction t2 = new Transaction();
    t2.setId("2");
    t2.setAmount(BigDecimal.valueOf(20));

    when(service.byAccount("ACC123")).thenReturn(Flux.just(t1, t2));

    webTestClient.get()
      .uri(uriBuilder -> uriBuilder.path("/api/transactions")
              .queryParam("accountNumber", "ACC123").build())
      .accept(MediaType.APPLICATION_JSON)
      .exchange()
      .expectStatus().isOk()
      .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
      .expectBodyList(Transaction.class)
      .hasSize(2)
        .contains(t1, t2);
  }

  @Test
  void stream_shouldReturnSseStream() {
    Transaction t = new Transaction();
    t.setId("1");
    t.setAmount(BigDecimal.valueOf(5));

    ServerSentEvent<Transaction> sse = ServerSentEvent.<Transaction>builder().event("tx")
            .data(t).build();
    when(service.stream()).thenReturn(Flux.just(sse));

    webTestClient.get()
            .uri("/api/stream/transactions")
            .accept(MediaType.TEXT_EVENT_STREAM)
            .exchange()
            .expectStatus().isOk()
            .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
            .returnResult(String.class)
            .getResponseBody()
            .take(1)
            .collectList()
            .block(); //lectura simple

    // alternativa más directa validando la carga JSON (si el SSE se serializa como texto):
    webTestClient.get()
            .uri("/api/stream/transactions")
            .accept(MediaType.TEXT_EVENT_STREAM)
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .consumeWith(response -> {
              // respuesta no nula
              assert response.getResponseBody() != null;
            });
  }
}
