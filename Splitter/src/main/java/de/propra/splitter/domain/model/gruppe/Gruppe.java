package de.propra.splitter.domain.model.gruppe;

import de.propra.splitter.annotations.AggregateRoot;
import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AggregateRoot
public class Gruppe {

  final int gruppenId;
  String name;
  private boolean isOpenForPersonen = true;
  private boolean isOpenForTransaktionen = true;
  private final List<String> personen = new ArrayList<>();
  private final Set<Ausgabe> ausgaben = new HashSet<>();


  public Gruppe(int gruppenId, String name, List<String> personen, boolean isOpenForPersonen,
      boolean isOpenForTransaktionen, Set<AusgabenForm> ausgaben) {
    this.gruppenId = gruppenId;
    this.name = name;
    this.personen.addAll(personen);
    this.isOpenForPersonen = isOpenForPersonen;
    this.isOpenForTransaktionen = isOpenForTransaktionen;
    this.ausgaben.addAll(ausgaben.stream().map(Ausgabe::new).collect(Collectors.toSet()));
  }

  //for testing purposes
  public static Gruppe createDummyGroup(String name) {
    return new Gruppe(-1, name, List.of(), true, true, Set.of());
  }

  public void addPerson(String person) throws IllegalArgumentException {
    if (personen.contains(person)) {
      throw new IllegalArgumentException("Person already in Group");
    }
    if (isOpenForPersonen) {
      personen.add(person);
    }
  }

  public void addAllMember(List<String> personen) {
    if (isOpenForPersonen) {
      this.personen.addAll(personen);
    }
  }

  public List<String> getPersonen() {
    return List.copyOf(personen);
  }

  public Set<AusgabenForm> getAusgaben() {
    return Set.copyOf(ausgaben.stream().map(Ausgabe::toForm).collect(Collectors.toSet()));
  }


  // wir speichern auch die Ausgaben mit allen empfaengern, weil sonst schwer rekonstruierbar
  public void addAusgabe(AusgabenForm dto)
      throws IllegalArgumentException, IllegalStateException {
    if (!personen.contains(dto.getGlaeubiger())) {
      throw new IllegalArgumentException("Sender ist nicht in der Gruppe.");
    }
    for (String schuldner : dto.getSchuldner()) {
      if (!personen.contains(schuldner)) {
        throw new IllegalArgumentException("Empfaenger ist nicht in der Gruppe");
      }
    }

    if (!isOpenForTransaktionen) {
      throw new IllegalStateException(
          "Es können keine Ausgaben nach dem Ausgleich getätigt werden!");
    }
    isOpenForPersonen = false;
    ausgaben.add(new Ausgabe(dto));
  }

  public void addAusgabe(Set<AusgabenForm> dto)
      throws IllegalArgumentException, IllegalStateException {
    for (AusgabenForm ausgabe : dto) {
      addAusgabe(ausgabe);
    }
  }

  public List<AusgabenForm> schliesseGruppeUndGleicheAus() {
    schliesseGruppe();
    return gleicheAus();
  }

  private List<AusgabenForm> gleicheAus() {
    return MinimizationAlgorithm.minimaleTransaktionen(ausgaben).stream().map(Ausgabe::toForm)
        .toList();
  }

  public void schliesseGruppe() {
    isOpenForTransaktionen = false;
    isOpenForPersonen = false;
  }

  public boolean getIsOpenForTransaktionen() {
    return isOpenForTransaktionen;
  }

  public int getId() {
    return gruppenId;
  }

  public String getName() {
    return name;
  }

  public boolean isOpenForPersonen() {
    return isOpenForPersonen;
  }
}