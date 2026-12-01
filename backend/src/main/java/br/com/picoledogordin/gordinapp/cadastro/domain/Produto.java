package br.com.picoledogordin.gordinapp.cadastro.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String sabor;

    @Column(length = 40)
    private String categoria;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(name = "comissao_unitaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal comissaoUnitaria;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Produto() {
        // exigido pelo JPA
    }

    public Produto(String sabor, String categoria, BigDecimal preco, BigDecimal comissaoUnitaria) {
        atualizar(sabor, categoria, preco, comissaoUnitaria, true);
    }

    /** Alterar o preço não afeta saídas já registradas (RN06): o preço é copiado para o item. */
    public void atualizar(String sabor, String categoria, BigDecimal preco,
                          BigDecimal comissaoUnitaria, boolean ativo) {
        this.sabor = sabor;
        this.categoria = categoria;
        this.preco = preco;
        this.comissaoUnitaria = comissaoUnitaria;
        this.ativo = ativo;
    }

    public Long getId() { return id; }
    public String getSabor() { return sabor; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPreco() { return preco; }
    public BigDecimal getComissaoUnitaria() { return comissaoUnitaria; }
    public boolean isAtivo() { return ativo; }
}
