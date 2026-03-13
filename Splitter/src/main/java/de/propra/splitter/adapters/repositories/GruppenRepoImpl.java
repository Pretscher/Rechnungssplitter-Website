package de.propra.splitter.adapters.repositories;

import de.propra.splitter.adapters.repositories.dto.RepoGruppenDto;
import de.propra.splitter.application.services.dto.GruppenForm;
import de.propra.splitter.application.services.repository.GruppenRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class GruppenRepoImpl implements GruppenRepository {

  private final SpringGruppenRepository repository;


  public GruppenRepoImpl(SpringGruppenRepository repository) {
    this.repository = repository;
  }

  @Override
  public List<GruppenForm> findAll() {
    List<RepoGruppenDto> all = repository.findAll();
    return all.stream().map(this::toGruppenForm).toList();
  }

  @Override
  public Optional<GruppenForm> findById(int id) {
    return repository.findById(id).map(this::toGruppenForm);
  }

  @Override
  public int save(GruppenForm gruppe) {
    RepoGruppenDto dto = new RepoGruppenDto(gruppe);
    if (dto.getId() == -1) {
      dto.setId(getNextId());
    }
    return repository.save(dto).getId();
  }

  public GruppenForm toGruppenForm(RepoGruppenDto dto) {
    return GruppenForm.of(dto.getId(), dto.getName(), dto.getPersonen(), dto.isOpenForPersonen(),
        dto.isOpenForTransaktionen(), dto.getAusgaben());
  }

  public int getNextId() {
    return repository.findAll().size();
  }

}
