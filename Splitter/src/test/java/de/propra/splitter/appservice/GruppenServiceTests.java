package de.propra.splitter.appservice;

import static org.assertj.core.api.Assertions.assertThat;

import de.propra.splitter.adapters.repositories.AusgabenRepoImpl;
import de.propra.splitter.adapters.repositories.GruppenRepoImpl;
import de.propra.splitter.adapters.repositories.PersonRepoImpl;
import de.propra.splitter.adapters.repositories.SpringAusgabenRepository;
import de.propra.splitter.adapters.repositories.SpringGruppenRepository;
import de.propra.splitter.adapters.repositories.SpringPersonRepository;
import de.propra.splitter.application.services.GruppenService;
import de.propra.splitter.application.services.PersonenService;
import de.propra.splitter.application.services.repository.AusgabenRepository;
import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import de.propra.splitter.application.services.dto.GruppenForm;
import de.propra.splitter.application.services.exceptions.GroupNotFoundException;
import de.propra.splitter.application.services.repository.GruppenRepository;
import de.propra.splitter.application.services.repository.PersonenRepository;
import de.propra.splitter.adapters.web.controller.helpers.WithMockOAuth2User;
import de.propra.splitter.domain.model.gruppe.Gruppe;
import de.propra.splitter.domain.model.person.Person;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DataJpaTest
class GruppenServiceTests {

  PersonenService personenService;
  GruppenService gruppenService;
  @Autowired
  SpringGruppenRepository springGruppenRepository;
  GruppenRepository gruppenRepo;

  @Autowired
  SpringPersonRepository springPersonRepository;
  PersonenRepository personenRepository;

  @Autowired
  SpringAusgabenRepository springAusgabenRepository;
  AusgabenRepository ausgabenRepository;

  @BeforeEach
  void init() {
    gruppenRepo = new GruppenRepoImpl(springGruppenRepository);
    personenRepository = new PersonRepoImpl(springPersonRepository);
    ausgabenRepository = new AusgabenRepoImpl(springAusgabenRepository);
  }


  OAuth2AuthenticationToken auth;

  @BeforeEach
  void setup() {
    personenService = new PersonenService(personenRepository);
    gruppenService = new GruppenService(personenService, gruppenRepo, ausgabenRepository);

    auth = mock(OAuth2AuthenticationToken.class);
    OAuth2User user = mock(OAuth2User.class);

    when(auth.getName()).thenReturn("TestUser");
    when(auth.getPrincipal()).thenReturn(user);
    when(user.getAttribute("login")).thenReturn("TestUser");
    when(getAuthName()).thenReturn("TestUser");

    personenService.login(auth);
  }

  private String getAuthName() {
    return Objects.requireNonNull(auth.getPrincipal().getAttribute("login")).toString();
  }

  @Test
  @DisplayName("Create group and check, if creator is in it")
  @WithMockOAuth2User(login = "TestUser")
  void createGruppeAndCreatorIsInIt() {
    gruppenService.addGruppe(GruppenForm.of("TestGruppe"), auth);
    List<Gruppe> out = gruppenService.getGruppenForPerson(getAuthName()).stream()
        .map(a -> gruppenService.toGruppe(a)).toList();

    assertThat(out).hasSize(1);
    assertThat(out.get(0).getPersonen()).hasSize(1);
  }

  @Test
  @DisplayName("Create gruppe with alternative method")
  @WithMockOAuth2User(login = "TestUser")
  void createGruppeAndCreatorIsInItWithOtherMethod() {
    gruppenService.addGruppe(GruppenForm.of("TestGruppe"), auth);

    Gruppe gruppe = gruppenService.toGruppe(gruppenService.getGruppenForPerson(getAuthName()).get(0));

    assertThat(gruppe.getPersonen()).contains(getAuthName());
  }

  @Test
  @DisplayName("Add Person into Gruppe works")
  @WithMockOAuth2User(login = "TestUser")
  void addPersonIntoGruppeWorks() {
    int gruppenId = gruppenService.addGruppe(GruppenForm.of("TestGruppe"), auth);
    Person person2 = personenService.addPerson("Person2");
    gruppenService.addPersonIntoGruppe(person2, gruppenId);

    assertThat(gruppenService.getGruppeById(gruppenId).getPersonen()).contains(person2.name());
  }

  @Test
  @DisplayName("Cannot add a person into a gruppe, that does not exist")
  @WithMockOAuth2User(login = "TestUser")
  void cannotAddPersonThatDoesNotExist() {
    int gruppenId = gruppenService.addGruppe(GruppenForm.of("TestGruppe"), auth);
    Person person = new Person("Bob");

    assertThrows(IllegalArgumentException.class, () -> gruppenService.addPersonIntoGruppe(person, gruppenId));
  }

  @Test
  @DisplayName("Using a non existing gruppenId does not work when fetching")
  @WithMockOAuth2User(login = "TestUser")
  void failsIfGruppeIdDoesNotWork() {
    assertThrows(GroupNotFoundException.class, () -> gruppenService.getGruppeById(10));
  }

  @Test
  @DisplayName("Adding a person into a gruppe that does not exists should not work")
  @WithMockOAuth2User(login = "TestUser")
  void addPersonIntoNonExistingGruppeDoesNotWork() {
    Person person2 = personenService.addPerson("Person2");

    assertThrows(GroupNotFoundException.class, () -> gruppenService.addPersonIntoGruppe(person2, 0));
  }

  @Test
  @DisplayName("getPersonenByGruppenId() works")
  @WithMockOAuth2User(login = "TestUser")
  void getPersonenByGruppenIdWorks() {
    Person person2 = personenService.addPerson("Person2");
    personenService.addPerson("Person3");
    Person person4 = personenService.addPerson("Person4");
    Person person5 = personenService.addPerson("Person5");

    int gruppenId = gruppenService.addGruppe(GruppenForm.of("TestGruppe"), auth);
    gruppenService.addPersonIntoGruppe(person2, gruppenId);
    gruppenService.addPersonIntoGruppe(person4, gruppenId);
    gruppenService.addPersonIntoGruppe(person5, gruppenId);

    assertThat(gruppenService.getPersonenByGruppenId(gruppenId).stream().map(Person::name)
        .toList()).containsExactlyInAnyOrder(getAuthName(), person2.name(), person4.name(),
        person5.name());
  }


  @Test
  @DisplayName("Get Gruppe if berechtigt works")
  @WithMockOAuth2User(login = "TestUser")
  void getGruppeIfBerechtigtWorksIfBerechtigt() {

    Person person2 = personenService.addPerson("Person2");

    int gruppenId = gruppenService.addGruppe(GruppenForm.of("TestGruppe"), auth);
    gruppenService.addPersonIntoGruppe(person2, gruppenId);

    Gruppe gruppe = gruppenService.getGruppeById(gruppenId);

    assertThat(gruppenService.getGruppeById(gruppenId).getId()).isEqualTo(gruppe.getId());
  }

  @Test
  @DisplayName("Adding an Ausgabe for mulitple empfaengers works")
  @WithMockOAuth2User(login = "TestUser")
  void addingAusgabeForMultipleWorks() {
    Person person2 = personenService.addPerson("Person2");
    Person person3 = personenService.addPerson("Person3");
    OAuth2AuthenticationToken auth = mock(OAuth2AuthenticationToken.class);
    OAuth2User user = mock(OAuth2User.class);

    personenService.addPerson("Gandalf");
    personenService.addPerson("Person2");
    personenService.addPerson("Person3");

    when(auth.getName()).thenReturn("Gandalf");
    when(auth.getPrincipal()).thenReturn(user);
    when(user.getAttribute("login")).thenReturn("Gandalf");
    when(getAuthName()).thenReturn("Gandalf");

    Gruppe gruppe = Gruppe.createDummyGroup("Die Heiligen");
    int id = gruppenService.addGruppe(GruppenForm.of(gruppe), auth);

    gruppenService.addPersonIntoGruppe(person2, id);
    gruppenService.addPersonIntoGruppe(person3, id);

    gruppenService.addAusgabenFormToGruppe(
        AusgabenForm.of(getAuthName(), List.of("Person2", "Person3"), 2.0, "Some description"),
        id);

    Set<AusgabenForm> ausgaben = gruppenService.getGruppeById(0).getAusgaben();
    assertThat(ausgaben).hasSize(1);
  }

  @Test
  @DisplayName("Ausgleichen einer Gruppe funktioniert")
  @WithMockOAuth2User(login = "TestUser")
  void ausgleichenWorks() {
    Person person2 = personenService.addPerson("Person2");
    Person person3 = personenService.addPerson("Person3");
    Person person4 = personenService.addPerson("Person4");

    int gruppenId = gruppenService.addGruppe(GruppenForm.of("TestGruppe"), auth);
    gruppenService.addPersonIntoGruppe(person2, gruppenId);
    gruppenService.addPersonIntoGruppe(person3, gruppenId);
    gruppenService.addPersonIntoGruppe(person4, gruppenId);

    gruppenService.addAusgabenFormToGruppe(
        AusgabenForm.of(getAuthName(), List.of("Person2"), 30.0, "Some description"), gruppenId);
    gruppenService.addAusgabenFormToGruppe(
        AusgabenForm.of("Person2", List.of("Person3"), 30.0, "Some description"), gruppenId);
    gruppenService.addAusgabenFormToGruppe(
        AusgabenForm.of(getAuthName(), List.of("Person4", getAuthName()), 20.0, "Some description"),
        gruppenId);

    List<AusgabenForm> ausgleichsZahlungen = gruppenService.gleicheGruppeAus(gruppenId);

    assertThat(
        ausgleichsZahlungen.stream()
            .map(a -> "Von: " + a.getGlaeubiger() + " " + a.getValue() + " An: "
                + a.getFirstSchuldner())
            .toList()
    ).containsAll(
        Stream.of(
                AusgabenForm.of("Person3",
                    List.of(Objects.requireNonNull(auth.getPrincipal().getAttribute("login")).toString()), 30.0, ""),
                AusgabenForm.of("Person4",
                    List.of(Objects.requireNonNull(auth.getPrincipal().getAttribute("login")).toString()), 10.0, "")
            )
            .map(a -> "Von: " + a.getGlaeubiger() + " " + a.getValue() + " An: "
                + a.getFirstSchuldner())
            .toList()
    );
  }

  @Test
  @DisplayName("Ausgleichen einer nicht existierenden Gruppe wirft eine Exception")
  void ausgleichenOfNonExistingGruppeThrowsException() {
    assertThrows(GroupNotFoundException.class, () -> gruppenService.gleicheGruppeAus(0));
  }
}
