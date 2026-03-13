package de.propra.splitter.domain.model.gruppe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.javamoney.moneta.Money;

class Weg {

  final Money[] schulden;
  final Money[] ausleihen;
  final List<Ausgabe> ausgaben;

  public Weg(Money[] schulden, Money[] ausleihen) {
    this.schulden = Arrays.copyOf(schulden, schulden.length);
    this.ausleihen = Arrays.copyOf(ausleihen, ausleihen.length);
    ausgaben = new ArrayList<>();
  }

  public Weg(Weg weg) {
    this.schulden = Arrays.copyOf(weg.schulden, weg.schulden.length);
    this.ausleihen = Arrays.copyOf(weg.ausleihen, weg.ausleihen.length);
    ausgaben = new ArrayList<>(List.copyOf(weg.ausgaben));
  }

  public boolean nodeUsed(int positiveIndex, int negativeIndex) {
    return schulden[positiveIndex].isZero()
        || ausleihen[negativeIndex].isZero(); //if zero and in set, they are used
  }

  public long getUsedPositiveNodeCount() {
    return Arrays.stream(schulden).filter(Money::isZero).count();
  }
}
