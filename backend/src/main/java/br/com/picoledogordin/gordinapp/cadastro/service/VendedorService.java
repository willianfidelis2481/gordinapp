package br.com.picoledogordin.gordinapp.cadastro.service;

import br.com.picoledogordin.gordinapp.cadastro.domain.Vendedor;
import br.com.picoledogordin.gordinapp.cadastro.dto.VendedorDtos.VendedorRequest;
import br.com.picoledogordin.gordinapp.cadastro.dto.VendedorDtos.VendedorResponse;
import br.com.picoledogordin.gordinapp.cadastro.repository.VendedorRepository;
import br.com.picoledogordin.gordinapp.compartilhado.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VendedorService {

    private final VendedorRepository repository;

    public VendedorService(VendedorRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<VendedorResponse> listar() {
        return repository.findAllByOrderByAtivoDescNomeAsc().stream().map(VendedorResponse::de).toList();
    }

    @Transactional
    public VendedorResponse criar(VendedorRequest req) {
        return VendedorResponse.de(repository.save(new Vendedor(req.nome().trim(), req.telefone())));
    }

    @Transactional
    public VendedorResponse atualizar(Long id, VendedorRequest req) {
        var vendedor = buscar(id);
        vendedor.atualizar(req.nome().trim(), req.telefone(), req.ativo() == null || req.ativo());
        return VendedorResponse.de(vendedor);
    }

    public Vendedor buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Vendedor", id));
    }
}
