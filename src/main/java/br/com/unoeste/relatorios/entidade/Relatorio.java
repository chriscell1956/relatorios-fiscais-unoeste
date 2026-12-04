package br.com.unoeste.relatorios.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * JPA mapping for the relatorios table in the initial migration.
 * Os identificadores de relacionamento permanecem como UUIDs para preservar as chaves compostas do esquema.
 */
@Entity
@Table(name = "relatorios")
public class Relatorio {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "organizacao_id", nullable = false)
    private UUID organizacaoId;

    @Column(name = "plantao_id", nullable = false)
    private UUID plantaoId;

    @Column(name = "fiscal_id", nullable = false)
    private UUID fiscalId;

    @Column(name = "data_relatorio", nullable = false)
    private LocalDate dataRelatorio;

    @Column(name = "data_ocorrencia")
    private OffsetDateTime dataOcorrencia;

    @Column(name = "texto_relatorio", columnDefinition = "text")
    private String textoRelatorio;

    @Column(name = "importancia", nullable = false, length = 20)
    private String importancia;

    @Column(name = "situacao", nullable = false, length = 25)
    private String situacao;

    @Column(name = "entregue_em")
    private OffsetDateTime entregueEm;

    @Column(name = "lido_em")
    private OffsetDateTime lidoEm;

    @Column(name = "lido_por_usuario_id")
    private UUID lidoPorUsuarioId;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em")
    private OffsetDateTime atualizadoEm;

    public Relatorio() {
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

    public UUID getPlantaoId() {
        return plantaoId;
    }

    public void setPlantaoId(UUID plantaoId) {
        this.plantaoId = plantaoId;
    }

    public UUID getFiscalId() {
        return fiscalId;
    }

    public void setFiscalId(UUID fiscalId) {
        this.fiscalId = fiscalId;
    }

    public LocalDate getDataRelatorio() {
        return dataRelatorio;
    }

    public void setDataRelatorio(LocalDate dataRelatorio) {
        this.dataRelatorio = dataRelatorio;
    }

    public OffsetDateTime getDataOcorrencia() {
        return dataOcorrencia;
    }

    public void setDataOcorrencia(OffsetDateTime dataOcorrencia) {
        this.dataOcorrencia = dataOcorrencia;
    }

    public String getTextoRelatorio() {
        return textoRelatorio;
    }

    public void setTextoRelatorio(String textoRelatorio) {
        this.textoRelatorio = textoRelatorio;
    }

    public String getImportancia() {
        return importancia;
    }

    public void setImportancia(String importancia) {
        this.importancia = importancia;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }

    public OffsetDateTime getEntregueEm() {
        return entregueEm;
    }

    public void setEntregueEm(OffsetDateTime entregueEm) {
        this.entregueEm = entregueEm;
    }

    public OffsetDateTime getLidoEm() {
        return lidoEm;
    }

    public void setLidoEm(OffsetDateTime lidoEm) {
        this.lidoEm = lidoEm;
    }

    public UUID getLidoPorUsuarioId() {
        return lidoPorUsuarioId;
    }

    public void setLidoPorUsuarioId(UUID lidoPorUsuarioId) {
        this.lidoPorUsuarioId = lidoPorUsuarioId;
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

}

