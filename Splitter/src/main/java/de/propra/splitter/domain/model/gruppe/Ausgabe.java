package de.propra.splitter.domain.model.gruppe;

import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import java.util.List;
import org.javamoney.moneta.Money;

class Ausgabe {

  private int id;
  private final String glaeubiger;
  private final List<String> schuldner;
  private final Money value;
  private final String grund;

  public Ausgabe(String glaeubiger, String schuldner, Money value, String grund) {
    this.glaeubiger = glaeubiger;
    this.schuldner = List.of(schuldner);
    this.value = value;
    this.grund = grund;
  }

  public Ausgabe(AusgabenForm form) {
    this.id = form.getId();
    this.glaeubiger = form.getGlaeubiger();
    this.schuldner = form.getSchuldner();
    this.value = form.getValue();
    this.grund = form.getGrund();
  }

  public String getGlaeubiger() {
    return glaeubiger;
  }

  public List<String> getSchuldner() {
    return schuldner;
  }

  public Money getValue() {
    return value;
  }

  @Override
  public String toString() {
    return "Ausgabe{ senderId=" + glaeubiger + ", empfaengerId="
        + schuldner + ", value=" + value + '}';
  }

  public AusgabenForm toForm() {
    return AusgabenForm.of(id, glaeubiger, schuldner, value.getNumber().doubleValueExact(), grund);
  }
}
