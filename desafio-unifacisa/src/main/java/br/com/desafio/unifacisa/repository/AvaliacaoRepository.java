package br.com.desafio.unifacisa.repository;

import br.com.desafio.unifacisa.model.entity.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    boolean existsByGrupoIdAndProfessorId(Long grupoId, Long professorId);

    Optional<Avaliacao> findByGrupoIdAndProfessorId(Long grupoId, Long professorId);

    long countByGrupoId(Long grupoId);

    @Query("""
            SELECT a FROM Avaliacao a
            JOIN FETCH a.professor p
            JOIN FETCH p.usuario
            JOIN FETCH a.grupo
            WHERE a.id = :id
            """)
    Optional<Avaliacao> findByIdComRelacionamentos(@Param("id") Long id);

    @Query("""
            SELECT a FROM Avaliacao a
            JOIN FETCH a.professor p
            JOIN FETCH p.usuario
            WHERE a.grupo.id = :grupoId
            ORDER BY a.dataCriacao ASC
            """)
    List<Avaliacao> findByGrupoIdComProfessor(@Param("grupoId") Long grupoId);
}
