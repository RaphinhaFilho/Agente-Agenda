package br.com.desafio.unifacisa.service;

import br.com.desafio.unifacisa.dto.request.AtualizarUsuarioRequest;
import br.com.desafio.unifacisa.dto.request.CriarUsuarioRequest;
import br.com.desafio.unifacisa.dto.response.UsuarioResponse;
import br.com.desafio.unifacisa.model.entity.Usuario;
import br.com.desafio.unifacisa.model.enums.PerfilUsuario;

import java.util.List;

public interface UsuarioService {

    Usuario criar(String nome, String email, String senha, PerfilUsuario perfil);

    Usuario criarSemAcesso(String nome, String email, PerfilUsuario perfil);

    UsuarioResponse cadastrar(CriarUsuarioRequest request);

    UsuarioResponse buscarPorId(Long id);

    List<UsuarioResponse> listar(PerfilUsuario perfil, Boolean ativo, String busca);

    UsuarioResponse atualizar(Long id, AtualizarUsuarioRequest request);

    UsuarioResponse inativar(Long id);
}
