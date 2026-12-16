package br.com.unoeste.relatorios.repositorio;

import br.com.unoeste.relatorios.entidade.Plantao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;
import java.util.Optional;

@Repository
public interface PlantaoRepositorio extends JpaRepository<Plantao, UUID> {
    Optional<Plantao> findFirstByFiscalIdAndSituacaoOrderByInicioEmDesc(UUID fiscalId, String situacao);
}
