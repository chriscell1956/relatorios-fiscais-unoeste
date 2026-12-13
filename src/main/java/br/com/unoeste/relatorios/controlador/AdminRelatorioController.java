package br.com.unoeste.relatorios.controlador;
import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import java.time.OffsetDateTime; import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*;
@Controller @PreAuthorize("hasRole('SUPERVISOR')")
public class AdminRelatorioController { private final RelatorioRepositorio relatorios; public AdminRelatorioController(RelatorioRepositorio r){relatorios=r;} @GetMapping("/admin/relatorios") public String lista(Model m){m.addAttribute("relatorios",relatorios.findAll());return "admin-relatorios";} @PostMapping("/admin/relatorios/{id}/ler") public String ler(@PathVariable UUID id){relatorios.findById(id).ifPresent(r->{r.setLidoEm(OffsetDateTime.now());relatorios.save(r);});return "redirect:/admin/relatorios";} }
