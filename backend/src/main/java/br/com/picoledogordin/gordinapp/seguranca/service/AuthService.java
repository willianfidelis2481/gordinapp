package br.com.picoledogordin.gordinapp.seguranca.service;

import br.com.picoledogordin.gordinapp.compartilhado.exception.CredenciaisInvalidasException;
import br.com.picoledogordin.gordinapp.compartilhado.exception.MuitasTentativasException;
import br.com.picoledogordin.gordinapp.seguranca.dto.AuthDtos.LoginRequest;
import br.com.picoledogordin.gordinapp.seguranca.dto.AuthDtos.LoginResponse;
import br.com.picoledogordin.gordinapp.seguranca.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final TokenService tokenService;
    private final LimiteTentativasLogin limite;
    /** Hash usado quando o e-mail não existe, para o tempo de resposta não revelar isso. */
    private final String hashFalso;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, TokenService tokenService,
                       LimiteTentativasLogin limite) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.tokenService = tokenService;
        this.limite = limite;
        this.hashFalso = encoder.encode("senha-inexistente-para-comparacao");
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        if (limite.bloqueado(req.email())) {
            throw new MuitasTentativasException(); // S1: nem testa a senha enquanto estiver bloqueado
        }
        var usuario = usuarios.findByEmailIgnoreCase(req.email().trim()).orElse(null);
        String hash = usuario != null ? usuario.getSenhaHash() : hashFalso;
        boolean senhaConfere = encoder.matches(req.senha(), hash);

        if (usuario == null || !senhaConfere || !usuario.isAtivo()) {
            limite.registrarFalha(req.email());
            throw new CredenciaisInvalidasException(); // mensagem genérica: não diz qual parte errou
        }
        limite.registrarSucesso(req.email());
        var token = tokenService.gerar(usuario);
        return new LoginResponse(token.valor(), token.expiraEm(), usuario.getNome(), usuario.getPerfil());
    }
}
