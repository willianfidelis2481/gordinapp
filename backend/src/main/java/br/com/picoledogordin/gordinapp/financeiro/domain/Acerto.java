package br.com.picoledogordin.gordinapp.financeiro.domain;

import br.com.picoledogordin.gordinapp.compartilhado.exception.RegraNegocioException;
import br.com.picoledogordin.gordinapp.operacao.domain.ItemSaida;
import br.com.picoledogordin.gordinapp.operacao.domain.Saida;
import br.com.picoledogordin.gordinapp.operacao.domain.StatusSaida;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "acerto")
public class Acerto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "saida_id", unique = true)
    private Saida saida;

    @Column(name = "valor_bruto", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorBruto;

    @Column(name = "valor_comissao", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorComissao;

    @Column(name = "valor_liquido", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorLiquido;

    @Column(name = "valor_pago", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorPago = BigDecimal.ZERO.setScale(2); // escala fixa: 0.00 (defeito D02)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusAcerto status;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", length = 20)
    private FormaPagamento formaPagamento;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected Acerto() {
    }

    /**
     * Calcula o acerto de uma saída fechada.
     * RN04: vendido = saída − devolvido − avaria.
     * RN05: líquido = Σ(vendido × preço) − Σ(vendido × comissão).
     */
    public static Acerto gerar(Saida saida, LocalDateTime agora) {
        if (saida.getStatus() != StatusSaida.FECHADA) {
            throw new RegraNegocioException(null, "Só é possível gerar acerto de saída fechada.");
        }
        Acerto a = new Acerto();
        a.saida = saida;
        a.valorBruto = saida.getItens().stream().map(ItemSaida::valorBruto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        a.valorComissao = saida.getItens().stream().map(ItemSaida::valorComissao)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        a.valorLiquido = a.valorBruto.subtract(a.valorComissao);
        a.status = a.valorLiquido.signum() == 0 ? StatusAcerto.PAGO : StatusAcerto.PENDENTE;
        a.atualizadoEm = agora;
        return a;
    }

    public void registrarPagamento(BigDecimal valor, FormaPagamento forma, LocalDateTime agora) {
        if (status == StatusAcerto.PAGO) {
            throw new RegraNegocioException(null, "Este acerto já está quitado.");
        }
        if (valor == null || valor.signum() <= 0) {
            throw new RegraNegocioException(null, "O valor do pagamento deve ser maior que zero.");
        }
        if (valor.compareTo(saldo()) > 0) {
            throw new RegraNegocioException(null, "O pagamento (R$ " + valor + ") é maior que o saldo (R$ " + saldo() + ").");
        }
        this.valorPago = valorPago.add(valor);
        this.formaPagamento = forma;
        this.status = saldo().signum() == 0 ? StatusAcerto.PAGO : StatusAcerto.PARCIAL;
        this.atualizadoEm = agora;
    }

    public BigDecimal saldo() {
        return valorLiquido.subtract(valorPago);
    }

    public Long getId() { return id; }
    public Saida getSaida() { return saida; }
    public BigDecimal getValorBruto() { return valorBruto; }
    public BigDecimal getValorComissao() { return valorComissao; }
    public BigDecimal getValorLiquido() { return valorLiquido; }
    public BigDecimal getValorPago() { return valorPago; }
    public StatusAcerto getStatus() { return status; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
