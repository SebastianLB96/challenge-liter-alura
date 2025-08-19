package com.example.catalogo;

import com.example.catalogo.principal.CliMenu;
import com.example.catalogo.service.CatalogoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CatalogoApp implements CommandLineRunner {
  private final CatalogoService svc;

  public CatalogoApp(CatalogoService svc){ this.svc = svc; }

  public static void main(String[] args){
    SpringApplication.run(CatalogoApp.class, args);
  }

  @Override public void run(String... args) {
    new CliMenu(svc).loop();
  }
}
