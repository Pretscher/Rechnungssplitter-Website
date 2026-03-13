package de.propra.splitter.adapters.repositories;

import de.propra.splitter.adapters.repositories.dto.RepoPersonenDto;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface SpringPersonRepository extends CrudRepository<RepoPersonenDto, String> {
  @Override
  List<RepoPersonenDto> findAll();
}
