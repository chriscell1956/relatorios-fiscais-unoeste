package br.com.unoeste.relatorios.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * JPA mapping for the planos_modulos table in the initial migration.
 * Os identificadores de relacionamento permanecem como UUIDs para preservar as chaves compostas do esquema.
 */
@Entity
@Table(name = "planos_modulos")
public class PlanoModulo {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "plano_id", nullable = false)
    private UUID planoId;

    @Column(name = "modulo_id", nullable = false)
    private UUID moduloId;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    public PlanoModulo() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getPlanoId() {
        return planoId;
    }

    public void setPlanoId(UUID planoId) {
        this.planoId = planoId;
    }

    public UUID getModuloId() {
        return moduloId;
    }

    public void setModuloId(UUID moduloId) {
        this.moduloId = moduloId;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(OffsetDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

}

