package br.com.unoeste.relatorios.controlador;
import br.com.unoeste.relatorios.entidade.Tratativa;
import br.com.unoeste.relatorios.repositorio.TratativaRepositorio;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import java.time.OffsetDateTime; import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.Authentication; import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*;
@Controller @PreAuthorize("hasRole('SUPERVISOR')")
public class AdminTratativaController {
 private final TratativaRepositorio tratativas; private final UsuarioRepositorio usuarios;
 public AdminTratativaController(TratativaRepositorio t, UsuarioRepositorio u){tratativas=t;usuarios=u;}
 @GetMapping("/admin/tratativas") public String lista(Model m){m.addAttribute("tratativas",tratativas.findAll());return "admin-tratativas";}
 @PostMapping("/admin/tratativas") public String criar(@RequestParam UUID relatorioId,@RequestParam String descricao,@RequestParam(defaultValue="MEDIA") String importancia,Authentication a){
  UUID autor=usuarios.findByEmailIgnoreCase(a.getName()).map(u->u.getId()).orElseThrow(); Tratativa t=new Tratativa(); t.setId(UUID.randomUUID()); t.setOrganizacaoId(UUID.fromString("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")); t.setRelatorioId(relatorioId); t.setCriadoPorUsuarioId(autor); t.setTrechoSelecionado("Relatório "+relatorioId); t.setDescricao(descricao); t.setImportancia(importancia); t.setSituacao("ABERTA"); t.setCriadaEm(OffsetDateTime.now()); tratativas.save(t); return "redirect:/admin/tratativas";
 }
}
