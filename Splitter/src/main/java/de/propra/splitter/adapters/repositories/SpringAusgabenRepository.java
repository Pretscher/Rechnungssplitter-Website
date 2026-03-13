package de.propra.splitter.adapters.repositories;

import de.propra.splitter.adapters.repositories.dto.RepoAusgabenDto;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface SpringAusgabenRepository extends CrudRepository<RepoAusgabenDto, Integer> {
  @Override
  List<RepoAusgabenDto> findAll();
}
