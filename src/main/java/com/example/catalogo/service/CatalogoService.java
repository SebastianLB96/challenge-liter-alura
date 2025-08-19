package com.example.catalogo.service;

import com.example.catalogo.client.GutendexClient;
import com.example.catalogo.domain.Author;
import com.example.catalogo.domain.Book;
import com.example.catalogo.dto.GutendexBookDTO;
import com.example.catalogo.dto.GutendexPageDTO;
import com.example.catalogo.dto.GutendexPersonDTO;
import com.example.catalogo.repo.AuthorRepository;
import com.example.catalogo.repo.BookRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class CatalogoService {
  private final GutendexClient api;
  private final BookRepository books;
  private final AuthorRepository authors;
  private final ObjectMapper mapper = new ObjectMapper();

  public CatalogoService(GutendexClient api, BookRepository books, AuthorRepository authors){
    this.api = api; this.books = books; this.authors = authors;
  }

  // Búsqueda en Gutendex (una página)
  public List<GutendexBookDTO> buscar(String texto){
    GutendexPageDTO page = api.search(texto);
    return page==null? List.of(): page.results();
  }

  // Importar N páginas (paginación next)
  public int importarMultiplesPaginas(String texto, int paginasMax){
    int guardados = 0;
    GutendexPageDTO page = api.search(texto);
    String next = page==null? null: page.next();
    guardados += persistir(page);

    int count = 1;
    while(next != null && count < paginasMax){
      page = api.fetch(next);
      next = page==null? null: page.next();
      guardados += persistir(page);
      count++;
    }
    return guardados;
  }

  private int persistir(GutendexPageDTO page){
    if (page==null || page.results()==null) return 0;
    int added=0;
    for (GutendexBookDTO dto: page.results()){
      if (dto == null) continue;
      if (dto.id()==null) continue;
      if (books.findByGutendexId(dto.id()).isPresent()) continue; // evitar duplicado
      Book b = mapBook(dto);
      books.save(b);
      added++;
    }
    return added;
  }

  public Book agregarPorGutendexId(int gutendexId){
    // No hay endpoint /books/{id} en Gutendex público, pero podemos buscar por id
    GutendexPageDTO page = api.search(String.valueOf(gutendexId));
    if (page==null || page.results()==null) throw new IllegalArgumentException("No se encontró el libro");
    return page.results().stream()
      .filter(b -> Objects.equals(b.id(), gutendexId))
      .findFirst()
      .map(this::mapAndSave)
      .orElseThrow(() -> new IllegalArgumentException("No se encontró el libro exacto por ID"));
  }

  private Book mapAndSave(GutendexBookDTO dto){
    Book b = mapBook(dto);
    return books.save(b);
  }

  private Book mapBook(GutendexBookDTO dto){
    Book b = new Book();
    b.setGutendexId(dto.id());
    b.setTitle(dto.title());
    b.setDownloadCount(dto.download_count());
    b.setLanguages(dto.languages());
    b.setSubjects(dto.subjects());
    try {
      b.setFormatsJson(dto.formats()==null? null: mapper.writeValueAsString(dto.formats()));
    } catch (JsonProcessingException e) {
      b.setFormatsJson(null);
    }
    Set<Author> auths = dto.authors()==null? Set.of():
      dto.authors().stream().map(this::findOrCreateAuthor).collect(Collectors.toSet());
    b.setAuthors(auths);
    return b;
  }

  private Author findOrCreateAuthor(GutendexPersonDTO p){
    return authors.findByNameIgnoreCaseAndBirthYearAndDeathYear(p.name(), p.birth_year(), p.death_year())
      .orElseGet(() -> authors.save(new Author(p.name(), p.birth_year(), p.death_year())));
  }

  // Consultas BD
  public List<Book> libros(){ return books.findAll(); }
  public List<Author> autores(){ return authors.findAll(); }
  public List<Author> autoresVivos(int year){ return authors.findAliveInYear(year); }
  public List<Book> librosPorIdioma(String lang){ return books.findByLanguage(lang); }

  public List<Book> topDescargas(int n){
    return books.findAll().stream()
      .sorted(Comparator.comparingInt(b -> ((Book)b).getDownloadCount()==null?0:((Book)b).getDownloadCount()).reversed())
      .limit(n)
      .toList();
  }

  // Exportaciones
  public File exportarLibrosJSON(List<Book> lst, String outPath) throws IOException {
    File f = new File(outPath);
    mapper.writerWithDefaultPrettyPrinter().writeValue(f, lst);
    return f;
  }

  public File exportarLibrosCSV(List<Book> lst, String outPath) throws IOException {
    File f = new File(outPath);
    try (FileWriter w = new FileWriter(f)) {
      w.write("gutendex_id,title,languages,authors,download_count\n");
      for (Book b : lst){
        String languages = String.join("|", b.getLanguages()==null? List.of(): b.getLanguages());
        String authorsS = b.getAuthors().stream().map(Author::getName).collect(Collectors.joining("|"));
        w.write(String.format("%s,"%s","%s","%s",%s\n",
          b.getGutendexId()==null? "": b.getGutendexId().toString(),
          b.getTitle().replace(""","'"),
          languages.replace(""","'"),
          authorsS.replace(""","'"),
          b.getDownloadCount()==null? "": b.getDownloadCount().toString()
        ));
      }
    }
    return f;
  }
}
