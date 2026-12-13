package br.com.unoeste.relatorios.controlador;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.TratativaRepositorio;
@Controller
@PreAuthorize("hasRole('SUPERVISOR')")
public class AdminController {
    private final RelatorioRepositorio relatorios; private final TratativaRepositorio tratativas;
    public AdminController(RelatorioRepositorio relatorios, TratativaRepositorio tratativas) { this.relatorios=relatorios; this.tratativas=tratativas; }
    @GetMapping("/admin")
    public String painel(Model model) { var rs=relatorios.findAll(); var ts=tratativas.findAll(); model.addAttribute("totalRelatorios",rs.size()); model.addAttribute("pendentesLeitura",rs.stream().filter(r -> r.getLidoEm()==null).count()); model.addAttribute("tratativasAbertas",ts.stream().filter(t -> !"CONCLUIDA".equalsIgnoreCase(t.getSituacao())).count()); return "admin-dashboard"; }
}
