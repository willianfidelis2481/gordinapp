package br.com.picoledogordin.gordinapp.cadastro.controller;

import br.com.picoledogordin.gordinapp.cadastro.dto.CarrinhoDtos.CarrinhoRequest;
import br.com.picoledogordin.gordinapp.cadastro.dto.CarrinhoDtos.CarrinhoResponse;
import br.com.picoledogordin.gordinapp.cadastro.service.CarrinhoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/carrinhos")
public class CarrinhoController {

    private final CarrinhoService service;

    public CarrinhoController(CarrinhoService service) {
        this.service = service;
    }

    @GetMapping
    public List<CarrinhoResponse> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CarrinhoResponse criar(@Valid @RequestBody CarrinhoRequest req) {
        return service.criar(req);
    }

    @PutMapping("/{id}")
    public CarrinhoResponse atualizar(@PathVariable Long id, @Valid @RequestBody CarrinhoRequest req) {
        return service.atualizar(id, req);
    }
}
