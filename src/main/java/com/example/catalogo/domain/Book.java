package com.example.catalogo.domain;

import jakarta.persistence.*;
import java.util.*;
import java.util.stream.Collectors;

@Entity
@Table(name = "books",
  uniqueConstraints = @UniqueConstraint(name="uk_book_gutendex", columnNames = {"gutendexId"}),
  indexes = {@Index(name="idx_book_title", columnList = "title")}
)
public class Book {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Integer gutendexId;

  @Column(nullable=false, length=512)
  private String title;

  private Integer downloadCount;

  @ElementCollection
  @CollectionTable(name="book_languages", joinColumns=@JoinColumn(name="book_id"))
  @Column(name="language")
  private List<String> languages = new ArrayList<>();

  @ElementCollection
  @CollectionTable(name="book_subjects", joinColumns=@JoinColumn(name="book_id"))
  @Column(name="subject", length=512)
  private List<String> subjects = new ArrayList<>();

  @Lob
  private String formatsJson;

  @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
  @JoinTable(name="book_authors",
    joinColumns=@JoinColumn(name="book_id"),
    inverseJoinColumns=@JoinColumn(name="author_id"))
  private Set<Author> authors = new HashSet<>();

  public Book(){}

  public Long getId(){ return id; }
  public Integer getGutendexId(){ return gutendexId; }
  public void setGutendexId(Integer id){ this.gutendexId=id; }
  public String getTitle(){ return title; }
  public void setTitle(String t){ this.title=t; }
  public Integer getDownloadCount(){ return downloadCount; }
  public void setDownloadCount(Integer d){ this.downloadCount=d; }
  public List<String> getLanguages(){ return languages; }
  public void setLanguages(List<String> l){ this.languages = l==null? new ArrayList<>(): l; }
  public List<String> getSubjects(){ return subjects; }
  public void setSubjects(List<String> s){ this.subjects = s==null? new ArrayList<>(): s; }
  public String getFormatsJson(){ return formatsJson; }
  public void setFormatsJson(String f){ this.formatsJson=f; }
  public Set<Author> getAuthors(){ return authors; }
  public void setAuthors(Set<Author> a){ this.authors=a; }

  public String authorsAsString(){
    return authors.stream().map(Author::getName).collect(Collectors.joining("; "));
  }
  public String languagesAsString(){
    return String.join(",", languages==null? List.of(): languages);
  }
}
