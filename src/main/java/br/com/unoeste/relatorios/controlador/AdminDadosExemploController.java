package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.entidade.Plantao;
import br.com.unoeste.relatorios.entidade.Relatorio;
import br.com.unoeste.relatorios.entidade.Vigilante;
import br.com.unoeste.relatorios.repositorio.PlantaoRepositorio;
import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

/** Carga manual, idempotente e explícita para a demonstração do fluxo. */
@Controller
@PreAuthorize("hasRole('SUPERVISOR')")
public class AdminDadosExemploController {
    private static final String MARCADOR = "[DEMONSTRAÇÃO]";
    private final VigilanteRepositorio vigilantes;
    private final PlantaoRepositorio plantoes;
    private final RelatorioRepositorio relatorios;

    public AdminDadosExemploController(VigilanteRepositorio vigilantes, PlantaoRepositorio plantoes,
                                       RelatorioRepositorio relatorios) {
        this.vigilantes = vigilantes;
        this.plantoes = plantoes;
        this.relatorios = relatorios;
    }

    @PostMapping("/admin/dados-exemplo")
    public String criar() {
        if (relatorios.findAll().stream().anyMatch(r -> r.getTextoRelatorio() != null
                && r.getTextoRelatorio().contains(MARCADOR))) {
            return "redirect:/admin?exemplos=existentes";
        }
        var primeiro = vigilantes.findByMatricula("76154").orElse(null);
        var segundo = vigilantes.findByMatricula("92335").orElse(null);
        if (primeiro == null || segundo == null) return "redirect:/admin?exemplos=sem-fiscais";
        criarRelatorios(primeiro, List.of(
                new Exemplo("Garrafa de café quebrada na copa do campus. Área isolada e limpeza solicitada.", "BAIXA"),
                new Exemplo("Colisão de veículos com vítimas na área externa do campus. Local preservado e responsáveis acionados.", "CRITICA")));
        criarRelatorios(segundo, List.of(
                new Exemplo("Vigilante deixou o posto antes do término sem comunicação prévia. Fato registrado para orientação.", "MEDIA"),
                new Exemplo("Portão encontrado destrancado durante ronda. Situação corrigida pela equipe.", "BAIXA")));
        return "redirect:/admin?exemplos=criados";
    }

    private void criarRelatorios(Vigilante fiscal, List<Exemplo> exemplos) {
        for (Exemplo exemplo : exemplos) {
            var agora = OffsetDateTime.now();
            Plantao plantao = new Plantao();
            plantao.setId(UUID.randomUUID());
            plantao.setOrganizacaoId(fiscal.getOrganizacaoId());
            plantao.setFiscalId(fiscal.getId());
            plantao.setUnidadeId(fiscal.getUnidadeId());
            plantao.setInicioEm(agora.minusHours(2));
            plantao.setSituacao("ENCERRADO");
            plantao.setCriadoEm(agora);
            plantoes.save(plantao);

            Relatorio relatorio = new Relatorio();
            relatorio.setId(UUID.randomUUID());
            relatorio.setOrganizacaoId(fiscal.getOrganizacaoId());
            relatorio.setPlantaoId(plantao.getId());
            relatorio.setFiscalId(fiscal.getId());
            relatorio.setDataRelatorio(LocalDate.now().minusDays(1));
            relatorio.setDataOcorrencia(agora.minusHours(1));
            relatorio.setTextoRelatorio(MARCADOR + " " + exemplo.texto());
            relatorio.setImportancia(exemplo.importancia());
            relatorio.setSituacao("ENTREGUE");
            relatorio.setEntregueEm(agora);
            relatorio.setCriadoEm(agora);
            relatorios.save(relatorio);
        }
    }

    private record Exemplo(String texto, String importancia) { }
}
