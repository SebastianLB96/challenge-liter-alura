package com.example.catalogo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GutendexPersonDTO(
  Integer birth_year,
  Integer death_year,
  String name
) {}
