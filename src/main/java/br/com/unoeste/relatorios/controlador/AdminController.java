package br.com.unoeste.relatorios.controlador;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
@PreAuthorize("hasRole('SUPERVISOR')")
public class AdminController {
    @GetMapping("/admin")
    public String painel() { return "admin-dashboard"; }
}
