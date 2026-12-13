package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.entidade.Usuario;
import br.com.unoeste.relatorios.entidade.Vigilante;
import br.com.unoeste.relatorios.entidade.VinculoUsuario;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import br.com.unoeste.relatorios.repositorio.VinculoUsuarioRepositorio;
import br.com.unoeste.relatorios.repositorio.EquipeRepositorio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Controller
@RequestMapping("/admin/fiscais")
@PreAuthorize("hasRole('SUPERVISOR')")
public class AdminFiscalController {
    private static final UUID ORGANIZACAO = UUID.fromString("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11");
    private final UsuarioRepositorio usuarios;
    private final VigilanteRepositorio vigilantes;
    private final VinculoUsuarioRepositorio vinculos;
    private final PasswordEncoder encoder;
    private final EquipeRepositorio equipes;

    public AdminFiscalController(UsuarioRepositorio usuarios, VigilanteRepositorio vigilantes,
                                 VinculoUsuarioRepositorio vinculos, PasswordEncoder encoder, EquipeRepositorio equipes) {
        this.usuarios = usuarios; this.vigilantes = vigilantes; this.vinculos = vinculos; this.encoder = encoder; this.equipes = equipes;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("fiscais", vigilantes.findAll());
        model.addAttribute("equipes", equipes.findAll());
        return "admin-fiscais";
    }

    @GetMapping("/supervisor")
    public String telaSupervisor() { return "admin-supervisor"; }

    @PostMapping
    public String criar(@RequestParam String nome, @RequestParam String email,
                        @RequestParam String matricula, @RequestParam String senha,
                        @RequestParam(required = false) UUID equipeId,
                        Model model) {
        if (senha.length() < 8) { model.addAttribute("erro", "A senha temporária deve ter pelo menos 8 caracteres."); return lista(model); }
        if (usuarios.findByEmailIgnoreCase(email).isPresent() || vigilantes.findByMatricula(matricula).isPresent()) {
            model.addAttribute("erro", "E-mail ou matrícula já cadastrados."); return lista(model);
        }
        OffsetDateTime agora = OffsetDateTime.now();
        UUID usuarioId = UUID.randomUUID();
        Usuario usuario = new Usuario(); usuario.setId(usuarioId); usuario.setNome(nome); usuario.setEmail(email);
        usuario.setSenhaHash(encoder.encode(senha)); usuario.setSituacao("ATIVO"); usuario.setCriadoEm(agora); usuarios.save(usuario);
        VinculoUsuario vinculo = new VinculoUsuario(); vinculo.setId(UUID.randomUUID()); vinculo.setOrganizacaoId(ORGANIZACAO);
        vinculo.setUsuarioId(usuarioId); vinculo.setPerfil("FISCAL"); vinculo.setSituacao("ATIVO"); vinculo.setCriadoEm(agora); vinculos.save(vinculo);
        Vigilante fiscal = new Vigilante(); fiscal.setId(UUID.randomUUID()); fiscal.setOrganizacaoId(ORGANIZACAO); fiscal.setUsuarioId(usuarioId);
        fiscal.setMatricula(matricula); fiscal.setNome(nome); fiscal.setSituacao("ATIVO"); fiscal.setCriadoEm(agora); vigilantes.save(fiscal);
        fiscal.setEquipeId(equipeId); vigilantes.save(fiscal);
        model.addAttribute("sucesso", "Fiscal cadastrado. Entregue a senha temporária com segurança."); return lista(model);
    }

    @PostMapping("/supervisores")
    public String criarSupervisor(@RequestParam String nome, @RequestParam String email,
                                  @RequestParam String senha, Model model) {
        if (senha.length() < 8) { model.addAttribute("erro", "A senha temporária deve ter pelo menos 8 caracteres."); return lista(model); }
        if (usuarios.findByEmailIgnoreCase(email).isPresent()) { model.addAttribute("erro", "Este e-mail já está cadastrado."); return lista(model); }
        OffsetDateTime agora = OffsetDateTime.now(); UUID usuarioId = UUID.randomUUID();
        Usuario usuario = new Usuario(); usuario.setId(usuarioId); usuario.setNome(nome); usuario.setEmail(email);
        usuario.setSenhaHash(encoder.encode(senha)); usuario.setSituacao("ATIVO"); usuario.setCriadoEm(agora); usuarios.save(usuario);
        VinculoUsuario vinculo = new VinculoUsuario(); vinculo.setId(UUID.randomUUID()); vinculo.setOrganizacaoId(ORGANIZACAO);
        vinculo.setUsuarioId(usuarioId); vinculo.setPerfil("SUPERVISOR"); vinculo.setSituacao("ATIVO"); vinculo.setCriadoEm(agora); vinculos.save(vinculo);
        model.addAttribute("sucesso", "Supervisor cadastrado. Faça o primeiro acesso e altere a senha."); return lista(model);
    }
}
