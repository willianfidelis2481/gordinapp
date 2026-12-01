package br.com.picoledogordin.gordinapp.seguranca;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SegurancaConfigTest {

    private final SegurancaConfig config = new SegurancaConfig();

    @Test
    @DisplayName("CT27 – a API não inicia com JWT_SECRET curto (menos de 32 caracteres)")
    void segredoCurto() {
        assertThatThrownBy(() -> config.chaveJwt("curto-demais"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32");
        assertThat(config.chaveJwt("x".repeat(32))).isNotNull();
    }
}
