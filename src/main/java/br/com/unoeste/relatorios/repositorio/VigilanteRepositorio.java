package br.com.unoeste.relatorios.repositorio;

import br.com.unoeste.relatorios.entidade.Vigilante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface VigilanteRepositorio extends JpaRepository<Vigilante, UUID> {
    java.util.Optional<Vigilante> findByMatricula(String matricula);
    java.util.Optional<Vigilante> findByUsuarioId(java.util.UUID usuarioId);
}
