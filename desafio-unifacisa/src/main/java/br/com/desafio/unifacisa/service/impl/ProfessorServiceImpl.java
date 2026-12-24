package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.AtualizarProfessorRequest;
import br.com.desafio.unifacisa.dto.request.CriarProfessorRequest;
import br.com.desafio.unifacisa.dto.response.ProfessorResponse;
import br.com.desafio.unifacisa.exception.ProfessorNaoEncontradoException;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.exception.UsuarioNaoEncontradoException;
import br.com.desafio.unifacisa.mapper.ProfessorMapper;
import br.com.desafio.unifacisa.model.entity.Professor;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.ProfessorRepository;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import br.com.desafio.unifacisa.service.ProfessorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfessorServiceImpl implements ProfessorService {

    private final ProfessorRepository professorRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProfessorMapper professorMapper;

    @Override
    @Transactional
    public ProfessorResponse cadastrar(CriarProfessorRequest request) {
        String matricula = normalizarMatricula(request.getMatricula());
        Usuario usuario = buscarUsuarioValido(request.getUsuarioId());

        if (professorRepository.existsByUsuarioId(usuario.getId())) {
            throw new RecursoJaCadastradoException("Este usuário já está vinculado a um professor.");
        }
        if (professorRepository.existsByMatricula(matricula)) {
            throw new RecursoJaCadastradoException("Matrícula já cadastrada.");
        }

        Professor professor = new Professor();
        professor.setUsuario(usuario);
        professor.setMatricula(matricula);
        professor.setCurso(normalizarCurso(request.getCurso()));
        return professorMapper.paraResponse(professorRepository.save(professor));
    }

    @Override
    @Transactional(readOnly = true)
    public ProfessorResponse buscarPorId(Long id) {
        return professorMapper.paraResponse(buscarOuFalhar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfessorResponse> listar() {
        return professorRepository.findAllComUsuario().stream()
                .map(professorMapper::paraResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProfessorResponse atualizar(Long id, AtualizarProfessorRequest request) {
        Professor professor = buscarOuFalhar(id);
        String matricula = normalizarMatricula(request.getMatricula());

        if (professorRepository.existsByMatriculaAndIdNot(matricula, id)) {
            throw new RecursoJaCadastradoException("Matrícula já cadastrada.");
        }

        professor.setMatricula(matricula);
        professor.setCurso(normalizarCurso(request.getCurso()));
        return professorMapper.paraResponse(professorRepository.save(professor));
    }

    @Override
    @Transactional
    public ProfessorResponse remover(Long id) {
        Professor professor = buscarOuFalhar(id);
        ProfessorResponse response = professorMapper.paraResponse(professor);
        professorRepository.delete(professor);
        return response;
    }

    private Professor buscarOuFalhar(Long id) {
        return professorRepository.findByIdComUsuario(id).orElseThrow(ProfessorNaoEncontradoException::new);
    }

    private Usuario buscarUsuarioValido(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow(UsuarioNaoEncontradoException::new);
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new RegraDeNegocioException("Não é permitido vincular um usuário inativo.");
        }
        if (usuario.getPerfil() != PerfilUsuario.PROFESSOR) {
            throw new RegraDeNegocioException("O usuário informado não possui perfil PROFESSOR.");
        }
        return usuario;
    }

    private String normalizarMatricula(String matricula) {
        if (!StringUtils.hasText(matricula)) {
            throw new RegraDeNegocioException("A matrícula é obrigatória.");
        }
        return matricula.trim();
    }

    private String normalizarCurso(String curso) {
        return StringUtils.hasText(curso) ? curso.trim() : null;
    }
}
