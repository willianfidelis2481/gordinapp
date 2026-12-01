package br.com.picoledogordin.gordinapp.financeiro.repository;

import br.com.picoledogordin.gordinapp.financeiro.domain.Acerto;
import br.com.picoledogordin.gordinapp.financeiro.domain.StatusAcerto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AcertoRepository extends JpaRepository<Acerto, Long> {

    List<Acerto> findByStatusInOrderByAtualizadoEmAsc(Collection<StatusAcerto> status);
}
