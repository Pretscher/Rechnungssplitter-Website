package de.propra.splitter.adapters.repositories;

import de.propra.splitter.adapters.repositories.dto.RepoAusgabenDto;
import de.propra.splitter.application.services.repository.AusgabenRepository;
import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class AusgabenRepoImpl implements AusgabenRepository {

  private final SpringAusgabenRepository repository;

  public AusgabenRepoImpl(SpringAusgabenRepository repository) {
    this.repository = repository;
  }

  @Override
  public List<AusgabenForm> findAll() {
    List<RepoAusgabenDto> all = repository.findAll();
    return all.stream().map(RepoAusgabenDto::toForm).toList();
  }

  @Override
  public Optional<AusgabenForm> findById(int id) {
    return repository.findById(id).map(RepoAusgabenDto::toForm);
  }

  @Override
  public int save(AusgabenForm ausgabe) {
    RepoAusgabenDto dto = new RepoAusgabenDto(ausgabe);
    if (dto.getId() == -1) {
      dto.setId(getNextId());
    }
    return repository.save(dto).getId();
  }

  public int getNextId() {
    return repository.findAll().size();
  }
}