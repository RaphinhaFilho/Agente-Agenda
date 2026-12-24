package br.com.desafio.unifacisa.repository;

import br.com.desafio.unifacisa.model.entity.GrupoAvaliador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GrupoAvaliadorRepository extends JpaRepository<GrupoAvaliador, Long> {

    boolean existsByGrupoIdAndProfessorId(Long grupoId, Long professorId);

    Optional<GrupoAvaliador> findByGrupoIdAndProfessorId(Long grupoId, Long professorId);

    long countByGrupoId(Long grupoId);

    @Query("""
            SELECT ga FROM GrupoAvaliador ga
            JOIN FETCH ga.professor p
            JOIN FETCH p.usuario
            WHERE ga.grupo.id = :grupoId
            ORDER BY p.matricula ASC
            """)
    List<GrupoAvaliador> findByGrupoIdComProfessor(@Param("grupoId") Long grupoId);

    @Query("""
            SELECT ga FROM GrupoAvaliador ga
            JOIN FETCH ga.grupo g
            JOIN FETCH g.turma t
            JOIN FETCH g.representante r
            JOIN FETCH r.usuario
            WHERE ga.professor.id = :professorId
            ORDER BY g.nome ASC
            """)
    List<GrupoAvaliador> findByProfessorIdComGrupo(@Param("professorId") Long professorId);
}
