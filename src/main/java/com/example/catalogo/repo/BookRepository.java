package com.example.catalogo.repo;

import com.example.catalogo.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
  Optional<Book> findByGutendexId(Integer gutendexId);
  List<Book> findByTitleContainingIgnoreCase(String title);

  @Query("SELECT b FROM Book b JOIN b.languages l WHERE l = :lang")
  List<Book> findByLanguage(@Param("lang") String lang);
}
