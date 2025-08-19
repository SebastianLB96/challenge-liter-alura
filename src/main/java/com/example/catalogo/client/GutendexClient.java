package com.example.catalogo.client;

import com.example.catalogo.dto.GutendexPageDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class GutendexClient {
  private final WebClient web;

  public GutendexClient(){
    this.web = WebClient.builder().baseUrl("https://gutendex.com").build();
  }

  public GutendexPageDTO search(String q){
    return web.get()
      .uri(uri-> uri.path("/books").queryParam("search", q==null? "": q.trim()).build())
      .retrieve()
      .bodyToMono(GutendexPageDTO.class)
      .block();
  }

  public GutendexPageDTO fetch(String url){
    if (url==null || url.isBlank()) return null;
    return WebClient.create().get().uri(url)
      .retrieve()
      .bodyToMono(GutendexPageDTO.class)
      .block();
  }
}
