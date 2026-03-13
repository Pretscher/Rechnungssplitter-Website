package de.propra.splitter.adapters.repositories;

import de.propra.splitter.adapters.repositories.dto.RepoPersonenDto;
import de.propra.splitter.application.services.dto.PersonenForm;
import de.propra.splitter.application.services.repository.PersonenRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class PersonRepoImpl implements PersonenRepository {
  private final SpringPersonRepository repository;

  public PersonRepoImpl(SpringPersonRepository repository) {
    this.repository = repository;
  }

  @Override
  public List<PersonenForm> findAll() {
    List<RepoPersonenDto> all = repository.findAll();
    return all.stream().map(dto -> new PersonenForm(dto.getName())).toList();
  }

  @Override
  public Optional<PersonenForm> findByName(String name) {
    RepoPersonenDto dto = repository.findById(name).orElse(null);
    if (dto == null) {
      return Optional.empty();
    }
    return Optional.of(new PersonenForm(dto.getName()));
  }

  @Override
  public void save(PersonenForm begriff) {
    RepoPersonenDto dto = new RepoPersonenDto(begriff.name());
    repository.save(dto);
  }
}
