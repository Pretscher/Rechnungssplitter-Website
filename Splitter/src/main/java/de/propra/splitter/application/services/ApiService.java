package de.propra.splitter.application.services;

import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import de.propra.splitter.application.services.dto.GruppenForm;
import de.propra.splitter.application.services.exceptions.GroupNotFoundException;
import de.propra.splitter.domain.model.gruppe.Gruppe;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import net.minidev.json.JSONArray;
import net.minidev.json.JSONObject;
import org.springframework.stereotype.Service;

@SuppressFBWarnings("EI_EXPOSE_REP2")
@Service
public class ApiService {

  private final GruppenService gruppenService;

  public ApiService(GruppenService gruppenService) {
    this.gruppenService = gruppenService;
  }

  public JSONArray getGruppenInformationenByName(String userName) {
    List<JSONObject> objects = gruppenService.getGruppenForPerson(userName)
        .stream().map(gruppe -> {
          GruppenForm g = GruppenForm.of(gruppe.getName(), gruppe.getPersonen());
          g.setId(gruppe.getId());
          return g.getAsJson();
        }).toList();

    return toJsonArray(objects);
  }

  public JSONObject getGruppenInformationenDetails(int id) throws GroupNotFoundException {

    Gruppe gruppe = gruppenService.getGruppeById(id);
    GruppenForm form = GruppenForm.of(gruppe);

    form.setId(gruppe.getId());
    JSONObject gruppenDetailsDtoAsJson;
    gruppenDetailsDtoAsJson = fromGruppe(form);
    return gruppenDetailsDtoAsJson;
  }

  public void createAuslage(AusgabenForm form, int gruppenId) {
    gruppenService.addAusgabenFormToGruppe(form, gruppenId);
  }

  public JSONArray gleicheAus(int gruppenId) {
    List<AusgabenForm> ausgaben = gruppenService.gleicheGruppeAus(gruppenId);

    List<JSONObject> jsonObjects = ausgaben.stream().map(this::fromAusgleichsZahlung
    ).toList();

    return toJsonArray(jsonObjects);
  }

  public JSONArray toJsonArray(List<JSONObject> list) {
    JSONArray body = new JSONArray();
    body.addAll(list);
    return body;
  }

  private JSONObject fromAusgleichsZahlung(AusgabenForm ausgabe) {
    JSONObject gruppeAsJson = new JSONObject();
    gruppeAsJson.put("von", ausgabe.getGlaeubiger());
    gruppeAsJson.put("an", ausgabe.getSchuldner().stream().findFirst().get()); //always exists
    gruppeAsJson.put("cents", ausgabe.getCent());
    return gruppeAsJson;
  }

  public JSONObject fromGruppe(GruppenForm form) {
    Gruppe gruppe = gruppenService.toGruppe(form);
    JSONArray tmp = new JSONArray();
    gruppe.getAusgaben().forEach(aDto -> tmp.add(aDto.getAsJson()));

    JSONObject gruppeAsJson = new JSONObject();
    gruppeAsJson.put("gruppe", gruppe.getId());
    gruppeAsJson.put("name", gruppe.getName());
    gruppeAsJson.put("personen", gruppe.getPersonen());
    gruppeAsJson.put("geschlossen", !gruppe.getIsOpenForTransaktionen());
    gruppeAsJson.put("ausgaben", tmp);
    return gruppeAsJson;


  }

}
