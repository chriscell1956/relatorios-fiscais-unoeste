package br.com.unoeste.relatorios.repositorio;

import br.com.unoeste.relatorios.entidade.MensagemTratativa;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensagemTratativaRepositorio extends JpaRepository<MensagemTratativa, UUID> {
    List<MensagemTratativa> findByTratativaIdInOrderByCriadaEmAsc(Collection<UUID> tratativaIds);
    List<MensagemTratativa> findByTratativaIdOrderByCriadaEmAsc(UUID tratativaId);
}
