package br.com.desafio.unifacisa.repository;

import br.com.desafio.unifacisa.model.entity.Professor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProfessorRepository extends JpaRepository<Professor, Long> {

    boolean existsByUsuarioId(Long usuarioId);

    boolean existsByMatricula(String matricula);

    boolean existsByMatriculaAndIdNot(String matricula, Long id);

    @Query("SELECT p FROM Professor p JOIN FETCH p.usuario WHERE p.usuario.id = :usuarioId")
    Optional<Professor> findByUsuarioId(@Param("usuarioId") Long usuarioId);

    @Query("SELECT p FROM Professor p JOIN FETCH p.usuario WHERE p.id = :id")
    Optional<Professor> findByIdComUsuario(@Param("id") Long id);

    @Query("SELECT p FROM Professor p JOIN FETCH p.usuario ORDER BY p.matricula ASC")
    List<Professor> findAllComUsuario();
}
