package de.propra.splitter.controller;

import de.propra.splitter.adapters.web.controller.ApiController;
import de.propra.splitter.adapters.web.controller.config.SecurityConfig;
import de.propra.splitter.application.services.dto.GruppenForm;
import java.util.HashSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import de.propra.splitter.application.services.ApiService;
import de.propra.splitter.application.services.GruppenService;
import net.minidev.json.JSONArray;
import net.minidev.json.JSONObject;
import de.propra.splitter.application.services.exceptions.GroupNotFoundException;
import de.propra.splitter.domain.model.gruppe.Gruppe;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.ArrayList;

@WebMvcTest(ApiController.class)
@Import(SecurityConfig.class)
class ApiControllerTest {
  @Autowired
  private MockMvc mvc;

  @MockBean
  private GruppenService gruppenService;

  @MockBean
  private ApiService apiService;

  @Test
  @DisplayName("Creating a gruppe works")
  void createGruppeWorks() throws Exception {

    JSONObject request = new JSONObject();
    request.put("name", "TestGruppe");
    JSONArray members = new JSONArray();
    members.add("Mick");
    members.add("Keith");
    members.add("Ronnie");
    request.put("personen", members);
    mvc.perform(MockMvcRequestBuilders.post("/api/gruppen").contentType(MediaType.APPLICATION_JSON_VALUE).content(request.toJSONString()))
        .andExpect(MockMvcResultMatchers.status().isCreated());
  }

  @Test
  @DisplayName("Creating a gruppe with now members throws 400")
  void creatingGruppeWithNoMembersFails() throws Exception {

    JSONObject request = new JSONObject();
    request.put("names", "TestGruppe");
    JSONArray members = new JSONArray();
    request.put("personen", members);
    mvc.perform(MockMvcRequestBuilders.post("/api/gruppen").contentType(MediaType.APPLICATION_JSON_VALUE).content(request.toJSONString()))
        .andExpect(MockMvcResultMatchers.status().isBadRequest());
  }

  @Test
  @DisplayName("Creating gruppe without a name gives 400")
  void createGruppeWithoutNameThrows400() throws Exception {
    JSONObject request = new JSONObject();
    JSONArray members = new JSONArray();
    members.add("Mick");
    members.add("Keith");
    members.add("Ronnie");
    request.put("personen", members);
    mvc.perform(MockMvcRequestBuilders.post("/api/gruppen").contentType(MediaType.APPLICATION_JSON_VALUE).content(request.toJSONString()))
        .andExpect(MockMvcResultMatchers.status().isBadRequest());
  }

  @Test
  @DisplayName("Creating gruppe without a name gives 400")
  void createGruppeWithEmptyNameThrows400() throws Exception {
    JSONObject request = new JSONObject();
    request.put("name", "");
    JSONArray members = new JSONArray();
    members.add("Mick");
    members.add("Keith");
    members.add("Ronnie");
    request.put("personen", members);
    mvc.perform(MockMvcRequestBuilders.post("/api/gruppen").contentType(MediaType.APPLICATION_JSON_VALUE).content(request.toJSONString()))
        .andExpect(MockMvcResultMatchers.status().isBadRequest());
  }

  @Test
  @DisplayName("Showing alle Gruppen works")
  void showingAllGruppenWorks() throws  Exception {
    List<JSONObject> obj = new ArrayList<>();

    JSONObject g1 = new JSONObject();
    g1.put("name", "");
    JSONArray m1 = new JSONArray();
    m1.add("Mick");
    m1.add("Keith");
    m1.add("Ronnie");
    g1.put("personen", m1);
    obj.add(g1);

    JSONObject g2 = new JSONObject();
    g2.put("name", "");
    JSONArray m2 = new JSONArray();
    m2.add("Mick");
    m2.add("Keith");
    m2.add("Ronnie");
    g2.put("personen", m2);
    obj.add(g2);

    JSONArray arr = new JSONArray();

    arr.addAll(obj);

    when(apiService.getGruppenInformationenByName(anyString())).thenReturn(arr);
    when(apiService.toJsonArray(any())).thenReturn(arr);

    JSONArray expectedContent = new JSONArray();

    expectedContent.add(g1);
    expectedContent.add(g2);

    mvc.perform(MockMvcRequestBuilders.get("/api/user/Blub/gruppen"))
        .andExpect(MockMvcResultMatchers.content().json(expectedContent.toJSONString()))
        .andExpect(MockMvcResultMatchers.status().isOk());
  }

  @Test
  @DisplayName("Gives empty JSONArray, if Person does not exist")
  void givesEmptyArrayIfPersonDoesNotExist() throws Exception {

    when(apiService.getGruppenInformationenByName(anyString())).thenReturn(new JSONArray());
    when(apiService.toJsonArray(any())).thenReturn(new JSONArray());


    mvc.perform(MockMvcRequestBuilders.get("/api/user/Bilbo/gruppen"))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content().json("[]"));
  }

  @Test
  @DisplayName("Gives empty JSONArray, if Person is in no gruppen")
  void givesEmptyArrayIfPersonIsInNoGruppen() throws Exception {

    when(apiService.getGruppenInformationenByName(anyString())).thenReturn(new JSONArray());
    when(apiService.toJsonArray(any())).thenReturn(new JSONArray());

    mvc.perform(MockMvcRequestBuilders.get("/api/user/Bilbo/gruppen"))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content().json("[]"));
  }

  @Test
  @DisplayName("Shows correct information to a gruppe")
  void showGruppenInformationenWorks() throws Exception {

    JSONObject ausgabeAsJson = new JSONObject();
    ausgabeAsJson.put("grund", "Ein Ring sie alle zu knechten");
    ausgabeAsJson.put("glaeubiger", "Sauron");
    ausgabeAsJson.put("cent", 20);
    ausgabeAsJson.put("schuldner", List.of("Frodo", "Bilbo"));

    JSONArray ausgabenArray = new JSONArray();
    ausgabenArray.add(ausgabeAsJson);

    JSONObject gruppeAsJson = new JSONObject();
    gruppeAsJson.put("gruppe", 2);
    gruppeAsJson.put("name", "TestGruppe");
    gruppeAsJson.put("personen", List.of("Person1", "Person2"));
    gruppeAsJson.put("geschlossen", true);
    gruppeAsJson.put("ausgaben", ausgabenArray);

    when(apiService.getGruppenInformationenDetails(2)).thenReturn(gruppeAsJson);

    mvc.perform(MockMvcRequestBuilders.get("/api/gruppen/2"))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content().json(gruppeAsJson.toJSONString()));
  }

  @Test
  @DisplayName("Gives 404 if gruppe does not exist")
  void gives404IfGruppeDoesNotExist() throws Exception {

    when(apiService.getGruppenInformationenDetails(2)).thenThrow(new GroupNotFoundException("Gruppe existiert nicht"));

    mvc.perform(MockMvcRequestBuilders.get("/api/gruppen/2"))
        .andExpect(MockMvcResultMatchers.status().isNotFound());
  }

  @Test
  @DisplayName("Schliessen der Gruppe funktioniert")
  void schliessenFunktioniert() throws Exception {
    Gruppe gruppe = new Gruppe(2,"Mittelerde",List.of(),
        true, true, new HashSet<>());
    when(gruppenService.getGruppeById(2)).thenReturn(gruppe);

    mvc.perform(MockMvcRequestBuilders.post("/api/gruppen/2/schliessen"))
        .andExpect(MockMvcResultMatchers.status().isOk());
  }

  @Test
  @DisplayName("Schliessen der Gruppe gibt 404 zurueck, wenn die Gruppe nicht existiert")
  void gibt404ZurueckWennNichtExistiert() throws Exception {
    when(gruppenService.getGruppeById(2)).thenThrow(new GroupNotFoundException("Gruppe existiert nicht"));

    mvc.perform(MockMvcRequestBuilders.post("/api/gruppen/2/schliessen"))
        .andExpect(MockMvcResultMatchers.status().isNotFound());
  }

  @Test
  @DisplayName("Eintragen von Auslagen funktioniert")
  void eintragenVonAuslagenFunktioniert() throws Exception {
    Gruppe gruppe = new Gruppe(2,"Moria",List.of("Morgoth"),
        true, true, new HashSet<>());
    when(gruppenService.getGruppeById(2)).thenReturn(gruppe);

    JSONObject ausgabe = new JSONObject();
    ausgabe.put("grund", "Neues Schwert");
    ausgabe.put("glaeubiger", "Isildur");
    ausgabe.put("cent", 20);
    JSONArray schuldner = new JSONArray();
    schuldner.add("Gandalf");
    schuldner.add("Gimli");
    ausgabe.put("schuldner", schuldner);

    mvc.perform(MockMvcRequestBuilders.post("/api/gruppen/2/auslagen").contentType(MediaType.APPLICATION_JSON_VALUE).content(ausgabe.toJSONString()))
        .andExpect(MockMvcResultMatchers.status().isCreated());
  }

  @Test
  @DisplayName("Eintragen von Auslagen gibt 404 zurueck, wenn die Gruppe nicht vorhanden ist")
  void eintragenVonAuslagenGibt404ZurueckWennGruppeNichtVorhanden() throws Exception {

    when(gruppenService.getGruppeById(2)).thenThrow(new GroupNotFoundException("Gruppe existiert nicht"));

    JSONObject ausgabe = new JSONObject();
    ausgabe.put("grund", "Neues Schwert");
    ausgabe.put("glaeubiger", "Isildur");
    ausgabe.put("cent", 20);
    JSONArray schuldner = new JSONArray();
    schuldner.add("Gandalf");
    schuldner.add("Gimli");
    ausgabe.put("schuldner", schuldner);


    mvc.perform(MockMvcRequestBuilders.post("/api/gruppen/2/auslagen").contentType(MediaType.APPLICATION_JSON_VALUE).content(ausgabe.toJSONString()))
        .andExpect(MockMvcResultMatchers.status().isNotFound());
  }

  @Test
  @DisplayName("Berechnen von Auslagen funktioniert")
  void berechneAuslagenFunktioniert() throws Exception {

    JSONObject object = new JSONObject();
    object.put("von", "Galadriel");
    object.put("an", "Gimli");
    object.put("cents", 200);

    JSONArray array = new JSONArray();
    array.add(object);
    when(apiService.gleicheAus(0)).thenReturn(array);

    mvc.perform(MockMvcRequestBuilders.get("/api/gruppen/0/ausgleich"))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content().json(array.toJSONString()));
  }

 @Test
  @DisplayName("Eintragen von Auslagen gibt 409 zurueck, wenn die Gruppe geschlossen ist")
  void eintragenVonAuslagenGibt409WennGruppeGeschlossen() throws Exception {
   Gruppe gruppe = new Gruppe(2,"Moria",List.of("Morgoth"),
       true, false, new HashSet<>());
    when(gruppenService.getGruppeById(2)).thenReturn(gruppe);


    JSONObject ausgabe = new JSONObject();
    ausgabe.put("grund", "Neues Schwert");
    ausgabe.put("glaeubiger", "Isildur");
    ausgabe.put("cent", 20);
    JSONArray schuldner = new JSONArray();
    schuldner.add("Gandalf");
    schuldner.add("Gimli");
    ausgabe.put("schuldner", schuldner);


    mvc.perform(MockMvcRequestBuilders.post("/api/gruppen/2/auslagen").contentType(MediaType.APPLICATION_JSON_VALUE).content(ausgabe.toJSONString()))
        .andExpect(MockMvcResultMatchers.status().isConflict());
  }

  @Test
  @DisplayName("Eintragen von Auslagen gibt 400 zurueck, wenn das JSON Dokument fehlerhaft ist")
  void eintragenVonAuslagenGibt400WennJSONFehlerhaft() throws Exception {
    Gruppe gruppe = new Gruppe(2,"Mittelerde",List.of("Morgoth"),
        true, false, new HashSet<>());
    when(gruppenService.getGruppeById(2)).thenReturn(gruppe);

    JSONObject ausgabe = new JSONObject();
    ausgabe.put("glaeubiger", "Isildur");
    ausgabe.put("cent", 20);
    JSONArray schuldner = new JSONArray();
    schuldner.add("Gandalf");
    schuldner.add("Gimli");
    ausgabe.put("schuldner", schuldner);


    mvc.perform(MockMvcRequestBuilders.post("/api/gruppen/2/auslagen").contentType(MediaType.APPLICATION_JSON_VALUE).content(ausgabe.toJSONString()))
        .andExpect(MockMvcResultMatchers.status().isBadRequest());
  }
}
