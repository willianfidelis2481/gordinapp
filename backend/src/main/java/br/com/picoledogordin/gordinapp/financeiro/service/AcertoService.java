package br.com.picoledogordin.gordinapp.financeiro.service;

import br.com.picoledogordin.gordinapp.compartilhado.exception.RecursoNaoEncontradoException;
import br.com.picoledogordin.gordinapp.financeiro.domain.Acerto;
import br.com.picoledogordin.gordinapp.financeiro.domain.StatusAcerto;
import br.com.picoledogordin.gordinapp.financeiro.dto.AcertoDtos.AcertoResponse;
import br.com.picoledogordin.gordinapp.financeiro.dto.AcertoDtos.PagamentoRequest;
import br.com.picoledogordin.gordinapp.financeiro.repository.AcertoRepository;
import br.com.picoledogordin.gordinapp.operacao.domain.Saida;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

@Service
public class AcertoService {

    private final AcertoRepository repository;
    private final Clock relogio;

    public AcertoService(AcertoRepository repository, Clock relogio) {
        this.repository = repository;
        this.relogio = relogio;
    }

    /** Chamado pela operação ao fechar a saída (UC06 inclui UC07). */
    @Transactional
    public Acerto gerar(Saida saida) {
        return repository.save(Acerto.gerar(saida, LocalDateTime.now(relogio)));
    }

    @Transactional
    public AcertoResponse registrarPagamento(Long id, PagamentoRequest req) {
        var acerto = repository.buscarComTrava(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Acerto", id));
        acerto.registrarPagamento(req.valor(), req.formaPagamento(), LocalDateTime.now(relogio));
        return AcertoResponse.de(acerto);
    }

    @Transactional(readOnly = true)
    public AcertoResponse detalhar(Long id) {
        return AcertoResponse.de(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<AcertoResponse> pendentes() {
        return repository.findByStatusInOrderByAtualizadoEmAsc(EnumSet.of(StatusAcerto.PENDENTE, StatusAcerto.PARCIAL))
                .stream().map(AcertoResponse::de).toList();
    }

    private Acerto buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Acerto", id));
    }
}
