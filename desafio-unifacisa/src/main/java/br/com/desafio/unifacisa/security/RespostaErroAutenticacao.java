package br.com.desafio.unifacisa.security;

import br.com.desafio.unifacisa.exception.ErroResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Component
public class RespostaErroAutenticacao {

    private final ObjectMapper objectMapper;

    public RespostaErroAutenticacao(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void escrever(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String codigo,
            String mensagem
    ) throws IOException {
        ErroResponse erro = new ErroResponse();
        erro.setStatus(status.value());
        erro.setCodigo(codigo);
        erro.setMensagem(mensagem);
        erro.setTimestamp(Instant.now());
        erro.setPath(request.getRequestURI());

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(erro));
    }
}
