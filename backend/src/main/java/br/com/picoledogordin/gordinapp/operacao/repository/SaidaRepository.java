package br.com.picoledogordin.gordinapp.operacao.repository;

import br.com.picoledogordin.gordinapp.operacao.domain.Saida;
import br.com.picoledogordin.gordinapp.operacao.domain.StatusSaida;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SaidaRepository extends JpaRepository<Saida, Long> {

    /** RN01: o carrinho já tem saída aberta? */
    boolean existsByCarrinhoIdAndStatus(Long carrinhoId, StatusSaida status);

    /** RN02: o vendedor já está com um carrinho? */
    boolean existsByVendedorIdAndStatus(Long vendedorId, StatusSaida status);

    List<Saida> findByStatusOrderByDataHoraSaidaAsc(StatusSaida status);

    List<Saida> findByDataHoraDevolucaoBetween(LocalDateTime inicio, LocalDateTime fim);
}
