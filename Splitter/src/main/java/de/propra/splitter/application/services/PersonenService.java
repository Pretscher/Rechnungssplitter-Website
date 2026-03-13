package de.propra.splitter.application.services;

import java.util.List;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;
import de.propra.splitter.domain.model.person.Person;
import de.propra.splitter.application.services.repository.PersonenRepository;
import de.propra.splitter.application.services.dto.PersonenForm;

@Service
public class PersonenService {
  private final PersonenRepository repository;

  public PersonenService(PersonenRepository repository) {
    this.repository = repository;
  }

  public void login(OAuth2AuthenticationToken token) {
    String name = token.getPrincipal().getAttribute("login");
    PersonenForm user = repository.findByName(name).orElse(null);
    if (user == null) {
      repository.save(new PersonenForm(name));
    }
  }

  public String getPersonNameByAuthToken(OAuth2AuthenticationToken auth) {
    return auth.getPrincipal().getAttribute("login");
  }

  public List<Person> getPersonen() {
    return repository.findAll().stream().map(pf -> new Person(pf.name())).toList();
  }

  public Person addPerson(String name) throws IllegalArgumentException {
    if (name.isBlank()) {
      throw new IllegalArgumentException();
    }

    repository.save(new PersonenForm(name));
    return new Person(name);
  }

  public Person getPersonByName(String name) {
    PersonenForm person = repository.findByName(name).orElseThrow(() -> new IllegalArgumentException("Person konnte nicht gefunden werden"));
    return new Person(person.name());
  }


  public List<Person> convertNamesToPersonen(List<String> names) {
    return names.stream().map(this::getPersonByName).toList();
  }

  public List<String> convertPersonenToNames(List<Person> personenListe) {
    return personenListe.stream().map(Person::name).toList();
  }
}