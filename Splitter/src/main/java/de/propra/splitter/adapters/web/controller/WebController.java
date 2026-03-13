package de.propra.splitter.adapters.web.controller;

import de.propra.splitter.application.services.GruppenService;
import de.propra.splitter.application.services.PersonenService;
import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import de.propra.splitter.application.services.dto.GruppenForm;
import de.propra.splitter.domain.model.gruppe.Gruppe;
import de.propra.splitter.domain.model.person.Person;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@SuppressFBWarnings("EI_EXPOSE_REP2")
@Controller
public class WebController {

  private final GruppenService gruppenService;
  private final PersonenService personenService;

  public WebController(GruppenService gruppenService, PersonenService personenService) {
    this.gruppenService = gruppenService;
    this.personenService = personenService;
  }

  @GetMapping("/")
  String getPersonenInformation(OAuth2AuthenticationToken auth) {
    personenService.login(auth);
    return "redirect:/home";
  }

  @GetMapping("/home")
  String getMainSite(Model model, OAuth2AuthenticationToken auth) {

    Map<Gruppe, List<String>> gruppen = gruppenService.getGruppeListMap(
        personenService.getPersonNameByAuthToken(auth));
    model.addAttribute("gruppen", gruppen);
    model.addAttribute("user", auth.getPrincipal().getAttribute("login"));
    return "index";
  }

  @GetMapping("/gruppe")
  String gruppenShower(Model m, @RequestParam int id, OAuth2AuthenticationToken auth) {
    gruppenService.handlePermissions(auth, id);
    Gruppe gruppe = gruppenService.getGruppeById(id);

    m.addAttribute("id", id);
    List<String> personen = personenService.convertPersonenToNames(
        gruppenService.getPersonenByGruppenId(id));
    m.addAttribute("personen", personen);
    m.addAttribute("gruppe", gruppenService.getGruppeById(id));
    m.addAttribute("showAusgabenButton", gruppe.getIsOpenForTransaktionen());

    if (gruppe.isOpenForPersonen()) {
      return "personViewer";
    } else {
      m.addAttribute("ausgaben", gruppenService.getCombinedAusgabenByGruppenId(id));
      return "ausgabenViewer";
    }
  }

  @PostMapping("/addGruppe")
  String addGruppe(@Valid @ModelAttribute("GruppenName") GruppenForm gruppenForm,
      OAuth2AuthenticationToken auth) {
    gruppenService.addGruppe(gruppenForm, auth);
    return "redirect:/home";
  }

  @GetMapping("/gruppe/addPerson")
  String addPersonGet(Model m, @RequestParam int id) {
    m.addAttribute("id", id);
    return "addPerson";
  }

  @PostMapping("/gruppe/addPerson")
  String addPerson(@Size(min = 1, max = 40) @NotBlank String newUser, @RequestParam int id,
      OAuth2AuthenticationToken auth) {
    gruppenService.handlePermissions(auth, id);
    Person person = personenService.addPerson(newUser);
    gruppenService.addPersonIntoGruppe(person, id);
    return "redirect:/gruppe?id=" + id;
  }

  @GetMapping("/gruppe/addAusgabe")
  String addAusgabeGet(Model m, @RequestParam int id, OAuth2AuthenticationToken auth) {
    gruppenService.handlePermissions(auth, id);
    String sender = personenService.getPersonByName(auth.getPrincipal().getAttribute("login"))
        .name();
    List<String> empfaenger = gruppenService.getGruppeById(id).getPersonen();
    AusgabenForm ausgabe = AusgabenForm.of(sender, empfaenger, 0.0, "");
    m.addAttribute("ausgabe", ausgabe);
    m.addAttribute("id", id);
    return "addAusgabe";
  }

  @PostMapping("/gruppe/addAusgabe")
  String addAusgabe(@Valid @ModelAttribute("ausgabe") AusgabenForm ausgabe, @RequestParam int id,
      OAuth2AuthenticationToken auth) {
    gruppenService.handlePermissions(auth, id);
    gruppenService.addAusgabenFormToGruppe(ausgabe, id);
    return "redirect:/gruppe?id=" + id;
  }

  @GetMapping("/gruppe/showMembers")
  String showMembersInGroup(@RequestParam int id, Model m, OAuth2AuthenticationToken auth) {
    gruppenService.handlePermissions(auth, id);
    m.addAttribute("gruppe", gruppenService.getGruppeById(id));
    m.addAttribute("personen",
        gruppenService.getPersonenByGruppenId(id).stream().map(Person::name).toList());
    return "memberViewer";
  }

  @PostMapping("/gruppe/gruppeAusgleichen")
  String gleicheAusgabenAus(int id) {
    return "redirect:/gruppe/ausgleichen?id=" + id;
  }

  @GetMapping("/gruppe/ausgleichen")
  String getAusgleichenView(Model m, @RequestParam int id, OAuth2AuthenticationToken auth) {
    gruppenService.handlePermissions(auth, id);
    List<AusgabenForm> ausgaben = gruppenService.gleicheGruppeAus(id);
    m.addAttribute("ausgleichsZahlungen", ausgaben);
    return "AusgleichsView";
  }

  @ExceptionHandler(IllegalArgumentException.class)
  ResponseEntity<String> checkForIllegalArgument(IllegalArgumentException ex) {
    HttpStatus status = switch (ex.getMessage()) {
      case "Person konnte nicht gefunden werden" -> HttpStatus.BAD_REQUEST;
      case "Gruppe konnte nicht gefunden werden" -> HttpStatus.BAD_REQUEST;
      case "Sender ist nicht in der Gruppe." -> HttpStatus.FORBIDDEN;
      default -> HttpStatus.BAD_REQUEST;
    };
    return new ResponseEntity<>(ex.getMessage(), status);
  }

  @ExceptionHandler(SecurityException.class)
  ResponseEntity<String> checkForSecurityException() {
    return new ResponseEntity<>(HttpStatus.FORBIDDEN);
  }
}
