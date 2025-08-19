package com.example.catalogo.repo;

import com.example.catalogo.domain.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {
  Optional<Author> findByNameIgnoreCaseAndBirthYearAndDeathYear(String name, Integer birthYear, Integer deathYear);

  @Query("""
    SELECT a FROM Author a
    WHERE (:year IS NULL OR a.birthYear IS NULL OR a.birthYear <= :year)
      AND (a.deathYear IS NULL OR a.deathYear >= :year)
  """)
  List<Author> findAliveInYear(@Param("year") Integer year);

  List<Author> findByNameContainingIgnoreCase(String name);
}
