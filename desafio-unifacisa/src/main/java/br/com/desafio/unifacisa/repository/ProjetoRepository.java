package br.com.desafio.unifacisa.repository;

import br.com.desafio.unifacisa.model.entity.Projeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProjetoRepository extends JpaRepository<Projeto, Long> {

    boolean existsByGrupoId(Long grupoId);

    Optional<Projeto> findByGrupoId(Long grupoId);

    @Query("SELECT p FROM Projeto p JOIN FETCH p.grupo g WHERE g.id = :grupoId")
    Optional<Projeto> findByGrupoIdComGrupo(@Param("grupoId") Long grupoId);
}
