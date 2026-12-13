package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.TratativaRepositorio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@PreAuthorize("hasRole('SUPERVISOR')")
public class AdminController {
    private final RelatorioRepositorio relatorios;
    private final TratativaRepositorio tratativas;

    public AdminController(RelatorioRepositorio relatorios, TratativaRepositorio tratativas) {
        this.relatorios = relatorios;
        this.tratativas = tratativas;
    }

    @GetMapping("/admin")
    public String painel(Model model) {
        var listaRelatorios = relatorios.findAll();
        var listaTratativas = tratativas.findAll();
        model.addAttribute("totalRelatorios", listaRelatorios.size());
        model.addAttribute("pendentesLeitura", listaRelatorios.stream().filter(r -> r.getLidoEm() == null).count());
        model.addAttribute("relatoriosLidos", listaRelatorios.stream().filter(r -> r.getLidoEm() != null).count());
        model.addAttribute("relatoriosUrgentes", listaRelatorios.stream()
                .filter(r -> "URGENTE".equalsIgnoreCase(r.getImportancia())).count());
        model.addAttribute("tratativasAbertas", listaTratativas.stream()
                .filter(t -> !"VALIDADA".equalsIgnoreCase(t.getSituacao())
                        && !"CONCLUIDA".equalsIgnoreCase(t.getSituacao())).count());
        model.addAttribute("tratativasAguardandoValidacao", listaTratativas.stream()
                .filter(t -> "AGUARDANDO_VALIDACAO".equalsIgnoreCase(t.getSituacao())).count());
        model.addAttribute("tratativasValidadas", listaTratativas.stream()
                .filter(t -> "VALIDADA".equalsIgnoreCase(t.getSituacao())).count());
        return "admin-dashboard";
    }
}
