package br.com.picoledogordin.gordinapp.financeiro.controller;

import br.com.picoledogordin.gordinapp.financeiro.dto.AcertoDtos.AcertoResponse;
import br.com.picoledogordin.gordinapp.financeiro.dto.AcertoDtos.PagamentoRequest;
import br.com.picoledogordin.gordinapp.financeiro.service.AcertoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/acertos")
public class AcertoController {

    private final AcertoService service;

    public AcertoController(AcertoService service) {
        this.service = service;
    }

    @GetMapping("/pendentes")
    public List<AcertoResponse> pendentes() {
        return service.pendentes();
    }

    @GetMapping("/{id}")
    public AcertoResponse detalhar(@PathVariable Long id) {
        return service.detalhar(id);
    }

    @PostMapping("/{id}/pagamentos")
    public AcertoResponse pagar(@PathVariable Long id, @Valid @RequestBody PagamentoRequest req) {
        return service.registrarPagamento(id, req);
    }
}
