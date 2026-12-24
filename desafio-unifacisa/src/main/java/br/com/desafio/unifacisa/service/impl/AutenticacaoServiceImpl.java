package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.utils.EmailNormalizador;
import br.com.desafio.unifacisa.dto.request.LoginRequest;
import br.com.desafio.unifacisa.dto.response.LoginResponse;
import br.com.desafio.unifacisa.dto.response.UsuarioResponse;
import br.com.desafio.unifacisa.exception.AutenticacaoException;
import br.com.desafio.unifacisa.exception.UsuarioInativoException;
import br.com.desafio.unifacisa.mapper.UsuarioMapper;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import br.com.desafio.unifacisa.service.AutenticacaoService;
import br.com.desafio.unifacisa.config.JwtProperties;
import br.com.desafio.unifacisa.security.JwtService;
import br.com.desafio.unifacisa.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AutenticacaoServiceImpl implements AutenticacaoService {

    private static final String CREDENCIAIS_INVALIDAS = "E-mail ou senha inválidos.";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final UsuarioMapper usuarioMapper;

    @Override
    @Transactional(readOnly = true)
    public LoginResponse autenticar(LoginRequest request) {
        String email = EmailNormalizador.normalizar(request.getEmail());
        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);

        // A mesma mensagem é usada para e-mail inexistente e senha inválida, evitando enumeração de contas.
        if (usuario == null || !passwordEncoder.matches(request.getSenha(), usuario.getSenha())) {
            throw new AutenticacaoException(CREDENCIAIS_INVALIDAS);
        }

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new UsuarioInativoException();
        }

        LoginResponse response = new LoginResponse();
        response.setToken(jwtService.gerarToken(usuario));
        response.setTipo("Bearer");
        response.setExpiraEm(jwtProperties.getExpirationMs() / 1000);
        response.setUsuario(usuarioMapper.paraResponse(usuario));
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse usuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UsuarioAutenticado usuarioAutenticado)) {
            throw new AutenticacaoException("Usuário não autenticado.");
        }

        Usuario usuario = usuarioRepository.findById(usuarioAutenticado.getId())
                .orElseThrow(() -> new AutenticacaoException("Usuário não autenticado."));

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new UsuarioInativoException();
        }

        return usuarioMapper.paraResponse(usuario);
    }
}
