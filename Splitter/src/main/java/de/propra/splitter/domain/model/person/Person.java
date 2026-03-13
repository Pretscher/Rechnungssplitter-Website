package de.propra.splitter.domain.model.person;

import de.propra.splitter.annotations.AggregateRoot;
import java.util.Objects;

@AggregateRoot
public record Person(String name) {


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Person person = (Person) o;
    return name == person.name;
  }

  @Override
  public int hashCode() {
    return Objects.hash(name);
  }
}
