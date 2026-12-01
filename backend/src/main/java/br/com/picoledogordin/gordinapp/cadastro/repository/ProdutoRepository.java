package br.com.picoledogordin.gordinapp.cadastro.repository;

import br.com.picoledogordin.gordinapp.cadastro.domain.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findAllByOrderByAtivoDescSaborAsc();
}
