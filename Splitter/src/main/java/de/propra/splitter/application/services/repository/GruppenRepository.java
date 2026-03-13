package de.propra.splitter.application.services.repository;

import de.propra.splitter.application.services.dto.GruppenForm;
import java.util.List;
import java.util.Optional;

public interface GruppenRepository {
  List<GruppenForm> findAll();

  Optional<GruppenForm> findById(int id);

  int save(GruppenForm begriff);
}

