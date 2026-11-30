package br.com.hospitalesperanca.sicc.service;

import br.com.hospitalesperanca.sicc.exception.NaoEncontradoException;
import br.com.hospitalesperanca.sicc.exception.RegistroDuplicadoException;
import br.com.hospitalesperanca.sicc.exception.RegraNegocioException;
import br.com.hospitalesperanca.sicc.model.Setor;
import br.com.hospitalesperanca.sicc.repository.ColaboradorRepository;
import br.com.hospitalesperanca.sicc.repository.SetorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Consulta e manutenção dos setores usados nos cadastros de colaboradores. */
@Service
public class SetorService {

    private final SetorRepository setorRepository;
    private final ColaboradorRepository colaboradorRepository;

    public SetorService(SetorRepository setorRepository, ColaboradorRepository colaboradorRepository) {
        this.setorRepository = setorRepository;
        this.colaboradorRepository = colaboradorRepository;
    }

    @Transactional(readOnly = true)
    public List<Setor> listar() {
        return setorRepository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Setor buscar(Long id) {
        return setorRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Setor não encontrado (id " + id + ")."));
    }

    @Transactional
    public Setor criar(Setor dados) {
        String nome = normalizarNome(dados.getNome());
        if (setorRepository.existsByNomeIgnoreCase(nome)) {
            throw new RegistroDuplicadoException("Já existe um setor cadastrado com o nome " + nome + ".");
        }

        Setor novo = new Setor();
        novo.setNome(nome);
        return setorRepository.save(novo);
    }

    @Transactional
    public Setor atualizar(Long id, Setor dados) {
        Setor existente = buscar(id);
        String nome = normalizarNome(dados.getNome());
        if (setorRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new RegistroDuplicadoException("Já existe outro setor cadastrado com o nome " + nome + ".");
        }

        existente.setNome(nome);
        return setorRepository.save(existente);
    }

    @Transactional
    public void excluir(Long id) {
        Setor existente = buscar(id);
        if (colaboradorRepository.existsBySetorIgnoreCase(existente.getNome())) {
            throw new RegraNegocioException(
                    "Este setor está vinculado a colaboradores e não pode ser excluído.");
        }
        setorRepository.delete(existente);
    }

    private String normalizarNome(String nome) {
        String nomeLimpo = Textos.limpar(nome);
        if (nomeLimpo == null) {
            throw new RegraNegocioException("O nome do setor é obrigatório.");
        }
        return nomeLimpo;
    }
}
