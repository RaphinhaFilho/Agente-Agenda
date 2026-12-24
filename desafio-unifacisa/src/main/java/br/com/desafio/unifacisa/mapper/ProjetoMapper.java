package br.com.desafio.unifacisa.mapper;

import br.com.desafio.unifacisa.dto.response.ProjetoResponse;
import br.com.desafio.unifacisa.model.entity.Projeto;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ProjetoMapper {

    public ProjetoResponse paraResponse(Projeto projeto) {
        ProjetoResponse response = new ProjetoResponse();
        response.setId(projeto.getId());
        response.setGrupoId(projeto.getGrupo().getId());
        response.setTitulo(projeto.getTitulo());
        response.setDescricao(projeto.getDescricao());
        response.setLink(projeto.getLink());
        response.setNomeArquivo(projeto.getNomeArquivo());
        response.setTipoArquivo(projeto.getTipoArquivo());
        response.setTamanhoArquivo(projeto.getTamanhoArquivo());
        response.setPossuiArquivo(StringUtils.hasText(projeto.getCaminhoArquivo()));
        response.setDataCriacao(projeto.getDataCriacao());
        response.setDataAtualizacao(projeto.getDataAtualizacao());
        return response;
    }
}
