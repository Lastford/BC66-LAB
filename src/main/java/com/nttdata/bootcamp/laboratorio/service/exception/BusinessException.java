package com.nttdata.bootcamp.laboratorio.service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Clase BusinessException.
 *
 * @author NTT Data
 * @version 1.0
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {
  public BusinessException(String message) {
    super(message);
  }
}
