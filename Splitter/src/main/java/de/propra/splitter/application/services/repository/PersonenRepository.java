package de.propra.splitter.application.services.repository;

import de.propra.splitter.application.services.dto.PersonenForm;
import java.util.List;
import java.util.Optional;

public interface PersonenRepository {
  List<PersonenForm> findAll();

  Optional<PersonenForm> findByName(String name);

  void save(PersonenForm begriff);
}
