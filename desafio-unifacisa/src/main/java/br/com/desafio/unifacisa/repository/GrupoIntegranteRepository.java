package br.com.desafio.unifacisa.repository;

import br.com.desafio.unifacisa.model.entity.GrupoIntegrante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GrupoIntegranteRepository extends JpaRepository<GrupoIntegrante, Long> {

    boolean existsByGrupoIdAndAlunoId(Long grupoId, Long alunoId);

    Optional<GrupoIntegrante> findByGrupoIdAndAlunoId(Long grupoId, Long alunoId);

    long countByGrupoId(Long grupoId);

    @Query("""
            SELECT gi FROM GrupoIntegrante gi
            JOIN FETCH gi.aluno a
            JOIN FETCH a.usuario
            WHERE gi.grupo.id = :grupoId
            ORDER BY a.matricula ASC
            """)
    List<GrupoIntegrante> findByGrupoIdComAluno(@Param("grupoId") Long grupoId);

    @Query("""
            SELECT gi FROM GrupoIntegrante gi
            JOIN FETCH gi.grupo g
            JOIN FETCH g.turma t
            JOIN FETCH t.professorResponsavel p
            JOIN FETCH p.usuario
            JOIN FETCH g.representante r
            JOIN FETCH r.usuario
            WHERE gi.aluno.id = :alunoId AND g.ativo = TRUE
            """)
    Optional<GrupoIntegrante> findGrupoAtivoDoAluno(@Param("alunoId") Long alunoId);

    @Query("""
            SELECT CASE WHEN COUNT(gi) > 0 THEN TRUE ELSE FALSE END
            FROM GrupoIntegrante gi
            JOIN gi.grupo g
            WHERE gi.aluno.id = :alunoId
              AND g.ativo = TRUE
              AND (:grupoId IS NULL OR g.id <> :grupoId)
            """)
    boolean existsEmGrupoAtivo(@Param("alunoId") Long alunoId, @Param("grupoId") Long grupoId);
}
