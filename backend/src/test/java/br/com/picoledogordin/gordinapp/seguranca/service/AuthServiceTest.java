package br.com.picoledogordin.gordinapp.seguranca.service;

import br.com.picoledogordin.gordinapp.compartilhado.exception.CredenciaisInvalidasException;
import br.com.picoledogordin.gordinapp.seguranca.domain.Perfil;
import br.com.picoledogordin.gordinapp.seguranca.domain.Usuario;
import br.com.picoledogordin.gordinapp.seguranca.dto.AuthDtos.LoginRequest;
import br.com.picoledogordin.gordinapp.seguranca.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4); // custo baixo só no teste
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final TokenService tokens = mock(TokenService.class);
    private AuthService service;
    private Usuario admin;

    @BeforeEach
    void preparar() {
        service = new AuthService(usuarios, encoder, tokens);
        admin = new Usuario("Admin", "admin@teste.com", encoder.encode("senha-correta-123"), Perfil.ADMIN);
        when(usuarios.findByEmailIgnoreCase("admin@teste.com")).thenReturn(Optional.of(admin));
    }

    @Test
    @DisplayName("CT21 – e-mail inexistente e senha errada recebem a MESMA mensagem genérica")
    void mensagemGenerica() {
        when(usuarios.findByEmailIgnoreCase("ninguem@teste.com")).thenReturn(Optional.empty());

        var erroEmail = catchMessage(new LoginRequest("ninguem@teste.com", "qualquer"));
        var erroSenha = catchMessage(new LoginRequest("admin@teste.com", "senha-errada"));

        assertThat(erroEmail).isEqualTo(erroSenha).isEqualTo("E-mail ou senha inválidos.");
        verifyNoInteractions(tokens);
    }

    @Test
    @DisplayName("CT22 – usuário inativo não consegue entrar mesmo com a senha certa")
    void usuarioInativo() {
        ReflectionTestUtils.setField(admin, "ativo", false);

        assertThatThrownBy(() -> service.login(new LoginRequest("admin@teste.com", "senha-correta-123")))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }

    @Test
    @DisplayName("CT23 – login correto devolve token, nome e perfil")
    void loginCorreto() {
        when(tokens.gerar(admin)).thenReturn(new TokenService.Token("tok", Instant.parse("2026-12-01T00:00:00Z")));

        var resp = service.login(new LoginRequest(" admin@teste.com ", "senha-correta-123"));

        assertThat(resp.token()).isEqualTo("tok");
        assertThat(resp.perfil()).isEqualTo(Perfil.ADMIN);
    }

    private String catchMessage(LoginRequest req) {
        try {
            service.login(req);
            return null;
        } catch (CredenciaisInvalidasException e) {
            return e.getMessage();
        }
    }
}
