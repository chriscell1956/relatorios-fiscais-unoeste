package br.com.unoeste.relatorios.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController
{
    @GetMapping("/")
    public String home(Model model)
    {
        model.addAttribute("titulo", "Central de Relatórios - Segurança Unoeste");
        return "index";
    }

    @GetMapping("/plantao")
    public String plantao(Model model)
    {
        model.addAttribute("titulo", "Painel do Fiscal - Plantão e Relatório");
        return "plantao-fiscal";
    }
}
