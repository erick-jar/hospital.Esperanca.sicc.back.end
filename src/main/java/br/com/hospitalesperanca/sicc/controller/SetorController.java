package br.com.hospitalesperanca.sicc.controller;

import br.com.hospitalesperanca.sicc.model.Setor;
import br.com.hospitalesperanca.sicc.service.SetorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** CRUD de setores: RH e Administrador gerenciam; TST pode consultar. */
@RestController
@RequestMapping("/api/setores")
public class SetorController {

    private final SetorService setorService;

    public SetorController(SetorService setorService) {
        this.setorService = setorService;
    }

    @GetMapping
    public List<Setor> listar() {
        return setorService.listar();
    }

    @GetMapping("/{id}")
    public Setor buscar(@PathVariable Long id) {
        return setorService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Setor criar(@Valid @RequestBody Setor dados) {
        return setorService.criar(dados);
    }

    @PutMapping("/{id}")
    public Setor atualizar(@PathVariable Long id, @Valid @RequestBody Setor dados) {
        return setorService.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        setorService.excluir(id);
    }
}
