package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.entidade.Usuario;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SenhaController {
    private final UsuarioRepositorio usuarios;
    private final PasswordEncoder encoder;

    public SenhaController(UsuarioRepositorio usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @GetMapping("/senha")
    public String formulario() { return "senha"; }

    @PostMapping("/senha")
    public String alterar(@RequestParam String senhaAtual,
                          @RequestParam String novaSenha,
                          @RequestParam String confirmacao,
                          Authentication autenticacao,
                          Model model) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(autenticacao.getName()).orElseThrow();
        if (!encoder.matches(senhaAtual, usuario.getSenhaHash())) {
            model.addAttribute("erro", "A senha atual está incorreta.");
            return "senha";
        }
        if (novaSenha.length() < 8 || !novaSenha.equals(confirmacao)) {
            model.addAttribute("erro", "A nova senha deve ter pelo menos 8 caracteres e coincidir na confirmação.");
            return "senha";
        }
        usuario.setSenhaHash(encoder.encode(novaSenha));
        usuarios.save(usuario);
        model.addAttribute("sucesso", "Senha alterada com sucesso.");
        return "senha";
    }
}
