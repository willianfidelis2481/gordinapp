package br.com.picoledogordin.gordinapp.publico.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Verificação de saúde usada pelo Render para saber se a aplicação subiu. Não expõe nenhum dado. */
@RestController
public class SaudeController {

    @GetMapping("/api/public/saude")
    public Map<String, String> saude() {
        return Map.of("status", "ok");
    }
}
