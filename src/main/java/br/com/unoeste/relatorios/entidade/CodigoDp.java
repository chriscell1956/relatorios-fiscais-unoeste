package br.com.unoeste.relatorios.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * JPA mapping for the codigos_dp table in the initial migration.
 * Os identificadores de relacionamento permanecem como UUIDs para preservar as chaves compostas do esquema.
 */
@Entity
@Table(name = "codigos_dp")
public class CodigoDp {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "organizacao_id", nullable = false)
    private UUID organizacaoId;

    @Column(name = "codigo", nullable = false, length = 40)
    private String codigo;

    @Column(name = "descricao", length = 180)
    private String descricao;

    @Column(name = "carga_horaria_semanal", precision = 7, scale = 2)
    private BigDecimal cargaHorariaSemanal;

    @Column(name = "carga_horaria_mensal", precision = 7, scale = 2)
    private BigDecimal cargaHorariaMensal;

    @Column(name = "observacoes", columnDefinition = "text")
    private String observacoes;

    @Column(name = "situacao", nullable = false, length = 20)
    private String situacao;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    public CodigoDp() {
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

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getCargaHorariaSemanal() {
        return cargaHorariaSemanal;
    }

    public void setCargaHorariaSemanal(BigDecimal cargaHorariaSemanal) {
        this.cargaHorariaSemanal = cargaHorariaSemanal;
    }

    public BigDecimal getCargaHorariaMensal() {
        return cargaHorariaMensal;
    }

    public void setCargaHorariaMensal(BigDecimal cargaHorariaMensal) {
        this.cargaHorariaMensal = cargaHorariaMensal;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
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

