package br.com.picoledogordin.gordinapp.seguranca.service;

import br.com.picoledogordin.gordinapp.seguranca.domain.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Emite o "crachá" (token JWT) entregue após o login. */
@Service
public class TokenService {

    public static final String EMISSOR = "gordinapp";

    private final JwtEncoder encoder;
    private final Clock relogio;
    private final Duration validade;

    public TokenService(JwtEncoder encoder, Clock relogio,
                        @Value("${app.jwt.expiracao-minutos:480}") long minutos) {
        this.encoder = encoder;
        this.relogio = relogio;
        this.validade = Duration.ofMinutes(minutos);
    }

    public record Token(String valor, Instant expiraEm) {
    }

    public Token gerar(Usuario usuario) {
        Instant agora = relogio.instant();
        Instant expira = agora.plus(validade);
        var claims = JwtClaimsSet.builder()
                .issuer(EMISSOR)
                .subject(usuario.getEmail())
                .issuedAt(agora)
                .expiresAt(expira)
                .claim("roles", List.of(usuario.getPerfil().name()))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String valor = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Token(valor, expira);
    }
}
