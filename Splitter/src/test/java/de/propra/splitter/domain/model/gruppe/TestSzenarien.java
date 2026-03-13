package de.propra.splitter.domain.model.gruppe;


import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import de.propra.splitter.domain.model.gruppe.dto.AusgabenForm;
import java.util.List;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TestSzenarien {//jens was here

  @Test
  @DisplayName("Szenario 1")
  void test1() {
    Gruppe gruppe = Gruppe.createDummyGroup("TestGruppe");
    gruppe.addAllMember(List.of("TestPerson1", "TestPerson2"));

    gruppe.addAusgabe(AusgabenForm.of("TestPerson1", List.of("TestPerson1", "TestPerson2"), Money.of(10, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("TestPerson1", List.of("TestPerson1", "TestPerson2"), Money.of(20, "EUR"), ""));

    List<AusgabenForm> ausgabe = gruppe.schliesseGruppeUndGleicheAus();
    assertThat(ausgabe).asList().hasSize(1);
    assertThat(
        ausgabe.get(0).equalsInValues(
            AusgabenForm.of("TestPerson2", "TestPerson1", 15, ""))).isTrue();
  }

  @Test
  @DisplayName("Szenario 2")
  void test2() {
    Gruppe gruppe = Gruppe.createDummyGroup("TestGruppe");
    gruppe.addAllMember(List.of("A", "B"));

    gruppe.addAusgabe(AusgabenForm.of("A", List.of("A", "B"), Money.of(10, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("B", List.of("A", "B"), Money.of(20, "EUR"), ""));

    List<AusgabenForm> ausgabe = gruppe.schliesseGruppeUndGleicheAus();
    assertThat(ausgabe).asList().hasSize(1);
    assertThat(
        ausgabe.get(0).equalsInValues(AusgabenForm.of("A", "B", 5, ""))).isTrue();
  }

  @Test
  @DisplayName("Szenario 3")
  void test3() {
    Gruppe gruppe = Gruppe.createDummyGroup("TestGruppe");
    gruppe.addAllMember(List.of("A", "B"));

    gruppe.addAusgabe(AusgabenForm.of("A", List.of("B"), Money.of(10, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("A", List.of("A", "B"), Money.of(20, "EUR"), ""));

    List<AusgabenForm> ausgabe = gruppe.schliesseGruppeUndGleicheAus();
    assertThat(ausgabe).asList().hasSize(1);
    assertThat(
        ausgabe.get(0).equalsInValues(AusgabenForm.of("B", "A", 20, ""))).isTrue();
  }

  @Test
  @DisplayName("Szenario 4")
  void test4() {
    Gruppe gruppe = Gruppe.createDummyGroup("TestGruppe");
    gruppe.addAllMember(List.of("A", "B", "C"));

    gruppe.addAusgabe(AusgabenForm.of("A", List.of("A", "B"), Money.of(10, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("B", List.of("B", "C"), Money.of(10, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("C", List.of("C", "A"), Money.of(10, "EUR"), ""));

    assertThat(gruppe.schliesseGruppeUndGleicheAus()).asList().isEmpty();

  }

  @Test
  @DisplayName("Szenario 5")
  void test5() {
    Gruppe gruppe = Gruppe.createDummyGroup("TestGruppe");
    gruppe.addAllMember(List.of("Anton", "Berta", "Christian"));

    gruppe.addAusgabe(AusgabenForm.of("Anton", List.of("Anton", "Berta", "Christian"), Money.of(60, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("Berta", List.of("Anton", "Berta", "Christian"), Money.of(30, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("Christian", List.of("Berta", "Christian"), Money.of(100, "EUR"), ""));

    List<AusgabenForm> ausgabe = gruppe.schliesseGruppeUndGleicheAus();
    assertThat(ausgabe).asList().hasSize(2);
    assertThat(ausgabe.stream()
        .anyMatch(a -> a.equalsInValues(AusgabenForm.of("Berta", "Anton", 30, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(a -> a.equalsInValues(AusgabenForm.of("Berta", "Christian", 20, "")))).isTrue();
  }

  @Test
  @DisplayName("Szenario 6")
  void test6() {
    Gruppe gruppe = Gruppe.createDummyGroup("TestGruppe");

    gruppe.addAllMember(List.of("A", "B", "C", "D", "E", "F"));

    gruppe.addAusgabe(AusgabenForm.of("A", List.of("A", "B", "C", "D", "E", "F"), Money.of(564, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("B", List.of("B", "A"), Money.of(38.58, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("B", List.of("B", "A", "D"), Money.of(38.58, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("C", List.of("C", "E", "F"), Money.of(82.11, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("D", List.of("A", "B", "C", "D", "E", "F"), Money.of(96, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("F", List.of("B", "E", "F"), Money.of(95.37, "EUR"), ""));

    List<AusgabenForm> ausgabe = gruppe.schliesseGruppeUndGleicheAus();

    assertThat(ausgabe).asList().hasSize(5);
    assertThat(ausgabe.stream()
        .anyMatch(
            a -> a.equalsInValues(AusgabenForm.of("B", "A", 96.78, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(
            a -> a.equalsInValues(AusgabenForm.of("C", "A",55.26, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(
            a -> a.equalsInValues(AusgabenForm.of("D", "A",26.86, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(
            a -> a.equalsInValues(AusgabenForm.of("E", "A", 169.16, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(
            a -> a.equalsInValues(AusgabenForm.of("F", "A", 73.79, "")))).isTrue();
  }

  @Test
  @DisplayName("Szenario 7")
  void test7() {
    Gruppe gruppe = Gruppe.createDummyGroup("TestGruppe");

    gruppe.addAllMember(List.of("A", "B", "C", "D", "E", "F", "G"));

    gruppe.addAusgabe(AusgabenForm.of("D", List.of("D", "F"), Money.of(20, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("G", List.of("B"), Money.of(10, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("E", List.of("A", "C", "E"), Money.of(75, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("F", List.of("A", "F"), Money.of(50, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("E", List.of("D"), Money.of(40, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("F", List.of("B", "F"), Money.of(40, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("F", List.of("C"), Money.of(5, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("G", List.of("A"), Money.of(30, "EUR"), ""));

    List<AusgabenForm> ausgabe = gruppe.schliesseGruppeUndGleicheAus();
    assertThat(ausgabe).asList().hasSize(5);
    assertThat(ausgabe.stream()
        .anyMatch(a -> a.equalsInValues(AusgabenForm.of("A", "F", 40, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(a -> a.equalsInValues(AusgabenForm.of("A", "G", 40, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(a -> a.equalsInValues(AusgabenForm.of("B", "E", 30, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(a -> a.equalsInValues(AusgabenForm.of("C", "E", 30, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(a -> a.equalsInValues(AusgabenForm.of("D", "E", 30, "")))).isTrue();
  }

  @Test
  @DisplayName("Szenario 8")
  void test8() {
    Gruppe gruppe = Gruppe.createDummyGroup("TestGruppe");

    gruppe.addAllMember(List.of("A", "B", "C","D","E","F"));

    gruppe.addAusgabe(AusgabenForm.of("A", List.of("D"), Money.of(60, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("B", List.of("E"), Money.of(30, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("C", List.of("F"), Money.of(20, "EUR"), ""));
    gruppe.addAusgabe(AusgabenForm.of("D", List.of("C"), Money.of(10, "EUR"), ""));

    List<AusgabenForm> ausgabe = gruppe.schliesseGruppeUndGleicheAus();
    assertThat(ausgabe).asList().hasSize(4);
    assertThat(ausgabe.stream()
        .anyMatch(a -> a.equalsInValues(AusgabenForm.of("E", "B",30, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(a -> a.equalsInValues(AusgabenForm.of("D", "A",50, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(a -> a.equalsInValues(AusgabenForm.of("F", "A",10, "")))).isTrue();
    assertThat(ausgabe.stream()
        .anyMatch(a -> a.equalsInValues(AusgabenForm.of("F", "C",10, "")))).isTrue();
  }
}