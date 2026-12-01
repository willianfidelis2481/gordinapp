package br.com.picoledogordin.gordinapp.cadastro.repository;

import br.com.picoledogordin.gordinapp.cadastro.domain.Vendedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

    List<Vendedor> findAllByOrderByAtivoDescNomeAsc();
}
