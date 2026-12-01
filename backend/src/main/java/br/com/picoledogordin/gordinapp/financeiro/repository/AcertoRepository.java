package br.com.picoledogordin.gordinapp.financeiro.repository;

import br.com.picoledogordin.gordinapp.financeiro.domain.Acerto;
import br.com.picoledogordin.gordinapp.financeiro.domain.StatusAcerto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AcertoRepository extends JpaRepository<Acerto, Long> {

    /**
     * Busca o acerto travando a linha no banco (SELECT ... FOR UPDATE) até o fim da transação.
     * Pagamentos simultâneos do mesmo acerto passam a ser processados um de cada vez (defeito D04).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Acerto a where a.id = :id")
    Optional<Acerto> buscarComTrava(Long id);

    List<Acerto> findByStatusInOrderByAtualizadoEmAsc(Collection<StatusAcerto> status);
}
