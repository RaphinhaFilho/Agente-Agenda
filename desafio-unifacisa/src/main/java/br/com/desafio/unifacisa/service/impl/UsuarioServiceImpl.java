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
import br.com.desafio.unifacisa.service.UsuarioService;
import br.com.desafio.unifacisa.utils.EmailNormalizador;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper usuarioMapper;

    @Override
    @Transactional
    public Usuario criar(String nome, String email, String senha, PerfilUsuario perfil) {
        return persistirNovo(nome, email, senha, perfil, Boolean.TRUE);
    }

    @Override
    @Transactional
    public Usuario criarSemAcesso(String nome, String email, PerfilUsuario perfil) {
        return persistirNovo(nome, email, UUID.randomUUID().toString(), perfil, Boolean.TRUE);
    }

    @Override
    @Transactional
    public UsuarioResponse cadastrar(CriarUsuarioRequest request) {
        Boolean ativo = request.getAtivo() == null ? Boolean.TRUE : request.getAtivo();
        Usuario usuario = persistirNovo(
                request.getNome(),
                request.getEmail(),
                request.getSenha(),
                request.getPerfil(),
                ativo
        );
        return usuarioMapper.paraResponse(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return usuarioMapper.paraResponse(buscarOuFalhar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(PerfilUsuario perfil, Boolean ativo, String busca) {
        String termo = StringUtils.hasText(busca) ? "%" + busca.trim().toLowerCase(java.util.Locale.ROOT) + "%" : null;
        return usuarioRepository.buscar(perfil, ativo, termo).stream()
                .map(usuarioMapper::paraResponse)
                .toList();
    }

    @Override
    @Transactional
    public UsuarioResponse atualizar(Long id, AtualizarUsuarioRequest request) {
        Usuario usuario = buscarOuFalhar(id);
        String emailNormalizado = EmailNormalizador.normalizar(request.getEmail());

        validarNome(request.getNome());
        validarEmail(emailNormalizado);
        validarPerfil(request.getPerfil());

        if (usuarioRepository.existsByEmailAndIdNot(emailNormalizado, id)) {
            throw new EmailJaCadastradoException();
        }

        garantirAdministradorAtivo(usuario, request.getPerfil(), request.getAtivo());

        usuario.setNome(request.getNome().trim());
        usuario.setEmail(emailNormalizado);
        usuario.setPerfil(request.getPerfil());
        usuario.setAtivo(request.getAtivo());

        if (StringUtils.hasText(request.getSenha())) {
            validarSenhaEmTextoClaro(request.getSenha());
            usuario.setSenha(passwordEncoder.encode(request.getSenha()));
        }

        return usuarioMapper.paraResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse inativar(Long id) {
        Usuario usuario = buscarOuFalhar(id);
        garantirAdministradorAtivo(usuario, usuario.getPerfil(), Boolean.FALSE);
        usuario.setAtivo(Boolean.FALSE);
        return usuarioMapper.paraResponse(usuarioRepository.save(usuario));
    }

    private Usuario persistirNovo(String nome, String email, String senha, PerfilUsuario perfil, Boolean ativo) {
        validarNome(nome);
        String emailNormalizado = EmailNormalizador.normalizar(email);
        validarEmail(emailNormalizado);
        validarPerfil(perfil);
        validarSenhaEmTextoClaro(senha);

        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new EmailJaCadastradoException();
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome.trim());
        usuario.setEmail(emailNormalizado);
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setPerfil(perfil);
        usuario.setAtivo(ativo);
        return usuarioRepository.save(usuario);
    }

    private Usuario buscarOuFalhar(Long id) {
        return usuarioRepository.findById(id).orElseThrow(UsuarioNaoEncontradoException::new);
    }

    private void validarNome(String nome) {
        if (!StringUtils.hasText(nome)) {
            throw new RegraDeNegocioException("O nome é obrigatório.");
        }
    }

    private void validarEmail(String email) {
        if (!StringUtils.hasText(email) || !email.contains("@")) {
            throw new RegraDeNegocioException("Informe um e-mail válido.");
        }
    }

    private void validarPerfil(PerfilUsuario perfil) {
        if (perfil == null) {
            throw new RegraDeNegocioException("O perfil é obrigatório.");
        }
    }

    /**
     * Rejeita hashes no formato BCrypt para garantir que a API receba apenas senha em texto plano.
     */
    private void validarSenhaEmTextoClaro(String senha) {
        if (!StringUtils.hasText(senha)) {
            throw new RegraDeNegocioException("A senha é obrigatória.");
        }
        if (senha.startsWith("$2a$") || senha.startsWith("$2b$") || senha.startsWith("$2y$")) {
            throw new RegraDeNegocioException("A senha informada é inválida.");
        }
    }

    private void garantirAdministradorAtivo(Usuario usuario, PerfilUsuario novoPerfil, Boolean novoAtivo) {
        boolean eraAdminAtivo = usuario.getPerfil() == PerfilUsuario.ADMIN && Boolean.TRUE.equals(usuario.getAtivo());
        boolean continuaraAdminAtivo = novoPerfil == PerfilUsuario.ADMIN && Boolean.TRUE.equals(novoAtivo);
        if (eraAdminAtivo && !continuaraAdminAtivo
                && usuarioRepository.countByPerfilAndAtivo(PerfilUsuario.ADMIN, Boolean.TRUE) <= 1) {
            throw new RegraDeNegocioException("Não é permitido inativar ou rebaixar o último administrador ativo.");
        }
    }
}
