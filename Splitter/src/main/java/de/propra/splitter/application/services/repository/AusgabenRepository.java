package de.propra.splitter.application.services.repository;

import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import java.util.List;
import java.util.Optional;

public interface AusgabenRepository {
  List<AusgabenForm> findAll();

  Optional<AusgabenForm> findById(int id);

  int save(AusgabenForm begriff);
}
