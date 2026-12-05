package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.entidade.Plantao;
import br.com.unoeste.relatorios.entidade.Relatorio;
import br.com.unoeste.relatorios.entidade.Vigilante;
import br.com.unoeste.relatorios.repositorio.PlantaoRepositorio;
import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Controller
public class PlantaoController {

    @Autowired
    private VigilanteRepositorio vigilanteRepositorio;

    @Autowired
    private PlantaoRepositorio plantaoRepositorio;

    @Autowired
    private RelatorioRepositorio relatorioRepositorio;

    @GetMapping("/plantao")
    public String painelPlantao(Model model) {
        List<Vigilante> vigilantes = vigilanteRepositorio.findAll();
        List<Relatorio> relatoriosSalvos = relatorioRepositorio.findAll();

        model.addAttribute("vigilantes", vigilantes);
        model.addAttribute("relatoriosSalvos", relatoriosSalvos);
        model.addAttribute("titulo", "Painel de Controle do Fiscal — Plantão e Relatório");
        return "plantao-fiscal";
    }

    @PostMapping("/plantao/salvar")
    public String salvarRelatorio(
            @RequestParam("vigilanteId") UUID vigilanteId,
            @RequestParam("textoRelatorio") String textoRelatorio,
            @RequestParam("importancia") String importancia,
            Model model) {

        UUID orgId = UUID.fromString("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11"); // Organizacao Seed

        Vigilante vigilante = vigilanteRepositorio.findById(vigilanteId).orElse(null);
        if (vigilante == null && !vigilanteRepositorio.findAll().isEmpty()) {
            vigilante = vigilanteRepositorio.findAll().get(0);
        }

        // Criar Plantao
        Plantao plantao = new Plantao();
        plantao.setId(UUID.randomUUID());
        plantao.setOrganizacaoId(orgId);
        plantao.setFiscalId(vigilante != null ? vigilante.getId() : UUID.randomUUID());
        plantao.setUnidadeId(vigilante != null ? vigilante.getUnidadeId() : null);
        plantao.setInicioEm(OffsetDateTime.now());
        plantao.setSituacao("EM_ANDAMENTO");
        plantao.setCriadoEm(OffsetDateTime.now());
        plantaoRepositorio.save(plantao);

        // Criar Relatorio
        Relatorio relatorio = new Relatorio();
        relatorio.setId(UUID.randomUUID());
        relatorio.setOrganizacaoId(orgId);
        relatorio.setPlantaoId(plantao.getId());
        relatorio.setFiscalId(plantao.getFiscalId());
        relatorio.setDataRelatorio(LocalDate.now());
        dataRelatorioSet: // label dummy
        relatorio.setDataOcorrencia(OffsetDateTime.now());
        relatorio.setTextoRelatorio(textoRelatorio);
        relatorio.setImportancia(importancia);
        relatorio.setSituacao("EM_EDICAO");
        relatorio.setCriadoEm(OffsetDateTime.now());
        relatorioRepositorio.save(relatorio);

        return "redirect:/plantao?sucesso=true";
    }
}
