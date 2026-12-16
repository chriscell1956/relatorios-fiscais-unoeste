package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.entidade.Relatorio;
import br.com.unoeste.relatorios.entidade.Plantao;
import br.com.unoeste.relatorios.repositorio.PlantaoRepositorio;
import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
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
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@PreAuthorize("hasRole('SUPERVISOR')")
public class AdminRelatorioController {
    private static final ZoneId ZONA_BRASILIA = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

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
        Map<UUID, Plantao> plantaoPorId = plantoes.findAll().stream()
                .collect(Collectors.toMap(Plantao::getId, p -> p, (a, b) -> a));
        List<RelatorioGrupoView> grupos = construirGrupos(relatorios.findAll(), nomes, plantaoPorId);
        model.addAttribute("grupos", grupos);
        return "admin-relatorios";
    }

    /** Agrupa ocorrências do mesmo fiscal em janelas de plantão de até 12 horas. */
    private List<RelatorioGrupoView> construirGrupos(List<Relatorio> todos, Map<UUID, String> nomes,
                                                     Map<UUID, Plantao> plantaoPorId) {
        Map<UUID, List<Relatorio>> porFiscal = todos.stream()
                .filter(r -> !"CANCELADO".equals(r.getSituacao()))
                .collect(Collectors.groupingBy(Relatorio::getFiscalId));
        List<RelatorioGrupoView> grupos = new ArrayList<>();

        porFiscal.forEach((fiscalId, relatoriosDoFiscal) -> {
            List<Relatorio> ordenados = relatoriosDoFiscal.stream()
                    .sorted(Comparator.comparing(Relatorio::getDataOcorrencia,
                            Comparator.nullsLast(Comparator.naturalOrder())))
                    .toList();
            List<Relatorio> atual = new ArrayList<>();
            OffsetDateTime inicioJanela = null;
            for (Relatorio relatorio : ordenados) {
                OffsetDateTime momento = relatorio.getDataOcorrencia();
                boolean novaJanela = !atual.isEmpty() && momento != null && inicioJanela != null
                        && momento.isAfter(inicioJanela.plusHours(12));
                if (novaJanela) {
                    grupos.add(new RelatorioGrupoView(fiscalId,
                            nomes.getOrDefault(fiscalId, "Fiscal não identificado"), atual, plantaoPorId));
                    atual = new ArrayList<>();
                    inicioJanela = null;
                }
                atual.add(relatorio);
                if (inicioJanela == null && momento != null) inicioJanela = momento;
            }
            if (!atual.isEmpty()) {
                grupos.add(new RelatorioGrupoView(fiscalId,
                        nomes.getOrDefault(fiscalId, "Fiscal não identificado"), atual, plantaoPorId));
            }
        });
        grupos.sort(Comparator.comparing(RelatorioGrupoView::getInicio,
                Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(RelatorioGrupoView::getNomeFiscal));
        return grupos;
    }

    @PostMapping("/admin/relatorios/grupo/ler")
    public String lerGrupo(@RequestParam List<UUID> plantaoIds, Authentication autenticacao) {
        var usuarioId = usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow().getId();
        OffsetDateTime agora = OffsetDateTime.now(ZONA_BRASILIA);
        relatorios.findAll().stream()
                .filter(r -> plantaoIds.contains(r.getPlantaoId()))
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
                relatorio.setLidoEm(OffsetDateTime.now(ZONA_BRASILIA));
                relatorio.setLidoPorUsuarioId(usuarioId);
                relatorios.save(relatorio);
            }
        });
        return "redirect:/admin/relatorios";
    }
}

class RelatorioGrupoView {
    private final UUID fiscalId;
    private final String nomeFiscal;
    private final List<Relatorio> ocorrencias;
    private final Map<UUID, Plantao> plantaoPorId;

    RelatorioGrupoView(UUID fiscalId, String nomeFiscal, List<Relatorio> ocorrencias,
                       Map<UUID, Plantao> plantaoPorId) {
        this.fiscalId = fiscalId;
        this.nomeFiscal = nomeFiscal;
        this.ocorrencias = new ArrayList<>(ocorrencias);
        this.plantaoPorId = plantaoPorId;
    }

    public UUID getFiscalId() { return fiscalId; }
    public String getNomeFiscal() { return nomeFiscal; }
    public List<Relatorio> getOcorrencias() { return ocorrencias; }
    public UUID getPlantaoId() { return ocorrencias.get(0).getPlantaoId(); }
    public List<UUID> getPlantaoIds() {
        return ocorrencias.stream().map(Relatorio::getPlantaoId)
                .collect(Collectors.collectingAndThen(Collectors.toCollection(LinkedHashSet::new), List::copyOf));
    }
    public OffsetDateTime getInicio() {
        return getPlantaoIds().stream().map(plantaoPorId::get).filter(java.util.Objects::nonNull)
                .map(Plantao::getInicioEm).filter(java.util.Objects::nonNull)
                .min(Comparator.naturalOrder()).orElse(ocorrencias.get(0).getDataOcorrencia());
    }
    public String getJanela() {
        OffsetDateTime inicio = getInicio();
        if (inicio == null) return "horário não identificado";
        OffsetDateTime fim = inicio.plusHours(12);
        return inicio.atZoneSameInstant(ZoneId.of("America/Sao_Paulo")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                + " até " + fim.atZoneSameInstant(ZoneId.of("America/Sao_Paulo")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
    public boolean isTodosLidos() { return ocorrencias.stream().allMatch(r -> r.getLidoEm() != null); }
}
