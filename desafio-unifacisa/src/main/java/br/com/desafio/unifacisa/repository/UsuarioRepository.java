package br.com.desafio.unifacisa.repository;

import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    long countByPerfilAndAtivo(PerfilUsuario perfil, Boolean ativo);

    @Query("""
            SELECT u FROM Usuario u
            WHERE (:perfil IS NULL OR u.perfil = :perfil)
              AND (:ativo IS NULL OR u.ativo = :ativo)
              AND (
                    :busca IS NULL
                    OR LOWER(u.nome) LIKE :busca
                    OR LOWER(u.email) LIKE :busca
                  )
            ORDER BY u.nome ASC, u.dataCriacao ASC
            """)
    List<Usuario> buscar(
            @Param("perfil") PerfilUsuario perfil,
            @Param("ativo") Boolean ativo,
            @Param("busca") String busca
    );
}
