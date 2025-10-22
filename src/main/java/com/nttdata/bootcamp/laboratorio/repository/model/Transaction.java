package com.nttdata.bootcamp.laboratorio.repository.model;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Clase Transaction.
 *
 * @author NTT Data
 * @version 1.0
 */
@Document("transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

  @Id
  private String id;
  private String accountId;
  private String type; // "CREDIT" or "DEBIT"
  private BigDecimal amount;
  private Instant timestamp;
  private String status; // "OK" or "REJECTED"
  private String reason; // null if OK
}
