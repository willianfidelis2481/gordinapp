package br.com.picoledogordin.gordinapp.operacao.service;

import br.com.picoledogordin.gordinapp.cadastro.service.CarrinhoService;
import br.com.picoledogordin.gordinapp.cadastro.service.ProdutoService;
import br.com.picoledogordin.gordinapp.cadastro.service.VendedorService;
import br.com.picoledogordin.gordinapp.compartilhado.exception.RecursoNaoEncontradoException;
import br.com.picoledogordin.gordinapp.compartilhado.exception.RegraNegocioException;
import br.com.picoledogordin.gordinapp.financeiro.dto.AcertoDtos.AcertoResponse;
import br.com.picoledogordin.gordinapp.financeiro.service.AcertoService;
import br.com.picoledogordin.gordinapp.operacao.domain.Saida;
import br.com.picoledogordin.gordinapp.operacao.domain.StatusSaida;
import br.com.picoledogordin.gordinapp.operacao.dto.SaidaDtos.DevolucaoRequest;
import br.com.picoledogordin.gordinapp.operacao.dto.SaidaDtos.ItemDevolucaoRequest;
import br.com.picoledogordin.gordinapp.operacao.dto.SaidaDtos.NovaSaidaRequest;
import br.com.picoledogordin.gordinapp.operacao.dto.SaidaDtos.SaidaResponse;
import br.com.picoledogordin.gordinapp.operacao.repository.SaidaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SaidaService {

    private final SaidaRepository repository;
    private final CarrinhoService carrinhoService;
    private final VendedorService vendedorService;
    private final ProdutoService produtoService;
    private final AcertoService acertoService;
    private final Clock relogio;

    public SaidaService(SaidaRepository repository, CarrinhoService carrinhoService,
                        VendedorService vendedorService, ProdutoService produtoService,
                        AcertoService acertoService, Clock relogio) {
        this.repository = repository;
        this.carrinhoService = carrinhoService;
        this.vendedorService = vendedorService;
        this.produtoService = produtoService;
        this.acertoService = acertoService;
        this.relogio = relogio;
    }

    @Transactional
    public SaidaResponse registrar(NovaSaidaRequest req) {
        var carrinho = carrinhoService.buscar(req.carrinhoId());
        var vendedor = vendedorService.buscar(req.vendedorId());

        if (repository.existsByCarrinhoIdAndStatus(carrinho.getId(), StatusSaida.ABERTA)) {
            throw new RegraNegocioException("RN01", "O carrinho " + carrinho.getCodigo() + " já está na rua.");
        }
        if (repository.existsByVendedorIdAndStatus(vendedor.getId(), StatusSaida.ABERTA)) {
            throw new RegraNegocioException("RN02", vendedor.getNome() + " já está com outro carrinho.");
        }

        var saida = new Saida(carrinho, vendedor, LocalDateTime.now(relogio)); // RN07 validada no construtor
        for (var item : req.itens()) {
            saida.adicionarItem(produtoService.buscar(item.produtoId()), item.quantidade()); // RN06 no item
        }
        // saveAndFlush: se outra requisição abriu saída ao mesmo tempo, o índice único do banco
        // (RN01/RN02) falha aqui e vira HTTP 409, em vez de gravar duas saídas abertas.
        return SaidaResponse.de(repository.saveAndFlush(saida));
    }

    @Transactional
    public AcertoResponse registrarDevolucao(Long saidaId, DevolucaoRequest req) {
        var saida = buscar(saidaId);
        Map<Long, Saida.Retorno> retornos = new HashMap<>();
        for (ItemDevolucaoRequest i : req.itens()) {
            if (retornos.put(i.produtoId(), new Saida.Retorno(i.devolvida(), i.avaria())) != null) {
                throw new RegraNegocioException(null, "O produto " + i.produtoId() + " foi informado mais de uma vez.");
            }
        }
        saida.registrarDevolucao(retornos, LocalDateTime.now(relogio)); // RN03
        return AcertoResponse.de(acertoService.gerar(saida));           // RN04 e RN05
    }

    @Transactional(readOnly = true)
    public List<SaidaResponse> abertas() {
        return repository.findByStatusOrderByDataHoraSaidaAsc(StatusSaida.ABERTA).stream()
                .map(SaidaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public SaidaResponse detalhar(Long id) {
        return SaidaResponse.de(buscar(id));
    }

    private Saida buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Saída", id));
    }
}
