package br.com.unoeste.relatorios.repositorio;

import br.com.unoeste.relatorios.entidade.Relatorio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface RelatorioRepositorio extends JpaRepository<Relatorio, UUID> {
    List<Relatorio> findByFiscalIdAndSituacaoNotOrderByDataOcorrenciaDescCriadoEmDesc(UUID fiscalId, String situacao);
}
