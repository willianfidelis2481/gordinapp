package br.com.picoledogordin.gordinapp.cadastro.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "vendedor")
public class Vendedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Login do vendedor, quando ele usar o sistema (pode ser nulo). */
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 20)
    private String telefone;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Vendedor() {
    }

    public Vendedor(String nome, String telefone) {
        atualizar(nome, telefone, true);
    }

    public void atualizar(String nome, String telefone, boolean ativo) {
        this.nome = nome;
        this.telefone = telefone;
        this.ativo = ativo;
    }

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public String getNome() { return nome; }
    public String getTelefone() { return telefone; }
    public boolean isAtivo() { return ativo; }
}
