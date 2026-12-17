package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.entidade.Plantao;
import br.com.unoeste.relatorios.entidade.Relatorio;
import br.com.unoeste.relatorios.entidade.Vigilante;
import br.com.unoeste.relatorios.repositorio.PlantaoRepositorio;
import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import br.com.unoeste.relatorios.repositorio.UnidadeRepositorio;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import br.com.unoeste.relatorios.entidade.Unidade;
import br.com.unoeste.relatorios.entidade.Tratativa;
import br.com.unoeste.relatorios.repositorio.TratativaRepositorio;
import br.com.unoeste.relatorios.repositorio.MensagemTratativaRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
public class PlantaoController {

    private static final ZoneId ZONA_BRASILIA = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    @Autowired
    private VigilanteRepositorio vigilanteRepositorio;

    @Autowired
    private UnidadeRepositorio unidadeRepositorio;

    @Autowired
    private UsuarioRepositorio usuarios;

    @Autowired
    private PlantaoRepositorio plantaoRepositorio;

    @Autowired
    private RelatorioRepositorio relatorioRepositorio;

    @Autowired
    private TratativaRepositorio tratativaRepositorio;

    @Autowired
    private MensagemTratativaRepositorio mensagemTratativaRepositorio;

    @GetMapping("/plantao")
    @PreAuthorize("hasRole('FISCAL')")
    public String painelPlantao(Model model, Authentication autenticacao) {
        List<Vigilante> vigilantes = vigilanteRepositorio.findAll();
        Map<UUID, Unidade> unidades = unidadeRepositorio.findAll().stream()
                .collect(Collectors.toMap(Unidade::getId, Function.identity()));
        vigilantes.forEach(v -> {
            Unidade unidade = unidades.get(v.getUnidadeId());
            if (unidade != null) {
                v.setDescricaoUnidade(unidade.getNome() + " — " + unidade.getCidade() + "/" + unidade.getEstado());
            }
        });
        UUID usuarioId = usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow().getId();
        Vigilante vigilanteAutenticado = vigilanteRepositorio.findByUsuarioId(usuarioId).orElseThrow();
        List<Relatorio> relatoriosSalvos = relatorioRepositorio
                .findByFiscalIdAndSituacaoNotOrderByDataOcorrenciaDescCriadoEmDesc(vigilanteAutenticado.getId(), "CANCELADO");
        List<UUID> relatorioIds = relatoriosSalvos.stream().map(Relatorio::getId).toList();
        List<Tratativa> tratativasFiscais = relatorioIds.isEmpty()
                ? List.of() : tratativaRepositorio.findByRelatorioIdInOrderByCriadaEmDesc(relatorioIds);
        List<UUID> tratativaIds = tratativasFiscais.stream().map(Tratativa::getId).toList();

        model.addAttribute("vigilantes", vigilantes);
        model.addAttribute("vigilanteAutenticado", vigilanteAutenticado);
        model.addAttribute("usuarioAutenticado", autenticacao.getName());
        model.addAttribute("relatoriosSalvos", relatoriosSalvos);
        model.addAttribute("horariosRelatorios", relatoriosSalvos.stream()
                .collect(Collectors.toMap(Relatorio::getId, r -> r.getDataOcorrencia() == null
                        ? "--:--"
                        : r.getDataOcorrencia().atZoneSameInstant(ZONA_BRASILIA).format(FORMATO_HORA))));
        model.addAttribute("relatoriosPorId", relatoriosSalvos.stream()
                .collect(Collectors.toMap(Relatorio::getId, Function.identity())));
        model.addAttribute("tratativasFiscais", tratativasFiscais);
        model.addAttribute("mensagensPorTratativaFiscal", tratativaIds.isEmpty() ? Map.of()
                : mensagemTratativaRepositorio.findByTratativaIdInOrderByCriadaEmAsc(tratativaIds).stream()
                    .collect(Collectors.groupingBy(m -> m.getTratativaId())));
        model.addAttribute("titulo", "Painel de Controle do Fiscal — Plantão e Relatório");
        return "plantao-fiscal";
    }

    @PostMapping("/plantao/salvar")
    @PreAuthorize("hasRole('FISCAL')")
    public String salvarRelatorio(
            @RequestParam("textoRelatorio") String textoRelatorio,
            @RequestParam("importancia") String importancia,
            @RequestParam(value = "relatorioId", required = false) UUID relatorioId,
            Model model,
            Authentication autenticacao) {

        UUID orgId = UUID.fromString("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11"); // Organizacao Seed

        Vigilante vigilante = vigilanteRepositorio.findByUsuarioId(
                usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow().getId()).orElseThrow();

        OffsetDateTime agora = OffsetDateTime.now(ZONA_BRASILIA);
        UUID fiscalId = vigilante.getId();
        Plantao plantao = plantaoRepositorio
                .findFirstByFiscalIdAndSituacaoOrderByInicioEmDesc(fiscalId, "EM_ANDAMENTO")
                .orElse(null);
        if (plantao == null || plantao.getInicioEm() == null || agora.isAfter(plantao.getInicioEm().plusHours(12))) {
            if (plantao != null && "EM_ANDAMENTO".equals(plantao.getSituacao())) {
                plantao.setSituacao("ENCERRADO");
                plantao.setFimEm(plantao.getInicioEm().plusHours(12));
                plantaoRepositorio.save(plantao);
            }
            plantao = new Plantao();
            plantao.setId(UUID.randomUUID());
            plantao.setOrganizacaoId(orgId);
            plantao.setFiscalId(fiscalId);
            plantao.setUnidadeId(vigilante.getUnidadeId());
            plantao.setInicioEm(agora);
            plantao.setSituacao("EM_ANDAMENTO");
            plantao.setCriadoEm(agora);
            plantaoRepositorio.save(plantao);
        }

        if (relatorioId != null) {
            Relatorio existente = relatorioRepositorio.findById(relatorioId).orElse(null);
            if (existente == null || !fiscalId.equals(existente.getFiscalId())
                    || !plantao.getId().equals(existente.getPlantaoId())
                    || !"EM_EDICAO".equals(existente.getSituacao())) {
                return "redirect:/plantao?erro=permissao";
            }
            existente.setTextoRelatorio(textoRelatorio.trim());
            existente.setImportancia(importancia);
            existente.setAtualizadoEm(agora);
            relatorioRepositorio.save(existente);
            return "redirect:/plantao?editado=true";
        }

        // Criar Relatorio
        Relatorio relatorio = new Relatorio();
        relatorio.setId(UUID.randomUUID());
        relatorio.setOrganizacaoId(orgId);
        relatorio.setPlantaoId(plantao.getId());
        relatorio.setFiscalId(plantao.getFiscalId());
        relatorio.setDataRelatorio(LocalDate.now(ZONA_BRASILIA));
        relatorio.setDataOcorrencia(agora);
        relatorio.setTextoRelatorio(textoRelatorio);
        relatorio.setImportancia(importancia);
        relatorio.setSituacao("EM_EDICAO");
        relatorio.setCriadoEm(agora);
        relatorioRepositorio.save(relatorio);

        return "redirect:/plantao?sucesso=true";
    }

    /** Salva automaticamente uma linha sem criar cartões ou apagar o histórico. */
    @PostMapping("/plantao/rascunho")
    @PreAuthorize("hasRole('FISCAL')")
    @ResponseBody
    public Map<String, Object> salvarRascunho(@RequestParam(value = "relatorioId", required = false) UUID relatorioId,
                                               @RequestParam String textoRelatorio,
                                               @RequestParam(defaultValue = "NORMAL") String importancia,
                                               Authentication autenticacao) {
        Map<String, Object> resposta = new HashMap<>();
        if (textoRelatorio == null || textoRelatorio.isBlank() || textoRelatorio.length() > 10000) {
            resposta.put("salvo", false); resposta.put("mensagem", "Texto vazio ou muito longo"); return resposta;
        }
        UUID usuarioId = usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow().getId();
        Vigilante vigilante = vigilanteRepositorio.findByUsuarioId(usuarioId).orElseThrow();
        OffsetDateTime agora = OffsetDateTime.now(ZONA_BRASILIA);
        Relatorio relatorio = relatorioId == null ? null : relatorioRepositorio.findById(relatorioId).orElse(null);
        if (relatorio != null && (!vigilante.getId().equals(relatorio.getFiscalId())
                || !"EM_EDICAO".equals(relatorio.getSituacao()))) {
            resposta.put("salvo", false); resposta.put("mensagem", "Relatório não editável"); return resposta;
        }
        Plantao plantao = plantaoRepositorio.findFirstByFiscalIdAndSituacaoOrderByInicioEmDesc(vigilante.getId(), "EM_ANDAMENTO").orElse(null);
        if (plantao == null || plantao.getInicioEm() == null || agora.isAfter(plantao.getInicioEm().plusHours(12))) {
            if (plantao != null && "EM_ANDAMENTO".equals(plantao.getSituacao())) {
                plantao.setSituacao("ENCERRADO"); plantao.setFimEm(plantao.getInicioEm().plusHours(12)); plantaoRepositorio.save(plantao);
            }
            plantao = new Plantao(); plantao.setId(UUID.randomUUID()); plantao.setOrganizacaoId(vigilante.getOrganizacaoId());
            plantao.setFiscalId(vigilante.getId()); plantao.setUnidadeId(vigilante.getUnidadeId()); plantao.setInicioEm(agora);
            plantao.setSituacao("EM_ANDAMENTO"); plantao.setCriadoEm(agora); plantaoRepositorio.save(plantao);
        }
        if (relatorio == null) {
            relatorio = new Relatorio(); relatorio.setId(UUID.randomUUID()); relatorio.setOrganizacaoId(vigilante.getOrganizacaoId());
            relatorio.setPlantaoId(plantao.getId()); relatorio.setFiscalId(vigilante.getId()); relatorio.setDataRelatorio(LocalDate.now(ZONA_BRASILIA));
            relatorio.setDataOcorrencia(agora); relatorio.setSituacao("EM_EDICAO"); relatorio.setCriadoEm(agora);
        }
        relatorio.setTextoRelatorio(textoRelatorio.trim()); relatorio.setImportancia(importancia); relatorio.setAtualizadoEm(agora);
        relatorioRepositorio.save(relatorio);
        resposta.put("salvo", true); resposta.put("id", relatorio.getId()); resposta.put("horario", relatorio.getDataOcorrencia());
        return resposta;
    }

    @PostMapping("/plantao/relatorios/{id}/editar")
    @PreAuthorize("hasRole('FISCAL')")
    public String editarRelatorio(@PathVariable UUID id,
                                  @RequestParam("textoRelatorio") String textoRelatorio,
                                  @RequestParam("importancia") String importancia,
                                  Authentication autenticacao) {
        if (textoRelatorio == null || textoRelatorio.isBlank() || textoRelatorio.length() > 10000) {
            return "redirect:/plantao?erro=texto-invalido";
        }
        UUID usuarioId = usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow().getId();
        UUID fiscalId = vigilanteRepositorio.findByUsuarioId(usuarioId).orElseThrow().getId();
        Relatorio relatorio = relatorioRepositorio.findById(id).orElse(null);
        if (relatorio == null || !relatorio.getFiscalId().equals(fiscalId)) {
            return "redirect:/plantao?erro=permissao";
        }
        if (!"EM_EDICAO".equals(relatorio.getSituacao())) {
            return "redirect:/plantao?erro=nao-editavel";
        }
        relatorio.setTextoRelatorio(textoRelatorio.trim());
        relatorio.setImportancia(importancia);
        relatorio.setAtualizadoEm(OffsetDateTime.now(ZONA_BRASILIA));
        relatorioRepositorio.save(relatorio);
        return "redirect:/plantao?editado=true";
    }

    @PostMapping("/plantao/relatorios/{id}/excluir")
    @PreAuthorize("hasRole('FISCAL')")
    public String excluirRascunho(@PathVariable UUID id, Authentication autenticacao) {
        UUID usuarioId = usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow().getId();
        UUID fiscalId = vigilanteRepositorio.findByUsuarioId(usuarioId).orElseThrow().getId();
        Relatorio relatorio = relatorioRepositorio.findById(id).orElse(null);
        if (relatorio == null || !relatorio.getFiscalId().equals(fiscalId)) {
            return "redirect:/plantao?erro=permissao";
        }
        if (!"EM_EDICAO".equals(relatorio.getSituacao())) {
            return "redirect:/plantao?erro=nao-excluivel";
        }
        relatorio.setSituacao("CANCELADO");
        relatorio.setAtualizadoEm(OffsetDateTime.now(ZONA_BRASILIA));
        relatorioRepositorio.save(relatorio);
        return "redirect:/plantao?excluido=true";
    }
}
