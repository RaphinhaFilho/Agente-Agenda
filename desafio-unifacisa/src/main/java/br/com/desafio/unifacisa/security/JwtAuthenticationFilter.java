package br.com.desafio.unifacisa.security;

import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import br.com.desafio.unifacisa.exception.TokenExpiradoException;
import br.com.desafio.unifacisa.exception.TokenInvalidoException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIXO_BEARER = "Bearer ";

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final RespostaErroAutenticacao respostaErroAutenticacao;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UsuarioRepository usuarioRepository,
            RespostaErroAutenticacao respostaErroAutenticacao
    ) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.respostaErroAutenticacao = respostaErroAutenticacao;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(PREFIXO_BEARER)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(PREFIXO_BEARER.length()).trim();
        if (token.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Long usuarioId = jwtService.extrairIdUsuario(token);
            Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
            if (usuario == null || !Boolean.TRUE.equals(usuario.getAtivo())) {
                respostaErroAutenticacao.escrever(
                        request,
                        response,
                        HttpStatus.UNAUTHORIZED,
                        "TOKEN_INVALIDO",
                        "Token inválido."
                );
                return;
            }

            UsuarioAutenticado principal = UsuarioAutenticado.from(usuario);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    principal.getAuthorities()
            );
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (TokenExpiradoException ex) {
            respostaErroAutenticacao.escrever(request, response, HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRADO", ex.getMessage());
        } catch (TokenInvalidoException ex) {
            respostaErroAutenticacao.escrever(request, response, HttpStatus.UNAUTHORIZED, "TOKEN_INVALIDO", ex.getMessage());
        }
    }
}
