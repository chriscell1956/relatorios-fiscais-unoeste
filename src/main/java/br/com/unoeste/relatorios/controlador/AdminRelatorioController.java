package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import br.com.unoeste.relatorios.repositorio.PlantaoRepositorio;
import br.com.unoeste.relatorios.entidade.Relatorio;
import br.com.unoeste.relatorios.entidade.Plantao;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@PreAuthorize("hasRole('SUPERVISOR')")
public class AdminRelatorioController {
    private final RelatorioRepositorio relatorios;
    private final UsuarioRepositorio usuarios;
    private final VigilanteRepositorio vigilantes;
    private final PlantaoRepositorio plantoes;

    public AdminRelatorioController(RelatorioRepositorio relatorios, UsuarioRepositorio usuarios,
                                    VigilanteRepositorio vigilantes, PlantaoRepositorio plantoes) {
        this.relatorios = relatorios;
        this.usuarios = usuarios;
        this.vigilantes = vigilantes;
        this.plantoes = plantoes;
    }

    @GetMapping("/admin/relatorios")
    public String lista(Model model) {
        Map<UUID, String> nomes = vigilantes.findAll().stream()
                .collect(Collectors.toMap(v -> v.getId(), v -> v.getNome(), (a, b) -> a));
        Map<UUID, Plantao> plantoesPorId = plantoes.findAll().stream()
                .collect(Collectors.toMap(Plantao::getId, p -> p, (a, b) -> a));
        Map<ChaveGrupo, List<Relatorio>> agrupados = relatorios.findAll().stream()
                .filter(r -> !"CANCELADO".equals(r.getSituacao()))
                .sorted(Comparator.comparing(Relatorio::getDataOcorrencia,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.groupingBy(r -> new ChaveGrupo(r.getFiscalId(), r.getPlantaoId()),
                        LinkedHashMap::new, Collectors.toList()));
        List<RelatorioGrupoView> grupos = agrupados.entrySet().stream()
                .map(e -> new RelatorioGrupoView(e.getKey().fiscalId(), e.getKey().plantaoId(),
                        nomes.getOrDefault(e.getKey().fiscalId(), "Fiscal não identificado"),
                        plantoesPorId.get(e.getKey().plantaoId()), e.getValue()))
                .sorted(Comparator.comparing(RelatorioGrupoView::getInicio, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(RelatorioGrupoView::getNomeFiscal))
                .toList();
        model.addAttribute("grupos", grupos);
        return "admin-relatorios";
    }

    @PostMapping("/admin/relatorios/grupo/ler")
    public String lerGrupo(@org.springframework.web.bind.annotation.RequestParam UUID plantaoId,
                           Authentication autenticacao) {
        var usuarioId = usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow().getId();
        OffsetDateTime agora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
        relatorios.findAll().stream()
                .filter(r -> plantaoId.equals(r.getPlantaoId()))
                .forEach(r -> {
                    if (r.getLidoEm() == null) {
                        r.setLidoEm(agora);
                        r.setLidoPorUsuarioId(usuarioId);
                        relatorios.save(r);
                    }
                });
        return "redirect:/admin/relatorios";
    }

    @PostMapping("/admin/relatorios/{id}/ler")
    public String ler(@PathVariable UUID id, Authentication autenticacao) {
        var usuarioId = usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow().getId();
        relatorios.findById(id).ifPresent(relatorio -> {
            if (relatorio.getLidoEm() == null) {
                relatorio.setLidoEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
                relatorio.setLidoPorUsuarioId(usuarioId);
                relatorios.save(relatorio);
            }
        });
        return "redirect:/admin/relatorios";
    }
}

record ChaveGrupo(UUID fiscalId, UUID plantaoId) { }

class RelatorioGrupoView {
    private final UUID fiscalId;
    private final UUID plantaoId;
    private final String nomeFiscal;
    private final Plantao plantao;
    private final List<Relatorio> ocorrencias;

    RelatorioGrupoView(UUID fiscalId, UUID plantaoId, String nomeFiscal, Plantao plantao, List<Relatorio> ocorrencias) {
        this.fiscalId = fiscalId;
        this.plantaoId = plantaoId;
        this.nomeFiscal = nomeFiscal;
        this.plantao = plantao;
        this.ocorrencias = new ArrayList<>(ocorrencias);
    }

    public UUID getFiscalId() { return fiscalId; }
    public UUID getPlantaoId() { return plantaoId; }
    public String getNomeFiscal() { return nomeFiscal; }
    public List<Relatorio> getOcorrencias() { return ocorrencias; }
    public OffsetDateTime getInicio() { return plantao == null ? ocorrencias.get(0).getDataOcorrencia() : plantao.getInicioEm(); }
    public String getJanela() {
        if (plantao == null || plantao.getInicioEm() == null) return "horário não identificado";
        var zona = ZoneId.of("America/Sao_Paulo");
        var inicio = plantao.getInicioEm().atZoneSameInstant(zona);
        var fim = plantao.getFimEm() == null ? inicio.plusHours(12) : plantao.getFimEm().atZoneSameInstant(zona);
        return inicio.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + " até " + fim.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
    public boolean isTodosLidos() { return ocorrencias.stream().allMatch(r -> r.getLidoEm() != null); }
}
