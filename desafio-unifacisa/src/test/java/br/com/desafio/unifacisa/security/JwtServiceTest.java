package br.com.desafio.unifacisa.security;

import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.config.JwtProperties;
import br.com.desafio.unifacisa.exception.TokenExpiradoException;
import br.com.desafio.unifacisa.exception.TokenInvalidoException;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = criarJwtService(3_600_000);
    }

    @Test
    void deveGerarTokenComSubjectEmailPerfilEDatas() {
        Usuario usuario = usuario();

        String token = jwtService.gerarToken(usuario);
        Claims claims = jwtService.extrairClaims(token);

        assertThat(token).isNotBlank();
        assertThat(claims.getSubject()).isEqualTo("10");
        assertThat(claims.get("email", String.class)).isEqualTo("professor@unifacisa.edu.br");
        assertThat(claims.get("perfil", String.class)).isEqualTo("PROFESSOR");
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
        assertThat(jwtService.extrairIdUsuario(token)).isEqualTo(10L);
    }

    @Test
    void deveValidarTokenGeradoERejeitarTokenInvalido() {
        String token = jwtService.gerarToken(usuario());

        assertThat(jwtService.tokenValido(token)).isTrue();
        assertThat(jwtService.tokenValido("token-invalido")).isFalse();
        assertThatThrownBy(() -> jwtService.extrairClaims("token-invalido"))
                .isInstanceOf(TokenInvalidoException.class);
    }

    @Test
    void deveIdentificarTokenExpirado() throws InterruptedException {
        JwtService jwtCurto = criarJwtService(1);
        String token = jwtCurto.gerarToken(usuario());
        Thread.sleep(20);

        assertThat(jwtCurto.tokenValido(token)).isFalse();
        assertThatThrownBy(() -> jwtCurto.extrairClaims(token))
                .isInstanceOf(TokenExpiradoException.class);
    }

    private JwtService criarJwtService(long expirationMs) {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("test-only-jwt-secret-key-32chars-min");
        properties.setExpirationMs(expirationMs);
        return new JwtService(properties);
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(10L);
        usuario.setNome("Professor");
        usuario.setEmail("professor@unifacisa.edu.br");
        usuario.setPerfil(PerfilUsuario.PROFESSOR);
        usuario.setAtivo(true);
        return usuario;
    }
}
