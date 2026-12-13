package br.com.unoeste.relatorios.repositorio;
import br.com.unoeste.relatorios.entidade.Tratativa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
public interface TratativaRepositorio extends JpaRepository<Tratativa, UUID> {
    List<Tratativa> findByRelatorioIdInOrderByCriadaEmDesc(Collection<UUID> relatorioIds);
}
