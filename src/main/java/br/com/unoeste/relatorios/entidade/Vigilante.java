package br.com.unoeste.relatorios.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * JPA mapping for the vigilantes table in the initial migration.
 * Os identificadores de relacionamento permanecem como UUIDs para preservar as chaves compostas do esquema.
 */
@Entity
@Table(name = "vigilantes")
public class Vigilante {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "organizacao_id", nullable = false)
    private UUID organizacaoId;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "unidade_id")
    private UUID unidadeId;

    @Column(name = "equipe_id")
    private UUID equipeId;

    @Column(name = "codigo_dp_id")
    private UUID codigoDpId;

    @Column(name = "matricula", nullable = false, length = 40)
    private String matricula;

    @Column(name = "nome", nullable = false, length = 180)
    private String nome;

    @Column(name = "situacao", nullable = false, length = 20)
    private String situacao;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em")
    private OffsetDateTime atualizadoEm;

    /** Descrição exibida no painel; não é persistida na tabela vigilantes. */
    @Transient
    private String descricaoUnidade;

    public Vigilante() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getOrganizacaoId() {
        return organizacaoId;
    }

    public void setOrganizacaoId(UUID organizacaoId) {
        this.organizacaoId = organizacaoId;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(UUID usuarioId) {
        this.usuarioId = usuarioId;
    }

    public UUID getUnidadeId() {
        return unidadeId;
    }

    public void setUnidadeId(UUID unidadeId) {
        this.unidadeId = unidadeId;
    }

    public UUID getEquipeId() {
        return equipeId;
    }

    public void setEquipeId(UUID equipeId) {
        this.equipeId = equipeId;
    }

    public UUID getCodigoDpId() {
        return codigoDpId;
    }

    public void setCodigoDpId(UUID codigoDpId) {
        this.codigoDpId = codigoDpId;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(OffsetDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void setAtualizadoEm(OffsetDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }

    public String getDescricaoUnidade() {
        return descricaoUnidade;
    }

    public void setDescricaoUnidade(String descricaoUnidade) {
        this.descricaoUnidade = descricaoUnidade;
    }

}

