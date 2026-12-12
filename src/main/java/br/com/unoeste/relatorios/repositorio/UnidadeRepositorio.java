package br.com.unoeste.relatorios.repositorio;

import br.com.unoeste.relatorios.entidade.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UnidadeRepositorio extends JpaRepository<Unidade, UUID> {
}
