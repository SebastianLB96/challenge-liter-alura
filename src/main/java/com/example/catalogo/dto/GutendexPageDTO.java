package com.example.catalogo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GutendexPageDTO(
  int count,
  String next,
  String previous,
  List<GutendexBookDTO> results
) {}
