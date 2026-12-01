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
    private final java.time.Clock relogio = java.time.Clock.fixed(Instant.parse("2026-11-30T12:00:00Z"), java.time.ZoneOffset.UTC);
    private final LimiteTentativasLogin limite = new LimiteTentativasLogin(relogio, 5, 15);
    private AuthService service;
    private Usuario admin;

    @BeforeEach
    void preparar() {
        service = new AuthService(usuarios, encoder, tokens, limite);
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

    @Test
    @DisplayName("CT55 – S1: após 5 senhas erradas o login fica bloqueado, mesmo com a senha certa")
    void bloqueioPorForcaBruta() {
        for (int i = 0; i < 5; i++) {
            catchMessage(new LoginRequest("admin@teste.com", "chute-" + i));
        }

        assertThatThrownBy(() -> service.login(new LoginRequest("ADMIN@teste.com", "senha-correta-123")))
                .isInstanceOf(br.com.picoledogordin.gordinapp.compartilhado.exception.MuitasTentativasException.class);
        verifyNoInteractions(tokens);
    }

    @Test
    @DisplayName("CT56 – S1: o bloqueio termina depois de 15 minutos")
    void bloqueioExpira() {
        var relogioMovel = new java.util.concurrent.atomic.AtomicReference<>(Instant.parse("2026-11-30T12:00:00Z"));
        var clock = new java.time.Clock() {
            public java.time.ZoneId getZone() { return java.time.ZoneOffset.UTC; }
            public java.time.Clock withZone(java.time.ZoneId z) { return this; }
            public Instant instant() { return relogioMovel.get(); }
        };
        var limiteMovel = new LimiteTentativasLogin(clock, 5, 15);
        for (int i = 0; i < 5; i++) limiteMovel.registrarFalha("a@b.com");
        assertThat(limiteMovel.bloqueado("a@b.com")).isTrue();

        relogioMovel.set(Instant.parse("2026-11-30T12:15:01Z"));
        assertThat(limiteMovel.bloqueado("a@b.com")).isFalse();
    }
}
