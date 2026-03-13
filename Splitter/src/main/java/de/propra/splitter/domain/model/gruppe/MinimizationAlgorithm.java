package de.propra.splitter.domain.model.gruppe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Queue;
import java.util.Set;
import javax.money.Monetary;

import org.javamoney.moneta.Money;

class MinimizationAlgorithm {

  private MinimizationAlgorithm() {
  }

  static List<Ausgabe> minimaleTransaktionen(Set<Ausgabe> ausgaben) {
    HashMap<String, Money> schulden = new HashMap<>();
    HashMap<String, Money> ausleihen = new HashMap<>();
    caculateBoni(ausgaben, schulden, ausleihen);

    Map<Integer, String> positiveIndexToId = new HashMap<>();
    Map<Integer, String> negativeIndexToId = new HashMap<>();
    //we use arrays in the algorithm for cache-efficiency and simplicity
    Money[] positiveArray = mapToArray(schulden, positiveIndexToId);
    Money[] negativeArray = mapToArray(ausleihen, negativeIndexToId);
    return algorithm(positiveArray, negativeArray, positiveIndexToId, negativeIndexToId);
  }

  /**
   * Wir nutzen eine Breitensuche, um die beste Folge von Transaktionen zu finden. Das ist sinnvoll,
   * da wir so sofort terminieren können, wenn in irgendeinem Zweig des Algorithmus ein
   * vollständiger Weg gefunden wurde.
   *
   * @param schuldenOriginal    Enthält die Summe der Schulden einer Person
   * @param ausleihenOriginal   Enthält die Summe des zu empfangenden Geldes einer Person
   * @param positiveIndexToName Enthält das Mapping vom Index im schuldenOriginal Array zur
   *                            personenId. So kann der Algorithmus sinnvolle Ausgaben-Objekte
   *                            zurückgeben.
   * @param negativeIndexToName Enthält das Mapping vom Index im ausleihenOriginal Array zur
   *                            personenId
   * @return Die minimale Anzahl an Transaktionen, die erreicht werden kann
   */
  private static List<Ausgabe> algorithm(Money[] schuldenOriginal, Money[] ausleihenOriginal,
      Map<Integer, String> positiveIndexToName, Map<Integer, String> negativeIndexToName) {
    Queue<Weg> wege = new LinkedList<>();
    Weg originWeg = new Weg(schuldenOriginal, ausleihenOriginal);
    wege.add(originWeg);
    while (!wege.isEmpty()) {
      originWeg = wege.poll();
      //ever step that follows this node (any combination of positive and negative indices) 
      //manipulates the data of this node,
      //so we have to copy the data for every possible step to come.
      Weg[][] copies = createCopies(originWeg, schuldenOriginal, ausleihenOriginal);
      for (int currentPositiveIndex = 0; currentPositiveIndex < schuldenOriginal.length;
          currentPositiveIndex++) { //performance idea: extract next indices from heaps
        for (int currentNegativeIndex = 0; currentNegativeIndex < ausleihenOriginal.length;
            currentNegativeIndex++) {
          //copy doesnt exist if the transaction is useless (one of the nodes is already 0)
          if (copies[currentPositiveIndex][currentNegativeIndex] != null) {
            Weg currentWeg = copies[currentPositiveIndex][currentNegativeIndex];

            Money amount = minMoney(currentWeg.ausleihen[currentNegativeIndex],
                currentWeg.schulden[currentPositiveIndex]);

            currentWeg.ausleihen[currentNegativeIndex] = currentWeg.ausleihen[currentNegativeIndex].add(
                amount);
            currentWeg.schulden[currentPositiveIndex] = currentWeg.schulden[currentPositiveIndex].subtract(
                amount);
            currentWeg.ausgaben.add(new Ausgabe(positiveIndexToName.get(currentPositiveIndex),
                negativeIndexToName.get(currentNegativeIndex), amount,
                "Transaktion aus dem algorithmus"));
            if (currentWeg.getUsedPositiveNodeCount() == schuldenOriginal.length) {
              return currentWeg.ausgaben;
            }

            wege.add(currentWeg);
          }
        }
      }
    }
    return new ArrayList<>(); //can't be reached
  }

  /**
   * @param ausgaben        Ausgaben-Array, wird nicht verändert
   * @param outputSchulden  die positiven Boni werden hier rein geschrieben, wobei der Key die
   *                        PersonenId ist
   * @param outputAusleihen die negativen Boni werden hier rein geschrieben, wobei der Key die
   *                        PersonenId ist
   */
  private static void caculateBoni(Set<Ausgabe> ausgaben, HashMap<String, Money> outputSchulden,
      HashMap<String, Money> outputAusleihen) {
    HashMap<String, Money> sums = new HashMap<>();
    //split into bills from person to person
    for (Ausgabe ausgabe : ausgaben) {
      Money value = ausgabe.getValue()
          .divide(ausgabe.getSchuldner().size()); //reduce value to what's lent to each person
      for (String empfaenger : ausgabe.getSchuldner()) {
        if (!ausgabe.getGlaeubiger().equals(empfaenger)) {
          Money zero = Money.zero(Monetary.getCurrency("EUR"));

          Money senderValue = sums.getOrDefault(ausgabe.getGlaeubiger(), zero)
              .subtract(value);
          sums.put(ausgabe.getGlaeubiger(), senderValue);
          Money empfaengerValue = sums.getOrDefault(empfaenger, zero)
              .add(value);
          sums.put(empfaenger, empfaengerValue);
        }
      }
    }
    for (Map.Entry<String, Money> pair : sums.entrySet()) {
      if (pair.getValue().isPositive()) {
        outputSchulden.put(pair.getKey(), pair.getValue());
      } else if (pair.getValue().isNegative()) {
        outputAusleihen.put(pair.getKey(), pair.getValue());
      }
    }
  }

  /**
   * @param moneyMap        all the values in this map will be copied to the output array
   * @param outputIndexToId the mapping between indices in the array (first param) and ids
   *                        (sender/empfaenger) will be written to this map
   * @return contains all the Money values in dense order
   */
  private static Money[] mapToArray(Map<String, Money> moneyMap,
      Map<Integer, String> outputIndexToId) {
    Money[] out = new Money[moneyMap.size()];
    int i = 0;
    for (Entry<String, Money> entry : moneyMap.entrySet()) {
      out[i] = entry.getValue();
      outputIndexToId.put(i, entry.getKey());
      i++;
    }
    return out;
  }

  /**
   * @return ein Array, welcher mit [positiveIndex][negativeIndex] indiziert wird. Wenn eine
   * Überweisung von positiv nach negativ sinn macht, liegt an der Stelle im Array eine Kopie der
   * eingegebenen Node. Sonst liegt dort null.
   */
  private static Weg[][] createCopies(Weg weg, Money[] schulden, Money[] ausleihen) {
    Weg[][] copies = new Weg[schulden.length][];
    for (int i = 0; i < schulden.length; i++) {
      copies[i] = new Weg[ausleihen.length];
      for (int j = 0; j < ausleihen.length; j++) {
        if (!weg.nodeUsed(i, j)) {
          copies[i][j] = new Weg(weg);
        } else {
          copies[i][j] = null; //this transaction is useless, because one of the nodes is 0
        }
      }
    }
    return copies;
  }

  private static Money minMoney(Money a, Money b) {
    if (a.abs().isGreaterThan(b.abs())) {
      return b.abs();
    }
    return a.abs();
  }
}
