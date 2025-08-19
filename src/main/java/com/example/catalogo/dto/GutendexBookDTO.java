package com.example.catalogo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GutendexBookDTO(
  Integer id,
  String title,
  List<String> subjects,
  List<GutendexPersonDTO> authors,
  List<GutendexPersonDTO> translators,
  List<String> bookshelves,
  List<String> languages,
  Boolean copyright,
  String media_type,
  Map<String, String> formats,
  Integer download_count
) {}
