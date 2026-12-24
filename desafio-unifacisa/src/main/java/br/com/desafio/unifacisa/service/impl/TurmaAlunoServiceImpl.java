package br.com.desafio.unifacisa.service.impl;

import br.com.desafio.unifacisa.dto.request.VincularAlunoTurmaRequest;
import br.com.desafio.unifacisa.dto.response.AlunoResponse;
import br.com.desafio.unifacisa.exception.AlunoNaoEncontradoException;
import br.com.desafio.unifacisa.exception.RecursoJaCadastradoException;
import br.com.desafio.unifacisa.exception.RegraDeNegocioException;
import br.com.desafio.unifacisa.exception.TurmaNaoEncontradaException;
import br.com.desafio.unifacisa.mapper.AlunoMapper;
import br.com.desafio.unifacisa.model.entity.Aluno;
import br.com.desafio.unifacisa.model.entity.AlunoTurma;
import br.com.desafio.unifacisa.model.entity.Turma;
import br.com.desafio.unifacisa.repository.AlunoRepository;
import br.com.desafio.unifacisa.repository.AlunoTurmaRepository;
import br.com.desafio.unifacisa.repository.TurmaRepository;
import br.com.desafio.unifacisa.service.TurmaAlunoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TurmaAlunoServiceImpl implements TurmaAlunoService {

    private final TurmaRepository turmaRepository;
    private final AlunoRepository alunoRepository;
    private final AlunoTurmaRepository alunoTurmaRepository;
    private final AlunoMapper alunoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AlunoResponse> listar(Long turmaId) {
        buscarTurma(turmaId);
        return alunoTurmaRepository.findByTurmaIdComAluno(turmaId).stream()
                .map(vinculo -> alunoMapper.paraResponse(vinculo.getAluno()))
                .toList();
    }

    @Override
    @Transactional
    public AlunoResponse vincular(Long turmaId, VincularAlunoTurmaRequest request) {
        Turma turma = buscarTurma(turmaId);
        if (!Boolean.TRUE.equals(turma.getAtiva())) {
            throw new RegraDeNegocioException("Não é permitido vincular alunos a uma turma inativa.");
        }
        Aluno aluno = alunoRepository.findByIdComUsuario(request.getAlunoId())
                .orElseThrow(AlunoNaoEncontradoException::new);
        if (!Boolean.TRUE.equals(aluno.getUsuario().getAtivo())) {
            throw new RegraDeNegocioException("Não é permitido vincular um aluno inativo.");
        }
        if (alunoTurmaRepository.existsByAlunoIdAndTurmaId(aluno.getId(), turma.getId())) {
            throw new RecursoJaCadastradoException("Este aluno já está vinculado à turma.");
        }
        AlunoTurma vinculo = new AlunoTurma();
        vinculo.setAluno(aluno);
        vinculo.setTurma(turma);
        alunoTurmaRepository.save(vinculo);
        return alunoMapper.paraResponse(aluno);
    }

    @Override
    @Transactional
    public void desvincular(Long turmaId, Long alunoId) {
        buscarTurma(turmaId);
        AlunoTurma vinculo = alunoTurmaRepository.findByAlunoIdAndTurmaId(alunoId, turmaId)
                .orElseThrow(() -> new RegraDeNegocioException("O aluno não está vinculado a esta turma."));
        alunoTurmaRepository.delete(vinculo);
    }

    private Turma buscarTurma(Long turmaId) {
        return turmaRepository.findByIdComProfessor(turmaId).orElseThrow(TurmaNaoEncontradaException::new);
    }
}
