package br.com.picoledogordin.gordinapp.cadastro.service;

import br.com.picoledogordin.gordinapp.cadastro.domain.Carrinho;
import br.com.picoledogordin.gordinapp.cadastro.domain.StatusCarrinho;
import br.com.picoledogordin.gordinapp.cadastro.dto.CarrinhoDtos.CarrinhoRequest;
import br.com.picoledogordin.gordinapp.cadastro.dto.CarrinhoDtos.CarrinhoResponse;
import br.com.picoledogordin.gordinapp.cadastro.repository.CarrinhoRepository;
import br.com.picoledogordin.gordinapp.compartilhado.exception.RecursoNaoEncontradoException;
import br.com.picoledogordin.gordinapp.compartilhado.exception.RegraNegocioException;
import br.com.picoledogordin.gordinapp.operacao.domain.StatusSaida;
import br.com.picoledogordin.gordinapp.operacao.repository.SaidaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@Service
public class CarrinhoService {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final CarrinhoRepository repository;
    private final SaidaRepository saidaRepository;

    public CarrinhoService(CarrinhoRepository repository, SaidaRepository saidaRepository) {
        this.repository = repository;
        this.saidaRepository = saidaRepository;
    }

    @Transactional(readOnly = true)
    public List<CarrinhoResponse> listar() {
        return repository.findAllByOrderByCodigoAsc().stream().map(CarrinhoResponse::de).toList();
    }

    @Transactional
    public CarrinhoResponse criar(CarrinhoRequest req) {
        String codigo = req.codigo().trim().toUpperCase(Locale.ROOT);
        if (repository.existsByCodigoIgnoreCase(codigo)) {
            throw new RegraNegocioException(null, "Já existe um carrinho com o código " + codigo + ".");
        }
        var carrinho = new Carrinho(codigo, vazioParaNulo(req.nfcUid()), gerarSlug(codigo));
        if (req.status() != null && req.status() != StatusCarrinho.ATIVO) {
            carrinho.atualizar(codigo, req.status(), carrinho.getNfcUid());
        }
        return CarrinhoResponse.de(repository.save(carrinho));
    }

    @Transactional
    public CarrinhoResponse atualizar(Long id, CarrinhoRequest req) {
        var carrinho = buscar(id);
        String codigo = req.codigo().trim().toUpperCase(Locale.ROOT);
        if (repository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new RegraNegocioException(null, "Já existe um carrinho com o código " + codigo + ".");
        }
        var novoStatus = req.status() == null ? carrinho.getStatus() : req.status();
        boolean naRua = saidaRepository.existsByCarrinhoIdAndStatus(id, StatusSaida.ABERTA);
        if (naRua && novoStatus != StatusCarrinho.ATIVO) {
            throw new RegraNegocioException(null, "O carrinho está na rua; registre a devolução antes de mudar a situação.");
        }
        carrinho.atualizar(codigo, novoStatus, vazioParaNulo(req.nfcUid()));
        return CarrinhoResponse.de(carrinho);
    }

    public Carrinho buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Carrinho", id));
    }

    /** Slug público com parte aleatória, para a URL não ser adivinhada a partir do código. */
    static String gerarSlug(String codigo) {
        byte[] bytes = new byte[4];
        ALEATORIO.nextBytes(bytes);
        return codigo.toLowerCase(Locale.ROOT) + "-" + HexFormat.of().formatHex(bytes);
    }

    private static String vazioParaNulo(String s) {
        return s == null || s.isBlank() ? null : s.trim().toUpperCase(Locale.ROOT);
    }
}
