package br.com.unoeste.relatorios.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * JPA mapping for the registros_auditoria table in the initial migration.
 * Os identificadores de relacionamento permanecem como UUIDs para preservar as chaves compostas do esquema.
 */
@Entity
@Table(name = "registros_auditoria")
public class RegistroAuditoria {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "organizacao_id")
    private UUID organizacaoId;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "tipo_acao", nullable = false, length = 80)
    private String tipoAcao;

    @Column(name = "entidade", nullable = false, length = 80)
    private String entidade;

    @Column(name = "entidade_id")
    private UUID entidadeId;

    @Column(name = "detalhes", columnDefinition = "text")
    private String detalhes;

    @Column(name = "registrado_em", nullable = false)
    private OffsetDateTime registradoEm;

    public RegistroAuditoria() {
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

    public String getTipoAcao() {
        return tipoAcao;
    }

    public void setTipoAcao(String tipoAcao) {
        this.tipoAcao = tipoAcao;
    }

    public String getEntidade() {
        return entidade;
    }

    public void setEntidade(String entidade) {
        this.entidade = entidade;
    }

    public UUID getEntidadeId() {
        return entidadeId;
    }

    public void setEntidadeId(UUID entidadeId) {
        this.entidadeId = entidadeId;
    }

    public String getDetalhes() {
        return detalhes;
    }

    public void setDetalhes(String detalhes) {
        this.detalhes = detalhes;
    }

    public OffsetDateTime getRegistradoEm() {
        return registradoEm;
    }

    public void setRegistradoEm(OffsetDateTime registradoEm) {
        this.registradoEm = registradoEm;
    }

}

