package br.com.desafio.unifacisa.security;

import br.com.desafio.unifacisa.exception.AutenticacaoException;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.Professor;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.repository.AlunoRepository;
import br.com.desafio.unifacisa.repository.ProfessorRepository;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsuarioAtual {

    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;

    public UsuarioAutenticado principal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UsuarioAutenticado usuarioAutenticado)) {
            throw new AutenticacaoException("Usuário não autenticado.");
        }
        return usuarioAutenticado;
    }

    public Usuario usuario() {
        return usuarioRepository.findById(principal().getId())
                .orElseThrow(() -> new AutenticacaoException("Usuário não autenticado."));
    }

    public Aluno aluno() {
        return alunoRepository.findByUsuarioId(principal().getId())
                .orElseThrow(br.com.desafio.unifacisa.exception.AlunoNaoEncontradoException::new);
    }

    public Professor professor() {
        return professorRepository.findByUsuarioId(principal().getId())
                .orElseThrow(br.com.desafio.unifacisa.exception.ProfessorNaoEncontradoException::new);
    }
}
