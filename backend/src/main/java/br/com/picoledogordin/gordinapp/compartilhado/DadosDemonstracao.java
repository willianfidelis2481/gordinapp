package br.com.picoledogordin.gordinapp.compartilhado;

import br.com.picoledogordin.gordinapp.cadastro.domain.Carrinho;
import br.com.picoledogordin.gordinapp.cadastro.domain.Produto;
import br.com.picoledogordin.gordinapp.cadastro.domain.StatusCarrinho;
import br.com.picoledogordin.gordinapp.cadastro.domain.Vendedor;
import br.com.picoledogordin.gordinapp.cadastro.repository.CarrinhoRepository;
import br.com.picoledogordin.gordinapp.cadastro.repository.ProdutoRepository;
import br.com.picoledogordin.gordinapp.cadastro.repository.VendedorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Cadastros de exemplo para o ambiente de avaliação: o professor já encontra sabores, vendedores e
 * carrinhos e pode ir direto para o fluxo saída → devolução → acerto.
 * Só roda com APP_DADOS_DEMO=true e com o banco sem nenhum produto, para nunca misturar com dados reais.
 */
@Component
public class DadosDemonstracao implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosDemonstracao.class);

    private final boolean ativo;
    private final ProdutoRepository produtos;
    private final VendedorRepository vendedores;
    private final CarrinhoRepository carrinhos;

    public DadosDemonstracao(@Value("${app.dados-demonstracao:false}") boolean ativo, ProdutoRepository produtos,
                             VendedorRepository vendedores, CarrinhoRepository carrinhos) {
        this.ativo = ativo;
        this.produtos = produtos;
        this.vendedores = vendedores;
        this.carrinhos = carrinhos;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!ativo || produtos.count() > 0) {
            return;
        }
        produtos.save(new Produto("Coco", "Fruta", new BigDecimal("2.50"), new BigDecimal("0.50")));
        produtos.save(new Produto("Morango", "Fruta", new BigDecimal("2.50"), new BigDecimal("0.50")));
        produtos.save(new Produto("Chocolate", "Cremoso", new BigDecimal("3.00"), new BigDecimal("0.50")));
        produtos.save(new Produto("Milho", "Cremoso", new BigDecimal("2.50"), new BigDecimal("0.50")));
        produtos.save(new Produto("Ninho com morango", "Especial", new BigDecimal("4.00"), new BigDecimal("0.50")));

        vendedores.save(new Vendedor("João", "83 99999-0001"));
        vendedores.save(new Vendedor("Pedro", "83 99999-0002"));
        vendedores.save(new Vendedor("Carlos", "83 99999-0003"));

        carrinhos.save(new Carrinho("C01", null, "c01-demo"));
        carrinhos.save(new Carrinho("C02", null, "c02-demo"));
        var c03 = new Carrinho("C03", null, "c03-demo");
        c03.atualizar("C03", StatusCarrinho.MANUTENCAO, null); // mostra a regra RN07 na tela de saída
        carrinhos.save(c03);

        log.info("Dados de demonstração cadastrados: 5 sabores, 3 vendedores e 3 carrinhos.");
    }
}
