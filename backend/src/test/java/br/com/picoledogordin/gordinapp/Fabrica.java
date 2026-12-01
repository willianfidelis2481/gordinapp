package br.com.picoledogordin.gordinapp;

import br.com.picoledogordin.gordinapp.cadastro.domain.Carrinho;
import br.com.picoledogordin.gordinapp.cadastro.domain.Produto;
import br.com.picoledogordin.gordinapp.cadastro.domain.Vendedor;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

/** Cria objetos de domínio para os testes unitários (sem banco). */
public final class Fabrica {

    private Fabrica() {
    }

    public static Produto produto(long id, String sabor, String preco, String comissao) {
        var p = new Produto(sabor, "Fruta", new BigDecimal(preco), new BigDecimal(comissao));
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    public static Vendedor vendedor(long id, String nome) {
        var v = new Vendedor(nome, null);
        ReflectionTestUtils.setField(v, "id", id);
        return v;
    }

    public static Carrinho carrinho(long id, String codigo) {
        var c = new Carrinho(codigo, null, codigo.toLowerCase() + "-teste");
        ReflectionTestUtils.setField(c, "id", id);
        return c;
    }
}
