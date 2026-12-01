package br.com.picoledogordin.gordinapp.operacao.domain;

import br.com.picoledogordin.gordinapp.cadastro.domain.Produto;
import br.com.picoledogordin.gordinapp.compartilhado.exception.RegraNegocioException;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "item_saida")
public class ItemSaida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "saida_id")
    private Saida saida;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id")
    private Produto produto;

    @Column(name = "qtd_saida", nullable = false)
    private int qtdSaida;

    @Column(name = "qtd_devolvida", nullable = false)
    private int qtdDevolvida;

    @Column(name = "qtd_avaria", nullable = false)
    private int qtdAvaria;

    /** RN06: preço e comissão congelados no momento da saída. */
    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    @Column(name = "comissao_unitaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal comissaoUnitaria;

    protected ItemSaida() {
    }

    ItemSaida(Saida saida, Produto produto, int quantidade) {
        if (quantidade <= 0) {
            throw new RegraNegocioException(null, "A quantidade de " + produto.getSabor() + " deve ser maior que zero.");
        }
        this.saida = saida;
        this.produto = produto;
        this.qtdSaida = quantidade;
        this.precoUnitario = produto.getPreco();
        this.comissaoUnitaria = produto.getComissaoUnitaria();
    }

    /** RN03: o que volta (devolvido + avaria) não pode passar do que saiu. */
    void registrarRetorno(int devolvida, int avaria) {
        if (devolvida < 0 || avaria < 0) {
            throw new RegraNegocioException("RN03", "Quantidades devolvidas não podem ser negativas.");
        }
        if (devolvida + avaria > qtdSaida) {
            throw new RegraNegocioException("RN03", produto.getSabor() + ": devolução (" + (devolvida + avaria)
                    + ") maior que a saída (" + qtdSaida + ").");
        }
        this.qtdDevolvida = devolvida;
        this.qtdAvaria = avaria;
    }

    /** RN04: vendido = saída − devolvido − avaria. */
    public int qtdVendida() {
        return qtdSaida - qtdDevolvida - qtdAvaria;
    }

    public BigDecimal valorBruto() {
        return precoUnitario.multiply(BigDecimal.valueOf(qtdVendida()));
    }

    public BigDecimal valorComissao() {
        return comissaoUnitaria.multiply(BigDecimal.valueOf(qtdVendida()));
    }

    public Long getId() { return id; }
    public Produto getProduto() { return produto; }
    public int getQtdSaida() { return qtdSaida; }
    public int getQtdDevolvida() { return qtdDevolvida; }
    public int getQtdAvaria() { return qtdAvaria; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public BigDecimal getComissaoUnitaria() { return comissaoUnitaria; }
}
