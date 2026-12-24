package br.com.desafio.unifacisa.repository;

import br.com.desafio.unifacisa.model.entity.Turma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TurmaRepository extends JpaRepository<Turma, Long> {

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    @Query("""
            SELECT t FROM Turma t
            JOIN FETCH t.professorResponsavel p
            JOIN FETCH p.usuario
            WHERE t.id = :id
            """)
    Optional<Turma> findByIdComProfessor(@Param("id") Long id);

    @Query("""
            SELECT t FROM Turma t
            JOIN FETCH t.professorResponsavel p
            JOIN FETCH p.usuario
            WHERE p.id = :professorId
            ORDER BY t.ano DESC, t.semestre DESC, t.nome ASC
            """)
    List<Turma> findByProfessorResponsavelId(@Param("professorId") Long professorId);

    @Query("""
            SELECT t FROM Turma t
            JOIN FETCH t.professorResponsavel p
            JOIN FETCH p.usuario
            WHERE (:professorResponsavelId IS NULL OR p.id = :professorResponsavelId)
              AND (:ano IS NULL OR t.ano = :ano)
              AND (:semestre IS NULL OR t.semestre = :semestre)
              AND (:ativa IS NULL OR t.ativa = :ativa)
              AND (
                    :busca IS NULL
                    OR LOWER(t.nome) LIKE :busca
                    OR LOWER(t.codigo) LIKE :busca
                  )
            ORDER BY t.ano DESC, t.semestre DESC, t.nome ASC
            """)
    List<Turma> buscar(
            @Param("professorResponsavelId") Long professorResponsavelId,
            @Param("ano") Integer ano,
            @Param("semestre") Integer semestre,
            @Param("ativa") Boolean ativa,
            @Param("busca") String busca
    );
}
