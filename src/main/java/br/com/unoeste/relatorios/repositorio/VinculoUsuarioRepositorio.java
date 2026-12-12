package br.com.unoeste.relatorios.repositorio;

import br.com.unoeste.relatorios.entidade.VinculoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface VinculoUsuarioRepositorio extends JpaRepository<VinculoUsuario, UUID> {
    Optional<VinculoUsuario> findByUsuarioId(UUID usuarioId);
}
