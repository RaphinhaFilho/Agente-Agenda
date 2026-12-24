package br.com.desafio.unifacisa.mapper;

import br.com.desafio.unifacisa.dto.response.UsuarioResponse;
import br.com.desafio.unifacisa.model.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioResponse paraResponse(Usuario usuario) {
        UsuarioResponse response = new UsuarioResponse();
        response.setId(usuario.getId());
        response.setNome(usuario.getNome());
        response.setEmail(usuario.getEmail());
        response.setPerfil(usuario.getPerfil());
        response.setAtivo(usuario.getAtivo());
        response.setDataCriacao(usuario.getDataCriacao());
        response.setDataAtualizacao(usuario.getDataAtualizacao());
        return response;
    }
}
