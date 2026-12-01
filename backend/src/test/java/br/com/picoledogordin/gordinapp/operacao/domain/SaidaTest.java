package br.com.picoledogordin.gordinapp.operacao.domain;

import br.com.picoledogordin.gordinapp.cadastro.domain.Produto;
import br.com.picoledogordin.gordinapp.cadastro.domain.StatusCarrinho;
import br.com.picoledogordin.gordinapp.compartilhado.exception.RegraNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import static br.com.picoledogordin.gordinapp.Fabrica.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SaidaTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 30, 8, 0);

    private Produto coco;
    private Produto chocolate;
    private Saida saida;

    @BeforeEach
    void preparar() {
        coco = produto(1, "Coco", "2.50", "0.50");
        chocolate = produto(2, "Chocolate", "3.00", "0.50");
        saida = new Saida(carrinho(1, "C01"), vendedor(1, "João"), AGORA);
    }

    @Test
    @DisplayName("CT01 – RN06: o item guarda o preço da saída; mudar o produto depois não altera o item")
    void precoCongeladoNaSaida() {
        saida.adicionarItem(coco, 20);
        coco.atualizar("Coco", "Fruta", new BigDecimal("3.00"), new BigDecimal("0.60"), true);

        var item = saida.getItens().getFirst();
        assertThat(item.getPrecoUnitario()).isEqualByComparingTo("2.50");
        assertThat(item.getComissaoUnitaria()).isEqualByComparingTo("0.50");
    }

    @Test
    @DisplayName("CT02 – RN07: carrinho em manutenção não pode sair")
    void carrinhoEmManutencaoNaoSai() {
        var c = carrinho(2, "C02");
        c.atualizar("C02", StatusCarrinho.MANUTENCAO, null);

        assertThatThrownBy(() -> new Saida(c, vendedor(1, "João"), AGORA))
                .isInstanceOf(RegraNegocioException.class)
                .hasFieldOrPropertyWithValue("regra", "RN07");
    }

    @Test
    @DisplayName("CT03 – vendedor inativo não pode receber carrinho")
    void vendedorInativo() {
        var v = vendedor(2, "Pedro");
        v.atualizar("Pedro", null, false);

        assertThatThrownBy(() -> new Saida(carrinho(1, "C01"), v, AGORA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("inativo");
    }

    @Test
    @DisplayName("CT04 – produto inativo não entra na saída")
    void produtoInativo() {
        coco.atualizar("Coco", "Fruta", new BigDecimal("2.50"), new BigDecimal("0.50"), false);

        assertThatThrownBy(() -> saida.adicionarItem(coco, 10)).hasMessageContaining("inativo");
    }

    @Test
    @DisplayName("CT05 – o mesmo sabor não pode ser informado duas vezes")
    void saborRepetido() {
        saida.adicionarItem(coco, 10);

        assertThatThrownBy(() -> saida.adicionarItem(coco, 5)).hasMessageContaining("mais de uma vez");
    }

    @Test
    @DisplayName("CT06 – quantidade de saída deve ser maior que zero")
    void quantidadeZero() {
        assertThatThrownBy(() -> saida.adicionarItem(coco, 0)).hasMessageContaining("maior que zero");
    }

    @Test
    @DisplayName("CT07 – RN03: devolução maior que a saída é bloqueada e a saída continua aberta")
    void devolucaoMaiorQueSaida() {
        saida.adicionarItem(chocolate, 15);

        assertThatThrownBy(() -> saida.registrarDevolucao(Map.of(2L, new Saida.Retorno(17, 0)), AGORA))
                .isInstanceOf(RegraNegocioException.class)
                .hasFieldOrPropertyWithValue("regra", "RN03");
        assertThat(saida.getStatus()).isEqualTo(StatusSaida.ABERTA);
    }

    @Test
    @DisplayName("CT07b – RN03: devolvido + avaria também não pode passar da saída")
    void devolvidoMaisAvariaMaiorQueSaida() {
        saida.adicionarItem(coco, 10);

        assertThatThrownBy(() -> saida.registrarDevolucao(Map.of(1L, new Saida.Retorno(8, 3)), AGORA))
                .hasFieldOrPropertyWithValue("regra", "RN03");
    }

    @Test
    @DisplayName("CT08 – RN04: vendido = saída − devolvido − avaria")
    void calculoDoVendido() {
        saida.adicionarItem(coco, 20);
        saida.adicionarItem(chocolate, 15);

        saida.registrarDevolucao(Map.of(1L, new Saida.Retorno(2, 1), 2L, new Saida.Retorno(3, 0)), AGORA);

        assertThat(saida.getItens().get(0).qtdVendida()).isEqualTo(17);
        assertThat(saida.getItens().get(1).qtdVendida()).isEqualTo(12);
        assertThat(saida.totalVendido()).isEqualTo(29);
        assertThat(saida.getStatus()).isEqualTo(StatusSaida.FECHADA);
    }

    @Test
    @DisplayName("CT09 – todos os sabores da saída precisam ser informados na devolução")
    void devolucaoIncompleta() {
        saida.adicionarItem(coco, 20);
        saida.adicionarItem(chocolate, 15);

        assertThatThrownBy(() -> saida.registrarDevolucao(Map.of(1L, new Saida.Retorno(2, 0)), AGORA))
                .hasMessageContaining("Chocolate");
    }

    @Test
    @DisplayName("CT10 – não é possível devolver uma saída já fechada")
    void devolucaoDuplicada() {
        saida.adicionarItem(coco, 20);
        saida.registrarDevolucao(Map.of(1L, new Saida.Retorno(0, 0)), AGORA);

        assertThatThrownBy(() -> saida.registrarDevolucao(Map.of(1L, new Saida.Retorno(0, 0)), AGORA))
                .hasMessageContaining("já foi fechada");
    }

    @Test
    @DisplayName("CT11 – produto que não saiu no carrinho não pode ser devolvido")
    void produtoDeFora() {
        saida.adicionarItem(coco, 20);

        assertThatThrownBy(() -> saida.registrarDevolucao(
                Map.of(1L, new Saida.Retorno(0, 0), 99L, new Saida.Retorno(1, 0)), AGORA))
                .hasMessageContaining("não faz parte");
    }
}
