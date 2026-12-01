package br.com.picoledogordin.gordinapp.cadastro.service;

import br.com.picoledogordin.gordinapp.cadastro.domain.Produto;
import br.com.picoledogordin.gordinapp.cadastro.dto.ProdutoDtos.ProdutoRequest;
import br.com.picoledogordin.gordinapp.cadastro.dto.ProdutoDtos.ProdutoResponse;
import br.com.picoledogordin.gordinapp.cadastro.repository.ProdutoRepository;
import br.com.picoledogordin.gordinapp.compartilhado.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar() {
        return repository.findAllByOrderByAtivoDescSaborAsc().stream().map(ProdutoResponse::de).toList();
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest req) {
        var produto = new Produto(req.sabor().trim(), limpar(req.categoria()), req.preco(), req.comissaoUnitaria());
        return ProdutoResponse.de(repository.save(produto));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest req) {
        var produto = buscar(id);
        produto.atualizar(req.sabor().trim(), limpar(req.categoria()), req.preco(), req.comissaoUnitaria(),
                req.ativo() == null || req.ativo());
        return ProdutoResponse.de(produto);
    }

    public Produto buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }

    private static String limpar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
