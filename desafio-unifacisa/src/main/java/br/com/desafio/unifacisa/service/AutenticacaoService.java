package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.request.LoginRequest;
import br.com.desafio.unifacisa.dto.response.LoginResponse;
import br.com.desafio.unifacisa.dto.response.UsuarioResponse;

public interface AutenticacaoService {

    LoginResponse autenticar(LoginRequest request);

    UsuarioResponse usuarioAutenticado();
}
