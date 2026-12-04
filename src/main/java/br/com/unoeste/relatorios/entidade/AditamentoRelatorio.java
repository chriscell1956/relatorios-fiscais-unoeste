package br.com.unoeste.relatorios.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * JPA mapping for the aditamentos_relatorios table in the initial migration.
 * Os identificadores de relacionamento permanecem como UUIDs para preservar as chaves compostas do esquema.
 */
@Entity
@Table(name = "aditamentos_relatorios")
public class AditamentoRelatorio {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "organizacao_id", nullable = false)
    private UUID organizacaoId;

    @Column(name = "relatorio_id", nullable = false)
    private UUID relatorioId;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(name = "motivo", columnDefinition = "text")
    private String motivo;

    @Column(name = "texto_aditamento", nullable = false, columnDefinition = "text")
    private String textoAditamento;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    public AditamentoRelatorio() {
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

    public UUID getRelatorioId() {
        return relatorioId;
    }

    public void setRelatorioId(UUID relatorioId) {
        this.relatorioId = relatorioId;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(UUID usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getTextoAditamento() {
        return textoAditamento;
    }

    public void setTextoAditamento(String textoAditamento) {
        this.textoAditamento = textoAditamento;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(OffsetDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

}

