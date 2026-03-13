package de.propra.splitter.adapters.web.controller;

import com.fasterxml.jackson.databind.JsonMappingException;
import de.propra.splitter.application.services.ApiService;
import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import de.propra.splitter.application.services.dto.GruppenForm;
import de.propra.splitter.application.services.exceptions.GroupNotFoundException;
import de.propra.splitter.domain.model.gruppe.Gruppe;
import javax.validation.Valid;
import net.minidev.json.JSONArray;
import net.minidev.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import de.propra.splitter.application.services.GruppenService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;


@RestController
@RequestMapping(path = "/api")
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class ApiController {

  private final GruppenService gruppenService;

  private final ApiService apiService;

  public ApiController(GruppenService gruppenService,
      ApiService apiService) {
    this.gruppenService = gruppenService;
    this.apiService = apiService;
  }


  @PostMapping("/gruppen")
  public ResponseEntity<String> createGuppe(@RequestBody @Valid GruppenForm gruppenForm) {
    //we have to do this here, because the webcontroller has to be able to give an empty person-set
    //to the form
    if (gruppenForm.getPersonen().size() < 1) {
      return new ResponseEntity<>("Gruppe muss eine Personen haben!", HttpStatus.BAD_REQUEST);
    }
    int id = gruppenService.addGruppeForApi(gruppenForm);
    return new ResponseEntity<>(Integer.toString(id), HttpStatus.CREATED);
  }

  @GetMapping(path = "/user/{GITHUB_LOGIN}/gruppen", produces = MediaType.APPLICATION_JSON_VALUE)
  public JSONArray getGruppeByName(@PathVariable("GITHUB_LOGIN") String userName) {
    return apiService.getGruppenInformationenByName(userName);
  }

  @GetMapping(path = "/gruppen/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  public JSONObject getGruppenInformationen(@PathVariable("id") String id)
      throws GroupNotFoundException {
    try {
      int gruppenId = Integer.parseInt(id);
      return apiService.getGruppenInformationenDetails(gruppenId);
    } catch (Exception e) {
      throw new GroupNotFoundException("Gruppe konnte nicht gefunden werden, ID ungültig!");
    }
  }

  @PostMapping(path = "/gruppen/{ID}/auslagen", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> trageEin(@PathVariable("ID") String gruppenId,
      @RequestBody @Valid AusgabenForm form) throws GroupNotFoundException {
    Gruppe gruppe;
    try {
      int id = Integer.parseInt(gruppenId);
      gruppe = gruppenService.getGruppeById(id);
    } catch (Exception e) {
      throw new GroupNotFoundException("Gruppe konnte nicht gefunden werden! ID ungültig");
    }
    if (!gruppe.getIsOpenForTransaktionen()) {
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    }

    apiService.createAuslage(form, gruppe.getId());

    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @PostMapping(path = "/gruppen/{ID}/schliessen")
  public ResponseEntity<Void> schliesseGruppe(@PathVariable("ID") String id) {
    Gruppe gruppe;
    try {
      int gruppenId = Integer.parseInt(id);
      gruppe = gruppenService.getGruppeById(gruppenId);
    } catch (Exception e) {
      throw new GroupNotFoundException("Gruppe konnte nicht gefunden werden! ID ungültig");
    }

    gruppe.schliesseGruppe();
    gruppenService.save(gruppe);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @ExceptionHandler({JsonMappingException.class})
  public ResponseEntity<Void> handleJsonMappingException() {
    return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(GroupNotFoundException.class)
  public ResponseEntity<Void> handleGroupNotFoundException() {
    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
  }

  @GetMapping(path = "/gruppen/{ID}/ausgleich")
  public JSONArray gruppeAusgleichen(@PathVariable("ID") String gruppenId) {
    JSONArray array;
    try {
      int id = Integer.parseInt(gruppenId);
      array = apiService.gleicheAus(id);
    } catch (Exception e) {
      throw new GroupNotFoundException("Gruppe konnte nicht gefunden werden! ID ungültig");
    }

    return array;
  }
}
