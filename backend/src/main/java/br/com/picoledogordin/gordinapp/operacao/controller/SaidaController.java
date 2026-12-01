package br.com.picoledogordin.gordinapp.operacao.controller;

import br.com.picoledogordin.gordinapp.financeiro.dto.AcertoDtos.AcertoResponse;
import br.com.picoledogordin.gordinapp.operacao.dto.SaidaDtos.DevolucaoRequest;
import br.com.picoledogordin.gordinapp.operacao.dto.SaidaDtos.NovaSaidaRequest;
import br.com.picoledogordin.gordinapp.operacao.dto.SaidaDtos.SaidaResponse;
import br.com.picoledogordin.gordinapp.operacao.service.SaidaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/saidas")
public class SaidaController {

    private final SaidaService service;

    public SaidaController(SaidaService service) {
        this.service = service;
    }

    @GetMapping("/abertas")
    public List<SaidaResponse> abertas() {
        return service.abertas();
    }

    @GetMapping("/{id}")
    public SaidaResponse detalhar(@PathVariable Long id) {
        return service.detalhar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaidaResponse registrar(@Valid @RequestBody NovaSaidaRequest req) {
        return service.registrar(req);
    }

    @PostMapping("/{id}/devolucao")
    public AcertoResponse devolver(@PathVariable Long id, @Valid @RequestBody DevolucaoRequest req) {
        return service.registrarDevolucao(id, req);
    }
}
