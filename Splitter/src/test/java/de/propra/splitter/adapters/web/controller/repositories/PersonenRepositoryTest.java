package de.propra.splitter.adapters.web.controller.repositories;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import de.propra.splitter.adapters.repositories.PersonRepoImpl;
import de.propra.splitter.adapters.repositories.SpringPersonRepository;
import de.propra.splitter.application.services.dto.PersonenForm;
import de.propra.splitter.application.services.repository.PersonenRepository;
import java.util.List;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class PersonenRepositoryTest {
 @Autowired
 SpringPersonRepository springPersonRepository;
 PersonenRepository personenRepository;

 @Autowired
 Flyway flyway;

 @BeforeEach
 void init() {
  personenRepository = new PersonRepoImpl(springPersonRepository);
  flyway.clean();
  flyway.migrate();
 }

 @Test
 @DisplayName("Test FindAll-Method")
 void test01() {
  List<PersonenForm> personenForms = personenRepository.findAll();
  assertThat(personenForms).isEqualTo(List.of(new PersonenForm("Galadriel"), new PersonenForm("Gandalf")));
 }

 @Test
 @DisplayName("Test FindByName-Method")
 void test02() {
  PersonenForm personenForm = personenRepository.findByName("Gandalf").orElse(null);
  assertThat(personenForm).isEqualTo(new PersonenForm("Gandalf"));
 }

 @Test
 @DisplayName("Test Save-Method")
 void test03() {
  PersonenForm person = new PersonenForm("Legolas");
  personenRepository.save(person);
  PersonenForm personenForm = personenRepository.findByName("Legolas").orElse(null);
  assertThat(personenForm).isEqualTo(person);
 }
}
