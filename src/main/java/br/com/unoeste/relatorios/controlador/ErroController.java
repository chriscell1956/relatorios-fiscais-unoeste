package br.com.unoeste.relatorios.controlador;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class ErroController implements ErrorController {
    @RequestMapping("/error")
    public String erro(HttpServletRequest request, Model model) {
        Object status = request.getAttribute("jakarta.servlet.error.status_code");
        int codigo = status instanceof Integer ? (Integer) status : 500;
        model.addAttribute("codigo", codigo);
        model.addAttribute("mensagem", codigo == 404
                ? "O endereço informado não existe nesta versão do sistema."
                : "O sistema encontrou um erro ao processar a solicitação.");
        return "erro";
    }
}
