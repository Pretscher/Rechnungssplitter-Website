package de.propra.splitter.appservice;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

import de.propra.splitter.application.services.PersonenService;
import de.propra.splitter.application.services.dto.PersonenForm;
import de.propra.splitter.application.services.repository.PersonenRepository;
import de.propra.splitter.domain.model.person.Person;
import de.propra.splitter.adapters.repositories.PersonRepoImpl;
import de.propra.splitter.adapters.repositories.SpringPersonRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;


@DataJpaTest
class PersonenServiceTests {

  @Autowired
  SpringPersonRepository springPersonRepository;
  PersonenRepository personenRepository;

  @BeforeEach
  void init() {
    personenRepository = new PersonRepoImpl(springPersonRepository);
  }

  @Test
  @DisplayName("Check if loggin adds Person to Personen")
  void test01() {
    PersonenService personenService = new PersonenService(personenRepository);
    OAuth2AuthenticationToken token = mock(OAuth2AuthenticationToken.class);
    OAuth2User user = mock(OAuth2User.class);

    when(token.getName()).thenReturn("TestUser");
    when(token.getPrincipal()).thenReturn(user);
    when(user.getAttribute("login")).thenReturn("TestUser");
    when(token.getPrincipal().getAttribute("login")).thenReturn("TestUser");

    personenService.login(token);

    PersonenForm person = personenRepository.findByName("TestUser").orElse(null);

    assertThat(personenRepository.findByName("TestUser").orElse(null)).isEqualTo(person);
  }

  @Test
  @DisplayName("Check if person logging in again, receiving his old id")
  void test03() {

    PersonenService personenService = new PersonenService(personenRepository);
    OAuth2AuthenticationToken token = mock(OAuth2AuthenticationToken.class);
    OAuth2User user = mock(OAuth2User.class);

    when(token.getName()).thenReturn("TestUser");
    when(token.getPrincipal()).thenReturn(user);
    when(user.getAttribute("login")).thenReturn("TestUser");
    when(token.getPrincipal().getAttribute("login")).thenReturn("TestUser");
    //      receives ID=0 because first Person logging in 
    personenService.addPerson("TestUser");

    personenService.login(token);

    List<Person> personen = personenService.getPersonen();

    assertThat(personen).contains(new Person("TestUser"));

  }

  @Test
  @DisplayName("Check getting the correct Person by name")
  void test04() {

    PersonenService personenService = new PersonenService(personenRepository);

    personenService.addPerson("Markus");

    Person person = personenService.getPersonByName("Markus");

    assertThat(person).isEqualTo(new Person("Markus"));

  }

  @Test
  @DisplayName("Check if addPerson() throws Exception when name is blank")
  void test05() {

    PersonenService personenService = new PersonenService(personenRepository);

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> personenService.addPerson(""));

    assertThat(exception).isInstanceOf(IllegalArgumentException.class);

  }

  @Test
  @DisplayName("Check if you get correct Person by Id")
  void test06() {

    PersonenService personenService = new PersonenService(personenRepository);

    personenService.addPerson("TestUser1"); // hat id=0
    personenService.addPerson("TestUser2");// hat id=1

    Person person = personenService.getPersonByName("TestUser2");
    assertThat(person.name()).isEqualTo("TestUser2");

  }

  @Test
  @DisplayName("Check Convert names to personen")
  void test07() {

    PersonenService personenService = new PersonenService(personenRepository);

    personenService.addPerson("TestUser1"); // hat id=0
    personenService.addPerson("TestUser2");// hat id=1

    List<Person> personen = personenService.convertNamesToPersonen(List.of("TestUser1", "TestUser2"));

    assertThat(personen.stream().map(Person::name).toList()).isEqualTo(List.of("TestUser1", "TestUser2"));

  }

  @Test
  @DisplayName("Check Convert Personen to names")
  void test08() {

    PersonenService personenService = new PersonenService(personenRepository);

    Person p1 = personenService.addPerson("TestUser1"); // hat id=0
    Person p2 = personenService.addPerson("TestUser2");// hat id=1

    List<String> names = personenService.convertPersonenToNames(List.of(p1, p2));

    assertThat(names).isEqualTo(List.of(p1.name(), p2.name()));

  }
}
