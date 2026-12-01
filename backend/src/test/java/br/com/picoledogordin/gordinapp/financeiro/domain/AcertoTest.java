package br.com.picoledogordin.gordinapp.financeiro.domain;

import br.com.picoledogordin.gordinapp.compartilhado.exception.RegraNegocioException;
import br.com.picoledogordin.gordinapp.operacao.domain.Saida;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import static br.com.picoledogordin.gordinapp.Fabrica.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AcertoTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 30, 18, 0);

    private Saida saida;

    @BeforeEach
    void preparar() {
        saida = new Saida(carrinho(1, "C01"), vendedor(1, "João"), AGORA.minusHours(10));
        saida.adicionarItem(produto(1, "Coco", "2.50", "0.50"), 20);
        saida.adicionarItem(produto(2, "Chocolate", "3.00", "0.50"), 15);
    }

    private Acerto fecharComVendas() {
        // vende 16 cocos (R$ 40,00) e 12 chocolates (R$ 36,00)
        saida.registrarDevolucao(Map.of(1L, new Saida.Retorno(4, 0), 2L, new Saida.Retorno(3, 0)), AGORA);
        return Acerto.gerar(saida, AGORA);
    }

    @Test
    @DisplayName("CT12 – RN05: líquido = bruto − comissão (76,00 − 14,00 = 62,00)")
    void calculoDoAcerto() {
        var acerto = fecharComVendas();

        assertThat(acerto.getValorBruto()).isEqualByComparingTo("76.00");
        assertThat(acerto.getValorComissao()).isEqualByComparingTo("14.00");
        assertThat(acerto.getValorLiquido()).isEqualByComparingTo("62.00");
        assertThat(acerto.getValorPago()).isEqualByComparingTo("0.00");
        assertThat(acerto.getStatus()).isEqualTo(StatusAcerto.PENDENTE);
    }

    @Test
    @DisplayName("CT13 – pagamento parcial deixa o acerto PARCIAL com saldo")
    void pagamentoParcial() {
        var acerto = fecharComVendas();

        acerto.registrarPagamento(new BigDecimal("20.00"), FormaPagamento.PIX, AGORA);

        assertThat(acerto.getStatus()).isEqualTo(StatusAcerto.PARCIAL);
        assertThat(acerto.saldo()).isEqualByComparingTo("42.00");
    }

    @Test
    @DisplayName("CT14 – pagamentos que completam o líquido quitam o acerto")
    void pagamentoTotal() {
        var acerto = fecharComVendas();

        acerto.registrarPagamento(new BigDecimal("20.00"), FormaPagamento.PIX, AGORA);
        acerto.registrarPagamento(new BigDecimal("42.00"), FormaPagamento.DINHEIRO, AGORA);

        assertThat(acerto.getStatus()).isEqualTo(StatusAcerto.PAGO);
        assertThat(acerto.saldo()).isEqualByComparingTo("0");
        assertThat(acerto.getFormaPagamento()).isEqualTo(FormaPagamento.DINHEIRO);
    }

    @Test
    @DisplayName("CT15 – pagamento maior que o saldo é recusado")
    void pagamentoMaiorQueSaldo() {
        var acerto = fecharComVendas();

        assertThatThrownBy(() -> acerto.registrarPagamento(new BigDecimal("62.01"), FormaPagamento.PIX, AGORA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("maior que o saldo");
    }

    @Test
    @DisplayName("CT16 – acerto quitado não recebe novo pagamento")
    void pagamentoEmAcertoQuitado() {
        var acerto = fecharComVendas();
        acerto.registrarPagamento(new BigDecimal("62.00"), FormaPagamento.PIX, AGORA);

        assertThatThrownBy(() -> acerto.registrarPagamento(BigDecimal.ONE, FormaPagamento.PIX, AGORA))
                .hasMessageContaining("quitado");
    }

    @Test
    @DisplayName("CT17 – se nada foi vendido, o acerto já nasce PAGO (líquido zero)")
    void nadaVendido() {
        saida.registrarDevolucao(Map.of(1L, new Saida.Retorno(20, 0), 2L, new Saida.Retorno(15, 0)), AGORA);

        var acerto = Acerto.gerar(saida, AGORA);

        assertThat(acerto.getValorLiquido()).isEqualByComparingTo("0");
        assertThat(acerto.getStatus()).isEqualTo(StatusAcerto.PAGO);
    }

    @Test
    @DisplayName("CT18 – não se gera acerto de saída ainda aberta")
    void acertoDeSaidaAberta() {
        assertThatThrownBy(() -> Acerto.gerar(saida, AGORA)).hasMessageContaining("saída fechada");
    }
}
