package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.AtualizarUsuarioRequest;
import br.com.desafio.unifacisa.dto.request.CriarUsuarioRequest;
import br.com.desafio.unifacisa.dto.response.UsuarioResponse;
import br.com.desafio.unifacisa.exception.EmailJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.exception.UsuarioNaoEncontradoException;
import br.com.desafio.unifacisa.mapper.UsuarioMapper;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private UsuarioServiceImpl usuarioService;

    @BeforeEach
    void setUp() {
        usuarioService = new UsuarioServiceImpl(usuarioRepository, passwordEncoder, new UsuarioMapper());
    }

    @Test
    void deveCriarUsuarioComSenhaCriptografadaEEmailNormalizado() {
        when(usuarioRepository.existsByEmail("aluno@unifacisa.edu.br")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        usuarioService.criar("Aluno Representante", "  Aluno@Unifacisa.edu.br ", "senha-clara", PerfilUsuario.ALUNO);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        Usuario salvo = captor.getValue();
        assertThat(salvo.getEmail()).isEqualTo("aluno@unifacisa.edu.br");
        assertThat(salvo.getSenha()).isNotEqualTo("senha-clara");
        assertThat(salvo.getSenha()).startsWith("$2");
        assertThat(passwordEncoder.matches("senha-clara", salvo.getSenha())).isTrue();
        assertThat(salvo.getPerfil()).isEqualTo(PerfilUsuario.ALUNO);
        assertThat(salvo.getAtivo()).isTrue();
    }

    @Test
    void deveCriarUsuarioSemSenhaDeAcessoConhecida() {
        when(usuarioRepository.existsByEmail("integrante@unifacisa.edu.br")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        usuarioService.criarSemAcesso("Integrante", "integrante@unifacisa.edu.br", PerfilUsuario.ALUNO);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        Usuario salvo = captor.getValue();
        assertThat(salvo.getEmail()).isEqualTo("integrante@unifacisa.edu.br");
        assertThat(salvo.getSenha()).startsWith("$2");
        assertThat(passwordEncoder.matches("senha-aluno", salvo.getSenha())).isFalse();
        assertThat(salvo.getPerfil()).isEqualTo(PerfilUsuario.ALUNO);
        assertThat(salvo.getAtivo()).isTrue();
    }

    @Test
    void deveCadastrarUsuarioValidoSemRetornarSenha() {
        when(usuarioRepository.existsByEmail("professor@unifacisa.edu.br")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId(2L);
            return usuario;
        });

        CriarUsuarioRequest request = criarRequest("Professor", "professor@unifacisa.edu.br", "senha-prof", PerfilUsuario.PROFESSOR);
        UsuarioResponse response = usuarioService.cadastrar(request);

        assertThat(response.getId()).isEqualTo(2L);
        assertThat(response.getEmail()).isEqualTo("professor@unifacisa.edu.br");
        assertThat(response.getAtivo()).isTrue();
        assertThat(response).hasNoNullFieldsOrPropertiesExcept("dataCriacao", "dataAtualizacao");
    }

    @Test
    void deveRejeitarCadastroComEmailDuplicado() {
        when(usuarioRepository.existsByEmail("aluno@unifacisa.edu.br")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.cadastrar(
                criarRequest("Aluno", "aluno@unifacisa.edu.br", "senha-aluno", PerfilUsuario.ALUNO)
        )).isInstanceOf(EmailJaCadastradoException.class);
    }

    @Test
    void deveRejeitarSenhaJaCriptografada() {
        assertThatThrownBy(() -> usuarioService.cadastrar(
                criarRequest("Aluno", "aluno@unifacisa.edu.br", "$2a$10$hash-nao-permitido-como-entrada", PerfilUsuario.ALUNO)
        )).isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("A senha informada é inválida.");
    }

    @Test
    void deveBuscarUsuarioPorId() {
        Usuario usuario = usuarioPersistido(8L, "João", "joao@unifacisa.edu.br", "senha-joao", PerfilUsuario.ALUNO, true);
        when(usuarioRepository.findById(8L)).thenReturn(Optional.of(usuario));

        UsuarioResponse response = usuarioService.buscarPorId(8L);

        assertThat(response.getId()).isEqualTo(8L);
        assertThat(response.getNome()).isEqualTo("João");
        assertThat(response.getEmail()).isEqualTo("joao@unifacisa.edu.br");
    }

    @Test
    void deveFalharAoBuscarUsuarioInexistente() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.buscarPorId(99L))
                .isInstanceOf(UsuarioNaoEncontradoException.class);
    }

    @Test
    void deveListarUsuariosFiltrandoPorPerfilEAtivo() {
        Usuario professor = usuarioPersistido(3L, "Ana", "ana@unifacisa.edu.br", "senha-ana", PerfilUsuario.PROFESSOR, true);
        when(usuarioRepository.buscar(PerfilUsuario.PROFESSOR, true, "ana")).thenReturn(List.of(professor));

        List<UsuarioResponse> lista = usuarioService.listar(PerfilUsuario.PROFESSOR, true, "ana");

        assertThat(lista).hasSize(1);
        assertThat(lista.getFirst().getPerfil()).isEqualTo(PerfilUsuario.PROFESSOR);
        assertThat(lista.getFirst().getAtivo()).isTrue();
    }

    @Test
    void deveAtualizarSemAlterarSenhaQuandoNaoEnviada() {
        Usuario usuario = usuarioPersistido(4L, "Maria", "maria@unifacisa.edu.br", "senha-atual", PerfilUsuario.ALUNO, true);
        String hashOriginal = usuario.getSenha();
        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByEmailAndIdNot("maria.nova@unifacisa.edu.br", 4L)).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AtualizarUsuarioRequest request = atualizarRequest("Maria Silva", "maria.nova@unifacisa.edu.br", null, PerfilUsuario.ALUNO, true);
        UsuarioResponse response = usuarioService.atualizar(4L, request);

        assertThat(response.getNome()).isEqualTo("Maria Silva");
        assertThat(response.getEmail()).isEqualTo("maria.nova@unifacisa.edu.br");
        assertThat(usuario.getSenha()).isEqualTo(hashOriginal);
    }

    @Test
    void deveAtualizarCriptografandoNovaSenha() {
        Usuario usuario = usuarioPersistido(5L, "Carlos", "carlos@unifacisa.edu.br", "senha-antiga", PerfilUsuario.PROFESSOR, true);
        String hashOriginal = usuario.getSenha();
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByEmailAndIdNot("carlos@unifacisa.edu.br", 5L)).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AtualizarUsuarioRequest request = atualizarRequest("Carlos", "carlos@unifacisa.edu.br", "senha-nova", PerfilUsuario.PROFESSOR, true);
        usuarioService.atualizar(5L, request);

        assertThat(usuario.getSenha()).isNotEqualTo(hashOriginal);
        assertThat(usuario.getSenha()).startsWith("$2");
        assertThat(passwordEncoder.matches("senha-nova", usuario.getSenha())).isTrue();
    }

    @Test
    void deveRejeitarAtualizacaoComEmailDuplicado() {
        Usuario usuario = usuarioPersistido(6L, "Pedro", "pedro@unifacisa.edu.br", "senha-pedro", PerfilUsuario.ALUNO, true);
        when(usuarioRepository.findById(6L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByEmailAndIdNot("ana@unifacisa.edu.br", 6L)).thenReturn(true);

        AtualizarUsuarioRequest request = atualizarRequest("Pedro", "ana@unifacisa.edu.br", null, PerfilUsuario.ALUNO, true);

        assertThatThrownBy(() -> usuarioService.atualizar(6L, request))
                .isInstanceOf(EmailJaCadastradoException.class);
    }

    @Test
    void deveInativarUsuarioLogicamente() {
        Usuario usuario = usuarioPersistido(7L, "Lucia", "lucia@unifacisa.edu.br", "senha-lucia", PerfilUsuario.ALUNO, true);
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioResponse response = usuarioService.inativar(7L);

        assertThat(response.getAtivo()).isFalse();
        assertThat(usuario.getAtivo()).isFalse();
        verify(usuarioRepository).save(usuario);
    }

    private CriarUsuarioRequest criarRequest(String nome, String email, String senha, PerfilUsuario perfil) {
        CriarUsuarioRequest request = new CriarUsuarioRequest();
        request.setNome(nome);
        request.setEmail(email);
        request.setSenha(senha);
        request.setPerfil(perfil);
        return request;
    }

    private AtualizarUsuarioRequest atualizarRequest(
            String nome,
            String email,
            String senha,
            PerfilUsuario perfil,
            Boolean ativo
    ) {
        AtualizarUsuarioRequest request = new AtualizarUsuarioRequest();
        request.setNome(nome);
        request.setEmail(email);
        request.setSenha(senha);
        request.setPerfil(perfil);
        request.setAtivo(ativo);
        return request;
    }

    private Usuario usuarioPersistido(
            Long id,
            String nome,
            String email,
            String senha,
            PerfilUsuario perfil,
            boolean ativo
    ) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setPerfil(perfil);
        usuario.setAtivo(ativo);
        return usuario;
    }
}
