package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.LoginRequest;
import br.com.desafio.unifacisa.dto.response.LoginResponse;
import br.com.desafio.unifacisa.exception.AutenticacaoException;
import br.com.desafio.unifacisa.exception.UsuarioInativoException;
import br.com.desafio.unifacisa.mapper.UsuarioMapper;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import br.com.desafio.unifacisa.config.JwtProperties;
import br.com.desafio.unifacisa.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private AutenticacaoServiceImpl autenticacaoService;

    @BeforeEach
    void setUp() {
        JwtProperties jwtProperties = new JwtProperties();
        jwtProperties.setSecret("test-only-jwt-secret-key-32chars-min");
        jwtProperties.setExpirationMs(3_600_000);
        JwtService jwtService = new JwtService(jwtProperties);
        autenticacaoService = new AutenticacaoServiceImpl(
                usuarioRepository,
                passwordEncoder,
                jwtService,
                jwtProperties,
                new UsuarioMapper()
        );
    }

    @Test
    void deveAutenticarComCredenciaisValidas() {
        Usuario usuario = usuarioAtivo();
        when(usuarioRepository.findByEmail("admin@unifacisa.edu.br")).thenReturn(Optional.of(usuario));

        LoginResponse response = autenticacaoService.autenticar(loginRequest("Admin@Unifacisa.edu.br", "senha-admin"));

        assertThat(response.getToken()).isNotBlank();
        assertThat(response.getTipo()).isEqualTo("Bearer");
        assertThat(response.getExpiraEm()).isEqualTo(3600);
        assertThat(response.getUsuario().getEmail()).isEqualTo("admin@unifacisa.edu.br");
        assertThat(response.getUsuario().getPerfil()).isEqualTo(PerfilUsuario.ADMIN);
    }

    @Test
    void deveRejeitarSenhaInvalidaComMesmaMensagemDeUsuarioInexistente() {
        Usuario usuario = usuarioAtivo();
        when(usuarioRepository.findByEmail("admin@unifacisa.edu.br")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findByEmail("naoexiste@unifacisa.edu.br")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> autenticacaoService.autenticar(loginRequest("admin@unifacisa.edu.br", "senha-errada")))
                .isInstanceOf(AutenticacaoException.class)
                .hasMessage("E-mail ou senha inválidos.");

        assertThatThrownBy(() -> autenticacaoService.autenticar(loginRequest("naoexiste@unifacisa.edu.br", "senha-admin")))
                .isInstanceOf(AutenticacaoException.class)
                .hasMessage("E-mail ou senha inválidos.");
    }

    @Test
    void deveImpedirLoginDeUsuarioInativo() {
        Usuario usuario = usuarioAtivo();
        usuario.setAtivo(false);
        when(usuarioRepository.findByEmail("admin@unifacisa.edu.br")).thenReturn(Optional.of(usuario));

        assertThatThrownBy(() -> autenticacaoService.autenticar(loginRequest("admin@unifacisa.edu.br", "senha-admin")))
                .isInstanceOf(UsuarioInativoException.class)
                .hasMessage("Usuário inativo.");
    }

    private Usuario usuarioAtivo() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Administrador");
        usuario.setEmail("admin@unifacisa.edu.br");
        usuario.setSenha(passwordEncoder.encode("senha-admin"));
        usuario.setPerfil(PerfilUsuario.ADMIN);
        usuario.setAtivo(true);
        return usuario;
    }

    private LoginRequest loginRequest(String email, String senha) {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setSenha(senha);
        return request;
    }
}
