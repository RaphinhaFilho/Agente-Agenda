package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.AtualizarAlunoRequest;
import br.com.desafio.unifacisa.dto.request.CriarAlunoRequest;
import br.com.desafio.unifacisa.dto.response.AlunoResponse;
import br.com.desafio.unifacisa.exception.AlunoNaoEncontradoException;
import br.com.desafio.unifacisa.exception.AutenticacaoException;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.exception.UsuarioNaoEncontradoException;
import br.com.desafio.unifacisa.mapper.AlunoMapper;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.AlunoRepository;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import br.com.desafio.unifacisa.security.UsuarioAutenticado;
import br.com.desafio.unifacisa.service.AlunoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlunoServiceImpl implements AlunoService {

    private final AlunoRepository alunoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AlunoMapper alunoMapper;

    @Override
    @Transactional
    public AlunoResponse cadastrar(CriarAlunoRequest request) {
        garantirAdmin();
        String matricula = normalizarMatricula(request.getMatricula());
        Usuario usuario = buscarUsuarioValido(request.getUsuarioId());

        if (alunoRepository.existsByUsuarioId(usuario.getId())) {
            throw new RecursoJaCadastradoException("Este usuário já está vinculado a um aluno.");
        }
        if (alunoRepository.existsByMatricula(matricula)) {
            throw new RecursoJaCadastradoException("Matrícula já cadastrada.");
        }

        Aluno aluno = new Aluno();
        aluno.setUsuario(usuario);
        aluno.setMatricula(matricula);
        aluno.setCurso(normalizarCurso(request.getCurso()));
        aluno.setPeriodo(request.getPeriodo());
        aluno.setRepresentante(Boolean.TRUE.equals(request.getRepresentante()));
        return alunoMapper.paraResponse(alunoRepository.save(aluno));
    }

    @Override
    @Transactional(readOnly = true)
    public AlunoResponse buscarPorId(Long id) {
        Aluno aluno = buscarOuFalhar(id);
        garantirAcessoConsulta(aluno);
        return alunoMapper.paraResponse(aluno);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlunoResponse> listar() {
        garantirAdmin();
        return alunoRepository.findAllComUsuario().stream()
                .map(alunoMapper::paraResponse)
                .toList();
    }

    @Override
    @Transactional
    public AlunoResponse atualizar(Long id, AtualizarAlunoRequest request) {
        garantirAdmin();
        Aluno aluno = buscarOuFalhar(id);
        String matricula = normalizarMatricula(request.getMatricula());

        if (alunoRepository.existsByMatriculaAndIdNot(matricula, id)) {
            throw new RecursoJaCadastradoException("Matrícula já cadastrada.");
        }

        aluno.setMatricula(matricula);
        aluno.setCurso(normalizarCurso(request.getCurso()));
        aluno.setPeriodo(request.getPeriodo());
        aluno.setRepresentante(Boolean.TRUE.equals(request.getRepresentante()));
        return alunoMapper.paraResponse(alunoRepository.save(aluno));
    }

    @Override
    @Transactional
    public AlunoResponse remover(Long id) {
        garantirAdmin();
        Aluno aluno = buscarOuFalhar(id);
        AlunoResponse response = alunoMapper.paraResponse(aluno);
        alunoRepository.delete(aluno);
        return response;
    }

    private Aluno buscarOuFalhar(Long id) {
        return alunoRepository.findByIdComUsuario(id).orElseThrow(AlunoNaoEncontradoException::new);
    }

    private Usuario buscarUsuarioValido(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow(UsuarioNaoEncontradoException::new);
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new RegraDeNegocioException("Não é permitido vincular um usuário inativo.");
        }
        if (usuario.getPerfil() != PerfilUsuario.ALUNO) {
            throw new RegraDeNegocioException("O usuário informado não possui perfil ALUNO.");
        }
        return usuario;
    }

    private void garantirAdmin() {
        if (usuarioAutenticado().getPerfil() != PerfilUsuario.ADMIN) {
            throw new AccessDeniedException("Acesso negado.");
        }
    }

    private void garantirAcessoConsulta(Aluno aluno) {
        UsuarioAutenticado autenticado = usuarioAutenticado();
        if (autenticado.getPerfil() == PerfilUsuario.ADMIN) {
            return;
        }
        if (autenticado.getPerfil() != PerfilUsuario.ALUNO || !autenticado.getId().equals(aluno.getUsuario().getId())) {
            throw new AccessDeniedException("Acesso negado.");
        }
    }

    private UsuarioAutenticado usuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UsuarioAutenticado autenticado)) {
            throw new AutenticacaoException("Usuário não autenticado.");
        }
        return autenticado;
    }

    private String normalizarMatricula(String matricula) {
        if (!StringUtils.hasText(matricula)) {
            throw new RegraDeNegocioException("A matrícula é obrigatória.");
        }
        return matricula.trim();
    }

    private String normalizarCurso(String curso) {
        if (!StringUtils.hasText(curso)) {
            throw new RegraDeNegocioException("O curso é obrigatório.");
        }
        return curso.trim();
    }
}
