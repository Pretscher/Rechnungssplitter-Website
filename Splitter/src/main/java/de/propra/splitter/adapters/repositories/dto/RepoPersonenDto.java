package de.propra.splitter.adapters.repositories.dto;

import javax.persistence.Entity;

@Entity
public class RepoPersonenDto {

  @javax.persistence.Id
  private String name;

  public RepoPersonenDto(String name) {
    this.name = name;
  }

  public RepoPersonenDto() {

  }

  public String getName() {
    return this.name;
  }

  public void setName(String name) {
    this.name = name;
  }
}
