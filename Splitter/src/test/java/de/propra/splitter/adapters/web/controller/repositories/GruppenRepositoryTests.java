package de.propra.splitter.adapters.web.controller.repositories;
import static org.assertj.core.api.Assertions.assertThat;
import de.propra.splitter.adapters.repositories.GruppenRepoImpl;
import de.propra.splitter.adapters.repositories.SpringGruppenRepository;
import de.propra.splitter.application.services.dto.GruppenForm;
import de.propra.splitter.application.services.repository.GruppenRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
public class GruppenRepositoryTests {

  @Autowired
  SpringGruppenRepository springGruppenRepository;
  GruppenRepository gruppenRepo;

  @BeforeEach
  void init() {
    gruppenRepo = new GruppenRepoImpl(springGruppenRepository);
  }

  @Test
  void test1() {
    GruppenForm form = GruppenForm.of("TestGruppe1");
    int id = gruppenRepo.save(form);
    Optional<GruppenForm> out = gruppenRepo.findById(id);
    assertThat(out).isPresent();
    assertThat(out.get().equalsInValues(form)).isTrue();
  }

  @Test
  void test2() {
    GruppenForm form1 = GruppenForm.of("TestGruppe1");
    GruppenForm form2 = GruppenForm.of("TestGruppe2");
    gruppenRepo.save(form1);
    gruppenRepo.save(form2);

    gruppenRepo.findAll().forEach(g -> {
      assertThat(g.equalsInValues(form1) || g.equalsInValues(form2)).isTrue();
    });
  }
}
