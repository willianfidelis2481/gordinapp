package br.com.picoledogordin.gordinapp.operacao.domain;

import br.com.picoledogordin.gordinapp.cadastro.domain.Carrinho;
import br.com.picoledogordin.gordinapp.cadastro.domain.Produto;
import br.com.picoledogordin.gordinapp.cadastro.domain.Vendedor;
import br.com.picoledogordin.gordinapp.compartilhado.exception.RegraNegocioException;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "saida")
public class Saida {

    /** Quantidades informadas na devolução de um sabor. */
    public record Retorno(int devolvida, int avaria) {
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carrinho_id")
    private Carrinho carrinho;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendedor_id")
    private Vendedor vendedor;

    @Column(name = "data_hora_saida", nullable = false)
    private LocalDateTime dataHoraSaida;

    @Column(name = "data_hora_devolucao")
    private LocalDateTime dataHoraDevolucao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusSaida status;

    @OneToMany(mappedBy = "saida", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemSaida> itens = new ArrayList<>();

    protected Saida() {
    }

    public Saida(Carrinho carrinho, Vendedor vendedor, LocalDateTime dataHora) {
        if (!carrinho.podeSair()) {
            throw new RegraNegocioException("RN07",
                    "O carrinho " + carrinho.getCodigo() + " não está ativo (situação: " + carrinho.getStatus() + ").");
        }
        if (!vendedor.isAtivo()) {
            throw new RegraNegocioException(null, "O vendedor " + vendedor.getNome() + " está inativo.");
        }
        this.carrinho = carrinho;
        this.vendedor = vendedor;
        this.dataHoraSaida = dataHora;
        this.status = StatusSaida.ABERTA;
    }

    public void adicionarItem(Produto produto, int quantidade) {
        if (!produto.isAtivo()) {
            throw new RegraNegocioException(null, "O produto " + produto.getSabor() + " está inativo.");
        }
        boolean repetido = itens.stream().anyMatch(i -> i.getProduto().getId().equals(produto.getId()));
        if (repetido) {
            throw new RegraNegocioException(null, "O sabor " + produto.getSabor() + " foi informado mais de uma vez.");
        }
        itens.add(new ItemSaida(this, produto, quantidade));
    }

    /**
     * Fecha a saída com as quantidades que voltaram, indexadas pelo id do produto.
     * Todos os sabores da saída precisam ser informados.
     */
    public void registrarDevolucao(Map<Long, Retorno> retornos, LocalDateTime dataHora) {
        if (status != StatusSaida.ABERTA) {
            throw new RegraNegocioException(null, "Esta saída já foi fechada.");
        }
        for (Long produtoId : retornos.keySet()) {
            boolean pertence = itens.stream().anyMatch(i -> i.getProduto().getId().equals(produtoId));
            if (!pertence) {
                throw new RegraNegocioException(null, "O produto " + produtoId + " não faz parte desta saída.");
            }
        }
        for (ItemSaida item : itens) {
            Retorno r = retornos.get(item.getProduto().getId());
            if (r == null) {
                throw new RegraNegocioException(null,
                        "Informe a devolução do sabor " + item.getProduto().getSabor() + " (use 0 se nada voltou).");
            }
            item.registrarRetorno(r.devolvida(), r.avaria());
        }
        this.dataHoraDevolucao = dataHora;
        this.status = StatusSaida.FECHADA;
    }

    public int totalSaida() {
        return itens.stream().mapToInt(ItemSaida::getQtdSaida).sum();
    }

    public int totalVendido() {
        return itens.stream().mapToInt(ItemSaida::qtdVendida).sum();
    }

    public Long getId() { return id; }
    public Carrinho getCarrinho() { return carrinho; }
    public Vendedor getVendedor() { return vendedor; }
    public LocalDateTime getDataHoraSaida() { return dataHoraSaida; }
    public LocalDateTime getDataHoraDevolucao() { return dataHoraDevolucao; }
    public StatusSaida getStatus() { return status; }
    public List<ItemSaida> getItens() { return Collections.unmodifiableList(itens); }
}
