package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.entidade.Tratativa;
import br.com.unoeste.relatorios.repositorio.MensagemTratativaRepositorio;
import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.TratativaRepositorio;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@PreAuthorize("hasRole('SUPERVISOR')")
public class AdminTratativaController {
    private final TratativaRepositorio tratativas;
    private final MensagemTratativaRepositorio mensagens;
    private final RelatorioRepositorio relatorios;
    private final UsuarioRepositorio usuarios;
    private final VigilanteRepositorio vigilantes;

    public AdminTratativaController(TratativaRepositorio tratativas, MensagemTratativaRepositorio mensagens,
                                    RelatorioRepositorio relatorios, UsuarioRepositorio usuarios,
                                    VigilanteRepositorio vigilantes) {
        this.tratativas = tratativas; this.mensagens = mensagens; this.relatorios = relatorios;
        this.usuarios = usuarios; this.vigilantes = vigilantes;
    }

    @GetMapping("/admin/tratativas")
    public String lista(Model model) {
        var lista = tratativas.findAll().stream()
                .sorted((a, b) -> b.getCriadaEm().compareTo(a.getCriadaEm())).toList();
        var ids = lista.stream().map(Tratativa::getId).toList();
        var listaMensagens = ids.isEmpty() ? java.util.List.<br.com.unoeste.relatorios.entidade.MensagemTratativa>of()
                : mensagens.findByTratativaIdInOrderByCriadaEmAsc(ids);
        var usuariosPorId = usuarios.findAllById(listaMensagens.stream()
                        .map(m -> m.getUsuarioId()).distinct().toList()).stream()
                .collect(Collectors.toMap(u -> u.getId(), u -> u.getNome()));
        var relatorioLista = relatorios.findAll().stream()
                .sorted((a, b) -> b.getDataRelatorio().compareTo(a.getDataRelatorio())).toList();
        model.addAttribute("tratativas", lista);
        model.addAttribute("mensagensPorTratativa", listaMensagens.stream()
                .collect(Collectors.groupingBy(m -> m.getTratativaId())));
        model.addAttribute("nomesUsuarios", usuariosPorId);
        model.addAttribute("relatorios", relatorioLista);
        return "admin-tratativas";
    }

    @PostMapping("/admin/tratativas")
    public String criar(@RequestParam UUID relatorioId, @RequestParam String descricao,
                        @RequestParam(defaultValue="MEDIA") String importancia, Authentication auth) {
        if (descricao == null || descricao.isBlank() || descricao.length() > 5000) return "redirect:/admin/tratativas?erro=descricao";
        if (!java.util.Set.of("BAIXA", "MEDIA", "ALTA", "CRITICA").contains(importancia)) {
            return "redirect:/admin/tratativas?erro=importancia";
        }
        var relatorio = relatorios.findById(relatorioId).orElse(null);
        if (relatorio == null) return "redirect:/admin/tratativas?erro=relatorio";
        UUID autor = usuarios.findByEmailIgnoreCase(auth.getName()).orElseThrow().getId();
        var fiscal = vigilantes.findById(relatorio.getFiscalId()).orElse(null);
        if (fiscal == null || fiscal.getUsuarioId() == null) return "redirect:/admin/tratativas?erro=fiscal";
        Tratativa t = new Tratativa(); t.setId(UUID.randomUUID()); t.setOrganizacaoId(relatorio.getOrganizacaoId());
        t.setRelatorioId(relatorioId); t.setCriadoPorUsuarioId(autor); t.setResponsavelUsuarioId(fiscal.getUsuarioId());
        t.setTrechoSelecionado(relatorio.getTextoRelatorio() == null ? "Relatório" : relatorio.getTextoRelatorio());
        t.setDescricao(descricao.trim()); t.setImportancia(importancia); t.setSituacao("ABERTA");
        t.setCriadaEm(OffsetDateTime.now()); tratativas.save(t);
        return "redirect:/admin/tratativas?criada=true";
    }

    @PostMapping("/admin/tratativas/marcar")
    public String marcarTrecho(@RequestParam UUID relatorioId, @RequestParam String trechoSelecionado,
                               Authentication auth) {
        if (trechoSelecionado == null || trechoSelecionado.isBlank() || trechoSelecionado.length() > 10000) {
            return "redirect:/admin/relatorios?erro=trecho";
        }
        var relatorio = relatorios.findById(relatorioId).orElse(null);
        if (relatorio == null) return "redirect:/admin/relatorios?erro=relatorio";
        var fiscal = vigilantes.findById(relatorio.getFiscalId()).orElse(null);
        if (fiscal == null || fiscal.getUsuarioId() == null) return "redirect:/admin/relatorios?erro=fiscal";
        var autor = usuarios.findByEmailIgnoreCase(auth.getName()).orElseThrow().getId();
        Tratativa t = new Tratativa();
        t.setId(UUID.randomUUID());
        t.setOrganizacaoId(relatorio.getOrganizacaoId());
        t.setRelatorioId(relatorioId);
        t.setCriadoPorUsuarioId(autor);
        t.setResponsavelUsuarioId(fiscal.getUsuarioId());
        t.setTrechoSelecionado(trechoSelecionado.trim());
        t.setDescricao("Aguardando detalhamento da tratativa");
        t.setImportancia("MEDIA");
        t.setSituacao("ABERTA");
        t.setCriadaEm(OffsetDateTime.now());
        tratativas.save(t);
        return "redirect:/admin/tratativas?marcada=true";
    }

    @PostMapping("/admin/tratativas/{id}/detalhar")
    public String detalhar(@PathVariable UUID id, @RequestParam String descricao,
                           @RequestParam(defaultValue = "MEDIA") String importancia) {
        if (descricao == null || descricao.isBlank() || descricao.length() > 5000
                || !java.util.Set.of("BAIXA", "MEDIA", "ALTA", "CRITICA").contains(importancia)) {
            return "redirect:/admin/tratativas?erro=detalhamento";
        }
        tratativas.findById(id).ifPresent(t -> {
            if (!"VALIDADA".equals(t.getSituacao())) {
                t.setDescricao(descricao.trim());
                t.setImportancia(importancia);
                t.setAtualizadaEm(OffsetDateTime.now());
                tratativas.save(t);
            }
        });
        return "redirect:/admin/tratativas?detalhada=true";
    }
}
