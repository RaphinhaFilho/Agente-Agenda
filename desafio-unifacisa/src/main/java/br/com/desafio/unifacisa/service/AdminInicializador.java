package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.utils.EmailNormalizador;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import br.com.desafio.unifacisa.config.AdminProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInicializador implements ApplicationRunner {

    private final AdminProperties adminProperties;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    @Override
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(adminProperties.getEmail()) || !StringUtils.hasText(adminProperties.getSenha())) {
            log.warn("Administrador inicial não criado: UNIFACISA_ADMIN_EMAIL e UNIFACISA_ADMIN_PASSWORD não foram definidos.");
            return;
        }

        String email = EmailNormalizador.normalizar(adminProperties.getEmail());
        if (usuarioRepository.existsByEmail(email)) {
            return;
        }

        String nome = StringUtils.hasText(adminProperties.getNome()) ? adminProperties.getNome() : "Administrador";
        usuarioService.criar(nome, email, adminProperties.getSenha(), PerfilUsuario.ADMIN);
        log.info("Administrador inicial criado para o e-mail {}", email);
    }
}
