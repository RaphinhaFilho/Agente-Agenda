package br.com.desafio.unifacisa.security;

import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.config.JwtProperties;
import br.com.desafio.unifacisa.exception.TokenExpiradoException;
import br.com.desafio.unifacisa.exception.TokenInvalidoException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private static final int TAMANHO_MINIMO_SEGREDO = 32;

    private final JwtProperties jwtProperties;
    private final SecretKey chave;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.chave = criarChave(jwtProperties.getSecret());
    }

    private SecretKey criarChave(String secret) {
        if (!StringUtils.hasText(secret) || secret.length() < TAMANHO_MINIMO_SEGREDO) {
            throw new IllegalStateException(
                    "A chave JWT deve ser definida em JWT_SECRET e ter pelo menos " + TAMANHO_MINIMO_SEGREDO + " caracteres."
            );
        }
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        Instant expiracao = agora.plusMillis(jwtProperties.getExpirationMs());

        return Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .claim("email", usuario.getEmail())
                .claim("perfil", usuario.getPerfil().name())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(expiracao))
                .signWith(chave, Jwts.SIG.HS256)
                .compact();
    }

    public Claims extrairClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(chave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ex) {
            throw new TokenExpiradoException();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new TokenInvalidoException();
        }
    }

    public Long extrairIdUsuario(String token) {
        String subject = extrairClaims(token).getSubject();
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException ex) {
            throw new TokenInvalidoException();
        }
    }

    public boolean tokenValido(String token) {
        try {
            extrairClaims(token);
            return true;
        } catch (TokenExpiradoException | TokenInvalidoException ex) {
            return false;
        }
    }
}
