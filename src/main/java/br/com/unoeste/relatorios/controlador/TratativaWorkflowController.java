package br.com.unoeste.relatorios.controlador;
import br.com.unoeste.relatorios.repositorio.TratativaRepositorio;
import java.time.OffsetDateTime; import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.stereotype.Controller; import org.springframework.web.bind.annotation.*;
@Controller
public class TratativaWorkflowController { private final TratativaRepositorio tratativas; public TratativaWorkflowController(TratativaRepositorio t){tratativas=t;}
 @PostMapping("/tratativas/{id}/concluir") @PreAuthorize("hasAnyRole('FISCAL','SUPERVISOR')") public String concluir(@PathVariable UUID id){tratativas.findById(id).ifPresent(t->{t.setSituacao("CONCLUIDA");t.setConcluidaEm(OffsetDateTime.now());tratativas.save(t);});return "redirect:/plantao";}
 @PostMapping("/admin/tratativas/{id}/validar") @PreAuthorize("hasRole('SUPERVISOR')") public String validar(@PathVariable UUID id){tratativas.findById(id).ifPresent(t->{t.setSituacao("VALIDADA");tratativas.save(t);});return "redirect:/admin/tratativas";}
}
