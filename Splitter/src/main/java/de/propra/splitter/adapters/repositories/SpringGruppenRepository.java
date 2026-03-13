package de.propra.splitter.adapters.repositories;

import de.propra.splitter.adapters.repositories.dto.RepoGruppenDto;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringGruppenRepository extends CrudRepository<RepoGruppenDto, Integer> {
  @Override
  List<RepoGruppenDto> findAll();
}

