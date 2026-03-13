package de.propra.splitter.adapters.repositories.dto;

import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import javax.persistence.Entity;
import javax.persistence.Id;
import org.springframework.data.annotation.PersistenceCreator;

@Entity
public class RepoAusgabenDto {

  @Id
  int id;
  String glaeubiger;
  String schuldner;
  double betrag;
  String grund;

  @PersistenceCreator
  public RepoAusgabenDto(Integer id, String glaeubiger, String schuldner, Double betrag,
      String grund) {
    this.id = id;
    this.glaeubiger = glaeubiger;
    this.schuldner = schuldner;
    this.betrag = betrag;
    this.grund = grund;
  }

  public RepoAusgabenDto(AusgabenForm ausgabe) {
    this.id = ausgabe.getId();
    this.glaeubiger = ausgabe.getGlaeubiger();
    this.schuldner = serealizePersonen(ausgabe.getSchuldner());
    this.betrag = ausgabe.getValue().getNumber().doubleValue();
    this.grund = ausgabe.getGrund();
  }

  public RepoAusgabenDto() {
  }

  public int getId() {
    return id;
  }

  public String getGlaeubiger() {
    return glaeubiger;
  }

  public List<String> getSchuldner() {
    return deserializePersonen(schuldner);
  }

  public double getBetrag() {
    return betrag;
  }

  public String getGrund() {
    return grund;
  }

  private List<String> deserializePersonen(String serializedData) {
    if (serializedData.equals("")) {
      return new ArrayList<>();
    }
    List<String> out = new ArrayList<>();
    out.addAll(Arrays.asList(serializedData.split(",")));
    return out;
  }

  private String serealizePersonen(Collection<String> ids) {
    return ids.stream().collect(Collectors.joining(","));
  }

  public void setId(int id) {
    this.id = id;
  }

  public AusgabenForm toForm() {
    return AusgabenForm.of(id, glaeubiger, getSchuldner(), betrag, grund);
  }
}
