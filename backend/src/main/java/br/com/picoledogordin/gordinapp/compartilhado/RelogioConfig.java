package br.com.picoledogordin.gordinapp.compartilhado;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Relógio único da aplicação, no fuso do negócio (o servidor pode estar em UTC).
 * Injetar o Clock também permite fixar a data nos testes.
 * Precisão de segundos: o valor devolvido pela API é igual ao gravado no banco (defeito D01).
 */
@Configuration
public class RelogioConfig {

    @Bean
    public Clock relogio(@Value("${app.fuso-horario:America/Sao_Paulo}") String fuso) {
        return Clock.tickSeconds(ZoneId.of(fuso));
    }
}
