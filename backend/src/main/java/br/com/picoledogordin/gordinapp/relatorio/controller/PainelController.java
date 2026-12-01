package br.com.picoledogordin.gordinapp.relatorio.controller;

import br.com.picoledogordin.gordinapp.relatorio.dto.PainelResponse;
import br.com.picoledogordin.gordinapp.relatorio.service.PainelService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/relatorios")
public class PainelController {

    private final PainelService service;

    public PainelController(PainelService service) {
        this.service = service;
    }

    @GetMapping("/painel")
    public PainelResponse painel() {
        return service.montar();
    }
}
