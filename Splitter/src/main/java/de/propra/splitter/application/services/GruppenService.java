package de.propra.splitter.application.services;

import de.propra.splitter.application.services.repository.AusgabenRepository;
import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import de.propra.splitter.application.services.dto.GruppenForm;
import de.propra.splitter.application.services.exceptions.GroupNotFoundException;
import de.propra.splitter.application.services.repository.GruppenRepository;
import de.propra.splitter.domain.model.gruppe.Gruppe;
import de.propra.splitter.domain.model.person.Person;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;


@SuppressFBWarnings("EI_EXPOSE_REP2")
@Service
public class GruppenService {

  private final GruppenRepository gruppenRepository;
  private final AusgabenRepository ausgabenRepository;
  private final PersonenService personenService;

  public GruppenService(PersonenService personenService, GruppenRepository gruppenRepository,
      AusgabenRepository ausgabenRepository) {
    this.personenService = personenService;
    this.gruppenRepository = gruppenRepository;
    this.ausgabenRepository = ausgabenRepository;
  }

  public int addGruppe(GruppenForm gruppenForm, OAuth2AuthenticationToken auth)
      throws IllegalArgumentException, GroupNotFoundException {
    String ersteller = personenService.getPersonByName(auth.getPrincipal().getAttribute("login"))
        .name();
    gruppenForm.addPerson(ersteller);
    return gruppenRepository.save(gruppenForm);
  }

  //for api
  public int addGruppeForApi(GruppenForm gruppenForm)
      throws IllegalArgumentException, GroupNotFoundException {
    List<String> personen = new ArrayList<>(gruppenForm.getPersonen());
    personen.forEach(personenService::addPerson);

    return gruppenRepository.save(gruppenForm);
  }

  public List<GruppenForm> getGruppenForPerson(String person) {
    List<GruppenForm> all = gruppenRepository.findAll();
    return all.stream().filter(form -> form.getPersonen().contains(person)).toList();
  }

  public void addPersonIntoGruppe(Person person, int gruppenId)
      throws IllegalArgumentException, GroupNotFoundException {
    Gruppe gruppe = getGruppeById(gruppenId);
    if (personenService.getPersonen().contains(person)) {
      gruppe.addPerson(person.name());
    } else {
      throw new IllegalArgumentException("Person nicht gefunden");
    }
    save(gruppe);
  }

  public List<Person> getPersonenByGruppenId(int gruppenId) throws GroupNotFoundException {
    Gruppe gruppe = getGruppeById(gruppenId);
    List<String> allPersonen = personenService.getPersonen().stream().map(Person::name).toList();

    List<Person> out = new ArrayList<>();
    for (String personName : gruppe.getPersonen()) {
      if (allPersonen.contains(personName)) {
        out.add(personenService.getPersonByName(personName));
      }
    }
    return out;
  }


  public Map<Gruppe, List<String>> getGruppeListMap(String person) { //TODO dont use map
    Map<Gruppe, List<String>> returnGruppen = new HashMap<>();
    for (GruppenForm gruppe : getGruppenForPerson(person)) {
      returnGruppen.put(toGruppe(gruppe), gruppe.getPersonen());
    }
    return returnGruppen;
  }

  public Gruppe getGruppeById(int id) throws GroupNotFoundException {
    Optional<GruppenForm> out = gruppenRepository.findById(id);
    if (out.isEmpty()) {
      throw new GroupNotFoundException("Gruppe nicht gefunden");
    }
    return toGruppe(out.get());
  }


  public Set<AusgabenForm> getCombinedAusgabenByGruppenId(int gruppenId)
      throws IllegalStateException, GroupNotFoundException {
    Gruppe gruppe = getGruppeById(gruppenId);
    return gruppe.getAusgaben();
  }

  public List<AusgabenForm> gleicheGruppeAus(int gruppenId) throws GroupNotFoundException {
    Gruppe gruppe = getGruppeById(gruppenId);
    List<AusgabenForm> out = gruppe.schliesseGruppeUndGleicheAus();
    //gruppen state hat sich geändert, da nicht mehr open für transaktionen und personen.
    save(gruppe);
    return out;
  }

  public void handlePermissions(OAuth2AuthenticationToken token, int gruppenId)
      throws GroupNotFoundException {
    String name = personenService.getPersonNameByAuthToken(token);
    Gruppe gruppe = getGruppeById(gruppenId);
    if (!gruppe.getPersonen().contains(name)) {
      throw new SecurityException("Benutzer nicht in der Gruppe");
    }
  }

  public void addAusgabenFormToGruppe(AusgabenForm ausgabe, int gruppenId)
      throws GroupNotFoundException {
    int id = ausgabenRepository.save(ausgabe);
    AusgabenForm ausgabeWithId = ausgabenRepository.findById(id).get();
    Gruppe gruppe = getGruppeById(gruppenId);
    gruppe.addAusgabe(Set.of(ausgabeWithId));
    save(gruppe);
  }

  public void save(Gruppe gruppe) {
    gruppenRepository.save(GruppenForm.of(gruppe));
  }

  public Gruppe toGruppe(GruppenForm gruppenForm) {
    Set<AusgabenForm> ausgaben = new HashSet<>();
    for (int id : gruppenForm.getAusgaben()) {
      if (id != -1) {
        Optional<AusgabenForm> form = ausgabenRepository.findById(id);
        if (form.isEmpty()) {
          throw new IllegalStateException("AusgabenForm mit id " + id + " nicht gefunden");
        }
        ausgaben.add(form.get());
      }
    }
    return new Gruppe(gruppenForm.getId(), gruppenForm.getName(), gruppenForm.getPersonen(),
        !(ausgaben.size() > 0), gruppenForm.isOpenForTransaktionen(), ausgaben);
  }
}

