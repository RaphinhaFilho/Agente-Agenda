package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.utils.EmailNormalizador;
import br.com.desafio.unifacisa.repository.UsuarioRepository;
import br.com.desafio.unifacisa.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        return usuarioRepository.findByEmail(EmailNormalizador.normalizar(username))
                .map(UsuarioAutenticado::from)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
    }
}
