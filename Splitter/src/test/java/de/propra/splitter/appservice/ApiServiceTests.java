package de.propra.splitter.appservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.propra.splitter.adapters.repositories.AusgabenRepoImpl;
import de.propra.splitter.adapters.repositories.SpringAusgabenRepository;
import de.propra.splitter.application.services.ApiService;
import de.propra.splitter.application.services.GruppenService;
import de.propra.splitter.application.services.PersonenService;
import de.propra.splitter.application.services.repository.AusgabenRepository;
import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import de.propra.splitter.application.services.dto.GruppenForm;
import de.propra.splitter.application.services.exceptions.GroupNotFoundException;
import de.propra.splitter.application.services.repository.GruppenRepository;
import de.propra.splitter.application.services.repository.PersonenRepository;
import de.propra.splitter.domain.model.person.Person;
import de.propra.splitter.adapters.repositories.GruppenRepoImpl;
import de.propra.splitter.adapters.repositories.PersonRepoImpl;
import de.propra.splitter.adapters.repositories.SpringGruppenRepository;
import de.propra.splitter.adapters.repositories.SpringPersonRepository;
import java.util.List;
import net.minidev.json.JSONArray;
import net.minidev.json.JSONObject;
import org.assertj.core.api.Assertions;
import org.flywaydb.core.Flyway;
import org.flywaydb.test.annotation.FlywayTest;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;

@DataJpaTest
class ApiServiceTests {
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

  @Test
  @DisplayName("Check if getGruppenInformationByName creates correct JsonObjects")
  void test01() throws JSONException {
    PersonenService personenService = new PersonenService(personenRepository);
    GruppenService gruppenService = new GruppenService(personenService, gruppenRepo, ausgabenRepository);
    ApiService apiService = new ApiService(gruppenService);

    OAuth2AuthenticationToken token = mock(OAuth2AuthenticationToken.class);
    OAuth2User user = mock(OAuth2User.class);
    when(token.getPrincipal()).thenReturn(user);
    when(user.getAttribute("login")).thenReturn("Aragorn");
    personenService.addPerson("Aragorn");
    gruppenService.addGruppe(GruppenForm.of("Die Gefährten"), token);

    JSONArray array = apiService.getGruppenInformationenByName("Aragorn");
    String expcetedAusgabe = "[{\"gruppe\" : 0, \"name\" : \"Die Gefährten\", \"personen\" : [\"Aragorn\"]}]";
    JSONAssert.assertEquals(array.toString(), expcetedAusgabe, false);

  }

  @Test
  @DisplayName("Check if getGruppenInformationDetails creates correct JsonObjects")
  void test_dummy_02() {
    PersonenService personenService = new PersonenService(personenRepository);
    GruppenService gruppenService = new GruppenService(personenService, gruppenRepo, ausgabenRepository);
    ApiService apiService = new ApiService(gruppenService);
    AusgabenForm ausgabe = AusgabenForm.of("Aragorn", List.of("Aragorn", "Gimli"), 290, "Bier");

    OAuth2AuthenticationToken token = mock(OAuth2AuthenticationToken.class);
    OAuth2User user = mock(OAuth2User.class);
    when(token.getPrincipal()).thenReturn(user);
    when(user.getAttribute("login")).thenReturn("Aragorn");

    int id = gruppenService.addGruppeForApi(GruppenForm.of("Die Gefährten", List.of("Aragorn", "Gimli")));

    apiService.createAuslage(ausgabe, id);

    JSONObject object = apiService.getGruppenInformationenDetails(id);

    JSONObject expectedAusgabe = new JSONObject();

    expectedAusgabe.put("gruppe", 0);
    expectedAusgabe.put("name", "Die Gefährten");
    JSONArray personen = new JSONArray();
    personen.add("Aragorn");
    personen.add("Gimli");
    expectedAusgabe.put("personen", personen);
    expectedAusgabe.put("geschlossen", false);
    JSONArray ausgaben = new JSONArray();
    JSONObject ausgabe1 = new JSONObject();
    ausgabe1.put("grund", "Bier");
    ausgabe1.put("glaeubiger", "Aragorn");
    ausgabe1.put("cent", 290);
    JSONArray schuldner = new JSONArray();
    schuldner.add("Aragorn");
    schuldner.add("Gimli");
    ausgabe1.put("schuldner", schuldner);
    ausgaben.add(ausgabe1);
    expectedAusgabe.put("ausgaben", ausgaben);

    assertEquals(object, expectedAusgabe);
  }

  @Test
  @DisplayName("Check if createAuslage triggers gruppenService")
  void test03() {
    GruppenService gruppenService = mock(GruppenService.class);
    PersonenService personenService = mock(PersonenService.class);
    ApiService apiService = new ApiService(gruppenService);
    Person person2 = new Person("Gimli");
    AusgabenForm ausgabe = AusgabenForm.of("Aragorn", List.of("Aragorn", "Gimli"), 290, "Bier");

    OAuth2AuthenticationToken token = mock(OAuth2AuthenticationToken.class);
    OAuth2User user = mock(OAuth2User.class);
    when(token.getPrincipal()).thenReturn(user);
    when(user.getAttribute("login")).thenReturn("Aragorn");

    personenService.addPerson("Aragorn");
    personenService.addPerson("Gimli");
    gruppenService.addGruppe(GruppenForm.of("Die Gefährten"), token);
    gruppenService.addPersonIntoGruppe(person2, 0);

    apiService.createAuslage(ausgabe, 0);

    verify(gruppenService).addAusgabenFormToGruppe(any(), anyInt());

  }

  @Test
  @DisplayName("Check if gleicheAus returns correct Json-Body")
  void test04() throws JSONException {
    PersonenService personenService = new PersonenService(personenRepository);
    GruppenService gruppenService = new GruppenService(personenService, gruppenRepo, ausgabenRepository);
    ApiService apiService = new ApiService(gruppenService);
    Person person2 = new Person("Gimli");
    AusgabenForm ausgabe = AusgabenForm.of("Aragorn", List.of("Aragorn", "Gimli"), 300, "Bier");

    OAuth2AuthenticationToken token = mock(OAuth2AuthenticationToken.class);
    OAuth2User user = mock(OAuth2User.class);
    when(token.getPrincipal()).thenReturn(user);
    when(user.getAttribute("login")).thenReturn("Aragorn");
    personenService.addPerson("Aragorn");
    personenService.addPerson("Gimli");

    gruppenService.addGruppe(GruppenForm.of("Die Gefährten"), token);
    gruppenService.addPersonIntoGruppe(person2, 0);
    gruppenService.addAusgabenFormToGruppe(ausgabe, 0);

    JSONArray object = apiService.gleicheAus(0);

    String expcetedAusgabe = "[{\"von\" : \"Gimli\", \"an\" : \"Aragorn\", \"cents\" : 150}]";

    JSONAssert.assertEquals(object.toString(), expcetedAusgabe, false);

  }

  @Test
  @DisplayName("Check if gleicheAus returns correct Json-Body with 2 Ausgaben")
  void test05() throws JSONException {
    PersonenService personenService = new PersonenService(personenRepository);
    GruppenService gruppenService = new GruppenService(personenService, gruppenRepo, ausgabenRepository);
    ApiService apiService = new ApiService(gruppenService);
    Person person2 = new Person("Gimli");
    Person person3 = new Person("Gandalf");
    AusgabenForm ausgabe = AusgabenForm.of("Aragorn", List.of("Aragorn", "Gimli"), 300, "Bier");
    AusgabenForm ausgabe2 = AusgabenForm.of("Gandalf", List.of("Gimli"),
        1500, "Ein komischer Ring" );
    OAuth2AuthenticationToken token = mock(OAuth2AuthenticationToken.class);
    OAuth2User user = mock(OAuth2User.class);
    when(token.getPrincipal()).thenReturn(user);
    when(user.getAttribute("login")).thenReturn("Aragorn");
    personenService.addPerson("Aragorn");
    personenService.addPerson("Gimli");
    personenService.addPerson("Gandalf");

    gruppenService.addGruppe(GruppenForm.of("Die Gefährten"), token);

    gruppenService.addPersonIntoGruppe(person2, 0);
    gruppenService.addPersonIntoGruppe(person3, 0);

    gruppenService.addAusgabenFormToGruppe(ausgabe, 0);
    gruppenService.addAusgabenFormToGruppe(ausgabe2, 0);

    JSONArray object = apiService.gleicheAus(0);

    String expcetedAusgabe = "[{\"von\" : \"Gimli\", \"an\" : \"Aragorn\", \"cents\" : 150},"
        + "{\"von\" : \"Gimli\", \"an\" : \"Gandalf\", \"cents\" : 1500}]";

    JSONAssert.assertEquals(object.toString(), expcetedAusgabe, false);

  }

  @Test
  @DisplayName("Check if getGruppenInformationDetails throws groupNotFoundException")
  void test06() {
    PersonenService personenService = new PersonenService(personenRepository);
    GruppenService gruppenService = new GruppenService(personenService, gruppenRepo, ausgabenRepository);
    ApiService apiService = new ApiService(gruppenService);

    GroupNotFoundException exception = assertThrows(GroupNotFoundException.class,
        () -> apiService.getGruppenInformationenDetails(1));

    Assertions.assertThat(exception).isInstanceOf(GroupNotFoundException.class);
  }
}
