package com.nttdata.bootcamp.laboratorio.repository;

import com.nttdata.bootcamp.laboratorio.repository.model.RiskRule;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Clase RiskRuleRepository.
 *
 * @author NTT Data
 * @version 1.0
 */
public interface RiskRuleRepository extends JpaRepository<RiskRule, Long> {

  Optional<RiskRule> findFirstByCurrency(String currency);
}
