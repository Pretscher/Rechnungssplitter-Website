package de.propra.splitter.application.services.dto;

import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import net.minidev.json.JSONObject;
import de.propra.splitter.domain.model.gruppe.Gruppe;

public class GruppenForm {

  private int id = -1;
  @Size(min = 1, max = 30)
  @NotBlank
  @NotNull
  private final String name;
  @NotNull
  private final List<String> personen;

  private boolean isOpenForPersonen;
  private boolean isOpenForTransaktionen;
  private final Set<Integer> ausgaben;

  /**
   * for api, if we want to instantiate this form from the index.html we need put in an empty Set of
   * personen. Validation if the personen-list is empty has to go to he api-controller as a
   * consequence
   *
   * @param name     gruppenName
   * @param personen can be empty! Do the validation in the api-controller
   */
  private GruppenForm(String name, List<String> personen) {
    this.name = name;
    if (personen != null) {
      this.personen = new ArrayList<>(personen);
    } else {
      this.personen = new ArrayList<>();
    }
    this.isOpenForPersonen = true;
    this.isOpenForTransaktionen = true;
    this.ausgaben = new HashSet<>();
  }

  public static GruppenForm of(int gruppenId, String name, List<String> personen,
      boolean isOpenForPersonen, boolean isOpenForTransaktionen, Set<Integer> ausgaben) {
    GruppenForm form = new GruppenForm(name, personen);
    form.setId(gruppenId);
    form.setOpenForPersonen(isOpenForPersonen);
    form.setOpenForTransaktionen(isOpenForTransaktionen);
    form.setAusgaben(ausgaben);
    return form;
  }

  public static GruppenForm of(Gruppe gruppe) {
    GruppenForm form = new GruppenForm(gruppe.getName(), gruppe.getPersonen());
    form.setId(gruppe.getId());
    form.setOpenForPersonen(gruppe.isOpenForPersonen());
    form.setOpenForTransaktionen(gruppe.getIsOpenForTransaktionen());
    form.setAusgaben(
        gruppe.getAusgaben().stream().map(AusgabenForm::getId).collect(Collectors.toSet()));
    return form;
  }

  /**
   * Use this for tests etc, because the personen and id are added after the creation of the object
   * if we aren't using the api
   *
   * @param name GruppenName
   */
  public static GruppenForm of(String name) {
    return new GruppenForm(name, new ArrayList<>());
  }

  public static GruppenForm of(String name, List<String> personen) {
    return new GruppenForm(name, personen);
  }

  //datenbank members ------------------------------------------------------------------------------
  public void setId(int id) {
    this.id = id;
  }

  public void setOpenForTransaktionen(boolean isOpenForTransaktionen) {
    this.isOpenForTransaktionen = isOpenForTransaktionen;
  }

  public void setOpenForPersonen(boolean isOpenForPersonen) {
    this.isOpenForPersonen = isOpenForPersonen;
  }

  public void setPersonen(List<String> personen) {
    this.personen.addAll(personen);
  }

  public void addPerson(String person) {
    this.personen.add(person);
  }

  public void setAusgaben(Set<Integer> ausgaben) {
    this.ausgaben.addAll(ausgaben);
  }

  //------------------------------------------------------------------------------------------------
  public Set<Integer> getAusgaben() {
    return new HashSet<>(ausgaben);
  }

  public boolean isOpenForTransaktionen() {
    return isOpenForTransaktionen;
  }

  public int getId() {
    return this.id;
  }

  public String getName() {
    return name;
  }

  public List<String> getPersonen() {
    return List.copyOf(personen);
  }

  public JSONObject getAsJson() {
    JSONObject gruppeAsJson = new JSONObject();
    gruppeAsJson.put("gruppe", this.id);
    gruppeAsJson.put("name", this.name);
    gruppeAsJson.put("personen", this.personen);
    return gruppeAsJson;
  }


  public boolean equalsInValues(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    GruppenForm that = (GruppenForm) o;
    return isOpenForPersonen == that.isOpenForPersonen
        && isOpenForTransaktionen == that.isOpenForTransaktionen
        && name.equals(that.name)
        && personen.equals(that.personen)
        && ausgaben.equals(that.ausgaben);
  }
}
