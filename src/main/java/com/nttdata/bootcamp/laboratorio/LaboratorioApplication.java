package com.nttdata.bootcamp.laboratorio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicación Laboratorio.
 * Contiene el punto de entrada que inicia el contexto de Spring Boot.
 *
 * @author NTT Data
 * @version 1.0
 */
@SpringBootApplication
public class LaboratorioApplication {

  /**
   * Punto de entrada de la aplicación.
   *
   * @param args argumentos de la línea de comandos
  */
  public static void main(String[] args) {
    SpringApplication.run(LaboratorioApplication.class, args);
  }
}
