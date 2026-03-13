package de.propra.splitter.domain.model.gruppe.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import net.minidev.json.JSONObject;
import org.javamoney.moneta.Money;

/**
 * Ausgabenform used for input and output of the webcontroller and api. Used for Ausgaben with
 * multiple empfeangers when the user wants to split the bill, and the transactions the algorithm
 * generates for the group. In the latter case, to get the one and only empfaenger, use
 * getFirstSchuldner().
 */
public class AusgabenForm {

  private int id;
  @NotNull
  @NotBlank
  private final String glaeubiger;
  @NotNull
  @NotEmpty
  private final List<String> schuldner;
  private final Money value;

  @NotNull
  @NotBlank
  private final String grund;

  /**
   * Constructor for spring. Has both normal value and cent value as an option for spring to set,
   * because we need cents in the api but dont want to use that throughout the entire project.
   */
  private AusgabenForm(String glaeubiger, List<String> schuldner, Double value, Integer cent,
      String grund) {
    this.id = -1;
    this.glaeubiger = glaeubiger;
    this.schuldner = schuldner;

    if (cent != null) {
      this.value = Money.of((double) cent / 100.0, "EUR");
    } else if (value != null) {
      this.value = Money.of((double) Math.round(value * 100) / 100, "EUR");
    } else {
      throw new IllegalArgumentException("cent and value are both null");
    }

    this.grund = grund;
  }

  public static AusgabenForm of(String glaeubiger, List<String> schuldner, double value,
      String grund) {
    return new AusgabenForm(glaeubiger, schuldner, value, null, grund);
  }

  public static AusgabenForm of(String glaeubiger, String schuldner, double value,
      String grund) {
    return new AusgabenForm(glaeubiger, List.of(schuldner), value, null, grund);
  }

  public static AusgabenForm of(String glaeubiger, List<String> schuldner, int cent, String grund) {
    return new AusgabenForm(glaeubiger, schuldner, null, cent, grund);
  }

  public static AusgabenForm of(String glaeubiger, List<String> schuldner, Money value,
      String grund) {
    return new AusgabenForm(glaeubiger, schuldner, value.getNumber().doubleValueExact(), null,
        grund);
  }

  //for database
  public static AusgabenForm of(int id, String glaeubiger, List<String> schuldner, double value,
      String grund) {
    AusgabenForm out = new AusgabenForm(glaeubiger, schuldner, value, null, grund);
    out.setId(id);
    return out;
  }

  private void setId(int id) {
    this.id = id;
  }

  public int getId() {
    return this.id;
  }

  public String getGrund() {
    return grund;
  }


  public String getGlaeubiger() {
    return glaeubiger;
  }

  //For passing down to the group (from this formular on we never want to use raw numbers again)
  public Money getValue() {
    return value;
  }

  //for webcontroller
  public double getValueAsDouble() {
    return value.getNumber().doubleValueExact();
  }

  //for api
  public int getCent() {
    return value.getNumber().numberValue(BigDecimal.class)
        .setScale(2, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).intValueExact();
  }

  public List<String> getSchuldner() {
    return new ArrayList<>(schuldner);
  }


  /**
   * Returns the first schuldner in the set. Used for transactions from the algorithm, where we only
   * have one empfaenger per ausgabe.
   *
   * @return name of first schuldner
   */
  public String getFirstSchuldner() {
    return schuldner.stream().findFirst().get();
  }

  public JSONObject getAsJson() {
    JSONObject gruppeAsJson = new JSONObject();

    gruppeAsJson.put("glaeubiger", this.glaeubiger);
    gruppeAsJson.put("schuldner", this.schuldner);
    gruppeAsJson.put("cent", this.getCent());
    gruppeAsJson.put("grund", this.grund);
    return gruppeAsJson;
  }

  @Override
  public String toString() {
    String empfaengerString = "";
    for (String e : schuldner) {
      empfaengerString += e + ",";
    }

    return glaeubiger + ","
        + empfaengerString
        + value.getNumber().doubleValueExact() + ","
        + grund;
  }

  public static AusgabenForm fromString(String serialized) {
    String[] parts = serialized.split(",");
    List<String> empfaenger = new ArrayList<>();
    empfaenger.addAll(Arrays.asList(parts).subList(1, parts.length - 2));

    return new AusgabenForm(
        parts[0],
        empfaenger,
        Double.parseDouble(parts[parts.length - 2]), null,
        parts[parts.length - 1]
    );
  }

  public boolean equalsInValues(AusgabenForm toCompare) {
    return this.glaeubiger.equals(toCompare.glaeubiger)
        && this.value.equals(toCompare.value)
        && this.schuldner.size() == toCompare.schuldner.size();
  }
}
