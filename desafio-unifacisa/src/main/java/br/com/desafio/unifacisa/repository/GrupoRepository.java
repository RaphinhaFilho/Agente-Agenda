package br.com.desafio.unifacisa.repository;

import br.com.desafio.unifacisa.model.entity.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    boolean existsByRepresentanteId(Long representanteId);

    boolean existsByRepresentanteIdAndAtivoTrue(Long representanteId);

    boolean existsByRepresentanteIdAndAtivoTrueAndIdNot(Long representanteId, Long id);

    @Query("""
            SELECT g FROM Grupo g
            JOIN FETCH g.turma t
            JOIN FETCH t.professorResponsavel pr
            JOIN FETCH pr.usuario
            JOIN FETCH g.representante r
            JOIN FETCH r.usuario
            WHERE g.id = :id
            """)
    Optional<Grupo> findByIdComRelacionamentos(@Param("id") Long id);

    @Query("""
            SELECT g FROM Grupo g
            JOIN FETCH g.turma t
            JOIN FETCH g.representante r
            JOIN FETCH r.usuario
            WHERE (:turmaId IS NULL OR t.id = :turmaId)
              AND (:representanteId IS NULL OR r.id = :representanteId)
              AND (:ativo IS NULL OR g.ativo = :ativo)
              AND (
                    :busca IS NULL
                    OR LOWER(g.nome) LIKE :busca
                    OR LOWER(g.codigo) LIKE :busca
                  )
            ORDER BY g.nome ASC, g.dataCriacao ASC
            """)
    List<Grupo> buscar(
            @Param("turmaId") Long turmaId,
            @Param("representanteId") Long representanteId,
            @Param("ativo") Boolean ativo,
            @Param("busca") String busca
    );
}
