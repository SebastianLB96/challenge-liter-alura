package com.example.catalogo.domain;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "authors",
  uniqueConstraints = @UniqueConstraint(name="uk_author", columnNames = {"name","birthYear","deathYear"}),
  indexes = {@Index(name="idx_author_name", columnList = "name")}
)
public class Author {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable=false)
  private String name;

  private Integer birthYear;
  private Integer deathYear;

  @ManyToMany(mappedBy = "authors")
  private Set<Book> books = new HashSet<>();

  public Author(){}
  public Author(String name, Integer birthYear, Integer deathYear){
    this.name = name;
    this.birthYear = birthYear;
    this.deathYear = deathYear;
  }

  public Long getId(){ return id; }
  public String getName(){ return name; }
  public void setName(String n){ this.name=n; }
  public Integer getBirthYear(){ return birthYear; }
  public void setBirthYear(Integer y){ this.birthYear=y; }
  public Integer getDeathYear(){ return deathYear; }
  public void setDeathYear(Integer y){ this.deathYear=y; }

  @Override public boolean equals(Object o){
    if(this==o) return true;
    if(!(o instanceof Author a)) return false;
    return Objects.equals(name==null?null:name.toLowerCase(), a.name==null?null:a.name.toLowerCase())
        && Objects.equals(birthYear, a.birthYear)
        && Objects.equals(deathYear, a.deathYear);
  }
  @Override public int hashCode(){
    return Objects.hash(name==null?null:name.toLowerCase(), birthYear, deathYear);
  }
}
