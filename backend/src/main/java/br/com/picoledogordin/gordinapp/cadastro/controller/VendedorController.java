package br.com.picoledogordin.gordinapp.cadastro.controller;

import br.com.picoledogordin.gordinapp.cadastro.dto.VendedorDtos.VendedorRequest;
import br.com.picoledogordin.gordinapp.cadastro.dto.VendedorDtos.VendedorResponse;
import br.com.picoledogordin.gordinapp.cadastro.service.VendedorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendedores")
public class VendedorController {

    private final VendedorService service;

    public VendedorController(VendedorService service) {
        this.service = service;
    }

    @GetMapping
    public List<VendedorResponse> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VendedorResponse criar(@Valid @RequestBody VendedorRequest req) {
        return service.criar(req);
    }

    @PutMapping("/{id}")
    public VendedorResponse atualizar(@PathVariable Long id, @Valid @RequestBody VendedorRequest req) {
        return service.atualizar(id, req);
    }
}
