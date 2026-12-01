package br.com.picoledogordin.gordinapp.seguranca.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Proteção contra força bruta no login: depois de N senhas erradas seguidas para o mesmo e-mail,
 * novas tentativas ficam bloqueadas por alguns minutos (achado de segurança S1).
 * Guardado em memória: suficiente para um único servidor, como no projeto.
 */
@Component
public class LimiteTentativasLogin {

    private record Registro(int falhas, Instant bloqueadoAte) {
    }

    private final Map<String, Registro> registros = new ConcurrentHashMap<>();
    private final Clock relogio;
    private final int maximoFalhas;
    private final Duration bloqueio;

    public LimiteTentativasLogin(Clock relogio,
                                 @Value("${app.login.max-falhas:5}") int maximoFalhas,
                                 @Value("${app.login.bloqueio-minutos:15}") long minutos) {
        this.relogio = relogio;
        this.maximoFalhas = maximoFalhas;
        this.bloqueio = Duration.ofMinutes(minutos);
    }

    public boolean bloqueado(String email) {
        var r = registros.get(chave(email));
        return r != null && r.bloqueadoAte() != null && relogio.instant().isBefore(r.bloqueadoAte());
    }

    public void registrarFalha(String email) {
        registros.compute(chave(email), (k, atual) -> {
            int falhas = (atual == null || expirou(atual) ? 0 : atual.falhas()) + 1;
            Instant ate = falhas >= maximoFalhas ? relogio.instant().plus(bloqueio) : null;
            return new Registro(falhas, ate);
        });
    }

    public void registrarSucesso(String email) {
        registros.remove(chave(email));
    }

    private boolean expirou(Registro r) {
        return r.bloqueadoAte() != null && !relogio.instant().isBefore(r.bloqueadoAte());
    }

    private static String chave(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
