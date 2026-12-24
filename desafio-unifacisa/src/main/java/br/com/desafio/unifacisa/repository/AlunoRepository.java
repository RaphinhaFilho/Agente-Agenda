package br.com.desafio.unifacisa.repository;

import br.com.desafio.unifacisa.model.entity.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    boolean existsByUsuarioId(Long usuarioId);

    boolean existsByMatricula(String matricula);

    boolean existsByMatriculaAndIdNot(String matricula, Long id);

    @Query("SELECT a FROM Aluno a JOIN FETCH a.usuario WHERE a.usuario.id = :usuarioId")
    Optional<Aluno> findByUsuarioId(@Param("usuarioId") Long usuarioId);

    Optional<Aluno> findByMatricula(String matricula);

    @Query("SELECT a FROM Aluno a JOIN FETCH a.usuario WHERE a.id = :id")
    Optional<Aluno> findByIdComUsuario(@Param("id") Long id);

    @Query("SELECT a FROM Aluno a JOIN FETCH a.usuario ORDER BY a.matricula ASC")
    List<Aluno> findAllComUsuario();
}
