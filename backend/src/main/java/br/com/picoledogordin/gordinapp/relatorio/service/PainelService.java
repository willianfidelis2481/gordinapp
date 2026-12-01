package br.com.picoledogordin.gordinapp.relatorio.service;

import br.com.picoledogordin.gordinapp.cadastro.domain.StatusCarrinho;
import br.com.picoledogordin.gordinapp.cadastro.repository.CarrinhoRepository;
import br.com.picoledogordin.gordinapp.financeiro.service.AcertoService;
import br.com.picoledogordin.gordinapp.operacao.domain.ItemSaida;
import br.com.picoledogordin.gordinapp.operacao.domain.Saida;
import br.com.picoledogordin.gordinapp.operacao.domain.StatusSaida;
import br.com.picoledogordin.gordinapp.operacao.repository.SaidaRepository;
import br.com.picoledogordin.gordinapp.relatorio.dto.PainelResponse;
import br.com.picoledogordin.gordinapp.relatorio.dto.PainelResponse.CarrinhoNoPainel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PainelService {

    private final CarrinhoRepository carrinhoRepository;
    private final SaidaRepository saidaRepository;
    private final AcertoService acertoService;
    private final Clock relogio;

    public PainelService(CarrinhoRepository carrinhoRepository, SaidaRepository saidaRepository,
                         AcertoService acertoService, Clock relogio) {
        this.carrinhoRepository = carrinhoRepository;
        this.saidaRepository = saidaRepository;
        this.acertoService = acertoService;
        this.relogio = relogio;
    }

    @Transactional(readOnly = true)
    public PainelResponse montar() {
        LocalDate hoje = LocalDate.now(relogio);

        Map<Long, Saida> abertasPorCarrinho = saidaRepository.findByStatusOrderByDataHoraSaidaAsc(StatusSaida.ABERTA)
                .stream().collect(Collectors.toMap(s -> s.getCarrinho().getId(), Function.identity()));

        var carrinhos = carrinhoRepository.findAllByOrderByCodigoAsc().stream()
                .filter(c -> c.getStatus() != StatusCarrinho.INATIVO)
                .map(c -> {
                    Saida s = abertasPorCarrinho.get(c.getId());
                    return new CarrinhoNoPainel(c.getId(), c.getCodigo(), c.getStatus(), s != null,
                            s == null ? null : s.getId(), s == null ? null : s.getVendedor().getNome());
                }).toList();

        var fechadasHoje = saidaRepository.findByDataHoraDevolucaoBetween(
                hoje.atStartOfDay(), hoje.plusDays(1).atStartOfDay());
        BigDecimal vendido = fechadasHoje.stream().flatMap(s -> s.getItens().stream())
                .map(ItemSaida::valorBruto).reduce(BigDecimal.ZERO, BigDecimal::add);
        int picoles = fechadasHoje.stream().mapToInt(Saida::totalVendido).sum();

        return new PainelResponse(hoje, abertasPorCarrinho.size(), carrinhos.size(), vendido, picoles,
                carrinhos, acertoService.pendentes());
    }
}
