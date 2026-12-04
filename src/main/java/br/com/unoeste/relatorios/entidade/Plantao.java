package br.com.unoeste.relatorios.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * JPA mapping for the plantoes table in the initial migration.
 * Os identificadores de relacionamento permanecem como UUIDs para preservar as chaves compostas do esquema.
 */
@Entity
@Table(name = "plantoes")
public class Plantao {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "organizacao_id", nullable = false)
    private UUID organizacaoId;

    @Column(name = "fiscal_id", nullable = false)
    private UUID fiscalId;

    @Column(name = "unidade_id")
    private UUID unidadeId;

    @Column(name = "inicio_em", nullable = false)
    private OffsetDateTime inicioEm;

    @Column(name = "fim_em")
    private OffsetDateTime fimEm;

    @Column(name = "situacao", nullable = false, length = 20)
    private String situacao;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    public Plantao() {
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

    public UUID getFiscalId() {
        return fiscalId;
    }

    public void setFiscalId(UUID fiscalId) {
        this.fiscalId = fiscalId;
    }

    public UUID getUnidadeId() {
        return unidadeId;
    }

    public void setUnidadeId(UUID unidadeId) {
        this.unidadeId = unidadeId;
    }

    public OffsetDateTime getInicioEm() {
        return inicioEm;
    }

    public void setInicioEm(OffsetDateTime inicioEm) {
        this.inicioEm = inicioEm;
    }

    public OffsetDateTime getFimEm() {
        return fimEm;
    }

    public void setFimEm(OffsetDateTime fimEm) {
        this.fimEm = fimEm;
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

}

