package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.entidade.Equipe;
import br.com.unoeste.relatorios.entidade.Plantao;
import br.com.unoeste.relatorios.entidade.Relatorio;
import br.com.unoeste.relatorios.entidade.Tratativa;
import br.com.unoeste.relatorios.entidade.Unidade;
import br.com.unoeste.relatorios.entidade.Vigilante;
import br.com.unoeste.relatorios.repositorio.EquipeRepositorio;
import br.com.unoeste.relatorios.repositorio.PlantaoRepositorio;
import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.TratativaRepositorio;
import br.com.unoeste.relatorios.repositorio.UnidadeRepositorio;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
    private final RelatorioRepositorio relatorios;
    private final UsuarioRepositorio usuarios;
    private final VigilanteRepositorio vigilantes;
    private final PlantaoRepositorio plantoes;
    private final EquipeRepositorio equipes;
    private final UnidadeRepositorio unidades;
    private final TratativaRepositorio tratativas;

    public AdminRelatorioController(RelatorioRepositorio relatorios, UsuarioRepositorio usuarios,
                                    VigilanteRepositorio vigilantes, PlantaoRepositorio plantoes,
                                    EquipeRepositorio equipes, UnidadeRepositorio unidades,
                                    TratativaRepositorio tratativas) {
        this.relatorios = relatorios; this.usuarios = usuarios; this.vigilantes = vigilantes;
        this.plantoes = plantoes; this.equipes = equipes; this.unidades = unidades;
        this.tratativas = tratativas;
    }

    @GetMapping("/admin/relatorios")
    public String lista(Model model) {
        Map<UUID, Vigilante> vigilantePorId = vigilantes.findAll().stream()
                .collect(Collectors.toMap(Vigilante::getId, v -> v, (a, b) -> a));
        Map<UUID, Equipe> equipePorId = equipes.findAll().stream()
                .collect(Collectors.toMap(Equipe::getId, e -> e, (a, b) -> a));
        Map<UUID, Unidade> unidadePorId = unidades.findAll().stream()
                .collect(Collectors.toMap(Unidade::getId, u -> u, (a, b) -> a));
        Map<UUID, Plantao> plantaoPorId = plantoes.findAll().stream()
                .collect(Collectors.toMap(Plantao::getId, p -> p, (a, b) -> a));
        List<Relatorio> todos = relatorios.findAll().stream()
                .filter(r -> !"CANCELADO".equals(r.getSituacao()))
                .sorted(Comparator.comparing(Relatorio::getDataOcorrencia,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        List<UUID> ids = todos.stream().map(Relatorio::getId).toList();
        Map<UUID, List<Tratativa>> tratativasPorRelatorio = ids.isEmpty() ? Map.of()
                : tratativas.findByRelatorioIdInOrderByCriadaEmDesc(ids).stream()
                    .collect(Collectors.groupingBy(Tratativa::getRelatorioId));
        model.addAttribute("grupos", construirGrupos(todos, vigilantePorId, plantaoPorId,
                equipePorId, unidadePorId, tratativasPorRelatorio));
        return "admin-relatorios";
    }

    /** Um cartão representa um plantão real; suas ocorrências são linhas do mesmo documento. */
    private List<RelatorioGrupoView> construirGrupos(List<Relatorio> todos,
            Map<UUID, Vigilante> vigilantePorId, Map<UUID, Plantao> plantaoPorId,
            Map<UUID, Equipe> equipePorId, Map<UUID, Unidade> unidadePorId,
            Map<UUID, List<Tratativa>> tratativasPorRelatorio) {
        Map<UUID, List<Relatorio>> porPlantao = todos.stream().filter(r -> r.getPlantaoId() != null)
                .collect(Collectors.groupingBy(Relatorio::getPlantaoId, LinkedHashMap::new, Collectors.toList()));
        List<RelatorioGrupoView> grupos = new ArrayList<>();
        porPlantao.forEach((plantaoId, ocorrencias) -> {
            Plantao plantao = plantaoPorId.get(plantaoId);
            if (plantao == null) return;
            ocorrencias.sort(Comparator.comparing(Relatorio::getDataOcorrencia,
                    Comparator.nullsLast(Comparator.naturalOrder())));
            Vigilante fiscal = vigilantePorId.get(plantao.getFiscalId());
            Equipe equipe = fiscal == null ? null : equipePorId.get(fiscal.getEquipeId());
            Unidade unidade = fiscal == null ? unidadePorId.get(plantao.getUnidadeId())
                    : unidadePorId.get(fiscal.getUnidadeId());
            grupos.add(new RelatorioGrupoView(plantao, ocorrencias, fiscal, equipe, unidade,
                    tratativasPorRelatorio));
        });
        grupos.sort(Comparator.comparing(RelatorioGrupoView::getInicio,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return grupos;
    }

    @PostMapping("/admin/relatorios/grupo/ler")
    public String lerGrupo(@RequestParam List<UUID> plantaoIds, Authentication autenticacao) {
        UUID usuarioId = usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow().getId();
        OffsetDateTime agora = OffsetDateTime.now(ZONA_BRASILIA);
        relatorios.findAll().stream().filter(r -> plantaoIds.contains(r.getPlantaoId())).forEach(r -> {
            if (r.getLidoEm() == null) { r.setLidoEm(agora); r.setLidoPorUsuarioId(usuarioId); relatorios.save(r); }
        });
        return "redirect:/admin/relatorios";
    }

    @PostMapping("/admin/relatorios/{id}/ler")
    public String ler(@PathVariable UUID id, Authentication autenticacao) {
        UUID usuarioId = usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow().getId();
        relatorios.findById(id).ifPresent(r -> {
            if (r.getLidoEm() == null) { r.setLidoEm(OffsetDateTime.now(ZONA_BRASILIA)); r.setLidoPorUsuarioId(usuarioId); relatorios.save(r); }
        });
        return "redirect:/admin/relatorios";
    }
}

class RelatorioGrupoView {
    private final Plantao plantao;
    private final List<Relatorio> ocorrencias;
    private final Vigilante fiscal;
    private final Equipe equipe;
    private final Unidade unidade;
    private final Map<UUID, List<Tratativa>> tratativasPorRelatorio;

    RelatorioGrupoView(Plantao plantao, List<Relatorio> ocorrencias, Vigilante fiscal,
                       Equipe equipe, Unidade unidade, Map<UUID, List<Tratativa>> tratativas) {
        this.plantao = plantao; this.ocorrencias = new ArrayList<>(ocorrencias);
        this.fiscal = fiscal; this.equipe = equipe; this.unidade = unidade;
        this.tratativasPorRelatorio = tratativas;
    }
    public UUID getPlantaoId() { return plantao.getId(); }
    public List<UUID> getPlantaoIds() { return List.of(plantao.getId()); }
    public List<Relatorio> getOcorrencias() { return ocorrencias; }
    public Map<UUID, List<Tratativa>> getTratativasPorRelatorio() { return tratativasPorRelatorio; }
    public String getNomeFiscal() { return fiscal == null ? "Fiscal não identificado" : fiscal.getNome(); }
    public String getEquipe() { return equipe == null ? "Equipe não informada" : equipe.getNome(); }
    public String getCampus() {
        if (unidade == null) return "Unidade não informada";
        return unidade.getNome() + (unidade.getCidade() == null ? "" : " — " + unidade.getCidade() + "/" + unidade.getEstado());
    }
    public OffsetDateTime getInicio() { return plantao.getInicioEm(); }
    public String getData() { return formatar(plantao.getInicioEm(), "dd/MM/yyyy"); }
    public String getJanela() {
        OffsetDateTime inicio = plantao.getInicioEm();
        OffsetDateTime fim = plantao.getFimEm() == null && inicio != null ? inicio.plusHours(12) : plantao.getFimEm();
        if (inicio == null) return "Horário não identificado";
        return formatar(inicio, "dd/MM/yyyy HH:mm") + " até " + formatar(fim, "dd/MM/yyyy HH:mm");
    }
    public String getSituacao() {
        if (ocorrencias.stream().anyMatch(r -> "EM_EDICAO".equals(r.getSituacao()))) return "EM_EDICAO";
        if (ocorrencias.stream().anyMatch(r -> "PENDENTE".equals(r.getSituacao()) || "ENTREGUE".equals(r.getSituacao()))) return "PENDENTE";
        return ocorrencias.stream().map(Relatorio::getSituacao).filter(Objects::nonNull).findFirst().orElse("PENDENTE");
    }
    public boolean isTodosLidos() { return ocorrencias.stream().allMatch(r -> r.getLidoEm() != null); }
    private String formatar(OffsetDateTime data, String formato) {
        return data == null ? "--" : data.atZoneSameInstant(ZoneId.of("America/Sao_Paulo"))
                .format(DateTimeFormatter.ofPattern(formato));
    }
}
