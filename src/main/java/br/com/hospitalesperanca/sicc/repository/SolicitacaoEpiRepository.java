package br.com.hospitalesperanca.sicc.repository;

import br.com.hospitalesperanca.sicc.model.SolicitacaoEpi;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SolicitacaoEpiRepository extends JpaRepository<SolicitacaoEpi, Long> {

    List<SolicitacaoEpi> findAllByOrderByCriadaEmDescIdDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SolicitacaoEpi s where s.id = :id")
    Optional<SolicitacaoEpi> findByIdForUpdate(@Param("id") Long id);
}
