package br.com.picoledogordin.gordinapp.cadastro.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "carrinho")
public class Carrinho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusCarrinho status;

    @Column(name = "nfc_uid", unique = true, length = 32)
    private String nfcUid;

    /** Trecho da URL pública (/c/{slug}); diferente do código interno. */
    @Column(name = "slug_publico", nullable = false, unique = true, length = 40)
    private String slugPublico;

    protected Carrinho() {
    }

    public Carrinho(String codigo, String nfcUid, String slugPublico) {
        this.codigo = codigo;
        this.nfcUid = nfcUid;
        this.slugPublico = slugPublico;
        this.status = StatusCarrinho.ATIVO;
    }

    public void atualizar(String codigo, StatusCarrinho status, String nfcUid) {
        this.codigo = codigo;
        this.status = status;
        this.nfcUid = nfcUid;
    }

    /** RN07: só carrinho ativo pode sair. */
    public boolean podeSair() {
        return status == StatusCarrinho.ATIVO;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public StatusCarrinho getStatus() { return status; }
    public String getNfcUid() { return nfcUid; }
    public String getSlugPublico() { return slugPublico; }
}
