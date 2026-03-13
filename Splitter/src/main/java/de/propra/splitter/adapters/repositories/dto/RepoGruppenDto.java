package de.propra.splitter.adapters.repositories.dto;

import de.propra.splitter.application.services.dto.GruppenForm;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.persistence.Entity;
import org.springframework.data.annotation.PersistenceCreator;

@Entity
public class RepoGruppenDto {

  @javax.persistence.Id
  private Integer id = -1;
  private String name;
  private String personen;
  private boolean isOpenForTransaktionen;
  private String ausgaben;

  @PersistenceCreator
  public RepoGruppenDto(Integer id, String name, String personen, boolean isOpenForTransaktionen,
      String ausgaben) {
    this.id = id;
    this.name = name;
    this.personen = personen;
    this.isOpenForTransaktionen = isOpenForTransaktionen;
    this.ausgaben = ausgaben;
  }


  public RepoGruppenDto(GruppenForm form) {
    this.id = form.getId();
    this.name = form.getName();
    this.personen = serealizePersonen(form.getPersonen());
    this.isOpenForTransaktionen = form.isOpenForTransaktionen();
    this.ausgaben = serealizeAusgaben(form.getAusgaben());
  }

  public RepoGruppenDto() {

  }

  public void setId(int id) {
    this.id = id;
  }

  public int getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public List<String> getPersonen() {
    return deserializePersonen(personen);
  }

  public boolean isOpenForPersonen() {
    return ausgaben.isEmpty();
  }

  public boolean isOpenForTransaktionen() {
    return isOpenForTransaktionen;
  }

  public Set<Integer> getAusgaben() {
    return new HashSet<>(deserializeAusgaben(ausgaben));
  }

  public String serealizeAusgaben(Set<Integer> ausgaben) {
    return ausgaben.stream().map(ausgabe -> Integer.toString(ausgabe)).collect(
        Collectors.joining(";"));
  }

  public Set<Integer> deserializeAusgaben(String serializedAusgaben) {
    if (serializedAusgaben.isEmpty()) {
      return new HashSet<>();
    }
    Set<Integer> out = new HashSet<>();
    for (String ausgabe : serializedAusgaben.split(";")) {
      out.add(Integer.parseInt(ausgabe));
    }
    return out;
  }

  private String serealizePersonen(Collection<String> ids) {
    return ids.stream().collect(Collectors.joining(","));
  }

  private List<String> deserializePersonen(String serializedData) {
    if (serializedData.equals("")) {
      return new ArrayList<>();
    }
    List<String> out = new ArrayList<>();
    out.addAll(Arrays.asList(serializedData.split(",")));
    return out;
  }
}
