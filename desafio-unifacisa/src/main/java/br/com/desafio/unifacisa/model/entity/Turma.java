package br.com.desafio.unifacisa.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "turmas",
        uniqueConstraints = @UniqueConstraint(name = "uk_turmas_codigo", columnNames = "codigo")
)
public class Turma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 50)
    private String codigo;

    @Column(length = 150)
    private String curso;

    private Integer periodo;

    @Column(nullable = false)
    private Integer ano;

    @Column(nullable = false)
    private Integer semestre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "professor_responsavel_id", nullable = false)
    private Professor professorResponsavel;

    @Column(nullable = false)
    private Boolean ativa;

    @Column(name = "quantidade_minima_integrantes", nullable = false)
    private Integer quantidadeMinimaIntegrantes;

    @Column(name = "quantidade_maxima_integrantes", nullable = false)
    private Integer quantidadeMaximaIntegrantes;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;

    @PrePersist
    void aoCriar() {
        LocalDateTime agora = LocalDateTime.now();
        dataCriacao = agora;
        dataAtualizacao = agora;
        if (ativa == null) {
            ativa = Boolean.TRUE;
        }
        if (quantidadeMinimaIntegrantes == null) {
            quantidadeMinimaIntegrantes = 2;
        }
        if (quantidadeMaximaIntegrantes == null) {
            quantidadeMaximaIntegrantes = 5;
        }
    }

    @PreUpdate
    void aoAtualizar() {
        dataAtualizacao = LocalDateTime.now();
    }
}
