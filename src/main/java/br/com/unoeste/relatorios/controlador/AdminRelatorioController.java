package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import java.time.OffsetDateTime;
import java.util.UUID;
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

    public AdminRelatorioController(RelatorioRepositorio relatorios, UsuarioRepositorio usuarios) {
        this.relatorios = relatorios;
        this.usuarios = usuarios;
    }

    @GetMapping("/admin/relatorios")
    public String lista(Model model) {
        model.addAttribute("relatorios", relatorios.findAll().stream()
                .sorted((a, b) -> b.getDataRelatorio().compareTo(a.getDataRelatorio())).toList());
        return "admin-relatorios";
    }

    @PostMapping("/admin/relatorios/{id}/ler")
    public String ler(@PathVariable UUID id, Authentication autenticacao) {
        var usuarioId = usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow().getId();
        relatorios.findById(id).ifPresent(relatorio -> {
            if (relatorio.getLidoEm() == null) {
                relatorio.setLidoEm(OffsetDateTime.now());
                relatorio.setLidoPorUsuarioId(usuarioId);
                relatorios.save(relatorio);
            }
        });
        return "redirect:/admin/relatorios";
    }
}
