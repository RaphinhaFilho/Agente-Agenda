package br.com.desafio.unifacisa.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;

@RestControllerAdvice
public class TratamentoExcecaoGlobal {

    @ExceptionHandler(AutenticacaoException.class)
    public ResponseEntity<ErroResponse> autenticacao(AutenticacaoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.UNAUTHORIZED, "AUTH_INVALIDA", ex.getMessage(), request);
    }

    @ExceptionHandler(UsuarioInativoException.class)
    public ResponseEntity<ErroResponse> usuarioInativo(UsuarioInativoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.FORBIDDEN, "USUARIO_INATIVO", ex.getMessage(), request);
    }

    @ExceptionHandler(TokenInvalidoException.class)
    public ResponseEntity<ErroResponse> tokenInvalido(TokenInvalidoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.UNAUTHORIZED, "TOKEN_INVALIDO", ex.getMessage(), request);
    }

    @ExceptionHandler(TokenExpiradoException.class)
    public ResponseEntity<ErroResponse> tokenExpirado(TokenExpiradoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRADO", ex.getMessage(), request);
    }

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<ErroResponse> emailJaCadastrado(EmailJaCadastradoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.CONFLICT, "EMAIL_JA_CADASTRADO", ex.getMessage(), request);
    }

    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> usuarioNaoEncontrado(UsuarioNaoEncontradoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, "USUARIO_NAO_ENCONTRADO", ex.getMessage(), request);
    }

    @ExceptionHandler(ProfessorNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> professorNaoEncontrado(ProfessorNaoEncontradoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, "PROFESSOR_NAO_ENCONTRADO", ex.getMessage(), request);
    }

    @ExceptionHandler(AlunoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> alunoNaoEncontrado(AlunoNaoEncontradoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, "ALUNO_NAO_ENCONTRADO", ex.getMessage(), request);
    }

    @ExceptionHandler(TurmaNaoEncontradaException.class)
    public ResponseEntity<ErroResponse> turmaNaoEncontrada(TurmaNaoEncontradaException ex, HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, "TURMA_NAO_ENCONTRADA", ex.getMessage(), request);
    }

    @ExceptionHandler(GrupoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> grupoNaoEncontrado(GrupoNaoEncontradoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, "GRUPO_NAO_ENCONTRADO", ex.getMessage(), request);
    }

    @ExceptionHandler(ProjetoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> projetoNaoEncontrado(ProjetoNaoEncontradoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, "PROJETO_NAO_ENCONTRADO", ex.getMessage(), request);
    }

    @ExceptionHandler(AvaliacaoNaoEncontradaException.class)
    public ResponseEntity<ErroResponse> avaliacaoNaoEncontrada(AvaliacaoNaoEncontradaException ex, HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, "AVALIACAO_NAO_ENCONTRADA", ex.getMessage(), request);
    }

    @ExceptionHandler(RecursoJaCadastradoException.class)
    public ResponseEntity<ErroResponse> recursoJaCadastrado(RecursoJaCadastradoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.CONFLICT, "RECURSO_JA_CADASTRADO", ex.getMessage(), request);
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<ErroResponse> regraDeNegocio(RegraDeNegocioException ex, HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "REGRA_NEGOCIO", ex.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResponse> acessoNegado(AccessDeniedException ex, HttpServletRequest request) {
        return resposta(HttpStatus.FORBIDDEN, "ACESSO_NEGADO", "Acesso negado.", request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> parametroInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "REQUISICAO_INVALIDA", "Requisição inválida.", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> requisicaoInvalida(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Requisição inválida.");
        return resposta(HttpStatus.BAD_REQUEST, "REQUISICAO_INVALIDA", mensagem, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> corpoInvalido(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "REQUISICAO_INVALIDA", "Requisição inválida.", request);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErroResponse> arquivoGrande(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "ARQUIVO_INVALIDO", "O arquivo excede o tamanho máximo permitido.", request);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErroResponse> erroDeDados(DataAccessException ex, HttpServletRequest request) {
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "ERRO_INTERNO", "Erro interno do servidor. Tente novamente.", request);
    }

    @ExceptionHandler({AuthenticationException.class, InsufficientAuthenticationException.class})
    public ResponseEntity<ErroResponse> naoAutenticado(Exception ex, HttpServletRequest request) {
        return resposta(HttpStatus.UNAUTHORIZED, "AUTH_INVALIDA", "Usuário não autenticado.", request);
    }

    private ResponseEntity<ErroResponse> resposta(HttpStatus status, String codigo, String mensagem, HttpServletRequest request) {
        ErroResponse erro = new ErroResponse();
        erro.setStatus(status.value());
        erro.setCodigo(codigo);
        erro.setMensagem(mensagem);
        erro.setTimestamp(Instant.now());
        erro.setPath(request.getRequestURI());
        return ResponseEntity.status(status).body(erro);
    }
}
