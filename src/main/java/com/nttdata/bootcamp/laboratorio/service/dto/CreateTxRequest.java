package com.nttdata.bootcamp.laboratorio.service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

/**
 * Clase CreateTxRequest.
 *
 * @author NTT Data
 * @version 1.0
 */
@Data
public class CreateTxRequest {

  @NotBlank
  private String accountNumber;
  @NotBlank
  private String type; // CREDIT/DEBIT
  @NotNull
  @DecimalMin("0.01")
  private BigDecimal amount;
}
