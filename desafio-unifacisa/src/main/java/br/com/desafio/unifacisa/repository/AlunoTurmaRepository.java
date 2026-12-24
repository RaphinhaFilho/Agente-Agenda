package br.com.desafio.unifacisa.repository;

import br.com.desafio.unifacisa.model.entity.AlunoTurma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AlunoTurmaRepository extends JpaRepository<AlunoTurma, Long> {

    boolean existsByAlunoIdAndTurmaId(Long alunoId, Long turmaId);

    Optional<AlunoTurma> findByAlunoIdAndTurmaId(Long alunoId, Long turmaId);

    @Query("""
            SELECT at FROM AlunoTurma at
            JOIN FETCH at.aluno a
            JOIN FETCH a.usuario
            JOIN FETCH at.turma
            WHERE at.turma.id = :turmaId
            ORDER BY a.matricula ASC
            """)
    List<AlunoTurma> findByTurmaIdComAluno(@Param("turmaId") Long turmaId);

    @Query("""
            SELECT at FROM AlunoTurma at
            JOIN FETCH at.turma t
            JOIN FETCH t.professorResponsavel p
            JOIN FETCH p.usuario
            WHERE at.aluno.id = :alunoId
            ORDER BY t.ano DESC, t.semestre DESC
            """)
    List<AlunoTurma> findByAlunoIdComTurma(@Param("alunoId") Long alunoId);
}
