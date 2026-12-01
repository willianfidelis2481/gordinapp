package br.com.picoledogordin.gordinapp.seguranca.controller;

import br.com.picoledogordin.gordinapp.seguranca.dto.AuthDtos.LoginRequest;
import br.com.picoledogordin.gordinapp.seguranca.dto.AuthDtos.LoginResponse;
import br.com.picoledogordin.gordinapp.seguranca.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }
}
