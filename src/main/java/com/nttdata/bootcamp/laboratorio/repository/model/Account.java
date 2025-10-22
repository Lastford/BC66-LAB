package com.nttdata.bootcamp.laboratorio.repository.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Clase Account.
 *
 * @author NTT Data
 * @version 1.0
 */
@Document("accounts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {

  @Id
  private String id;
  private String number;
  private String holderName;
  private String currency; // "PEN" / "USD"
  private BigDecimal balance;
}