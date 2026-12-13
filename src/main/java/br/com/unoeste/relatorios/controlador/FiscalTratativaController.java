package br.com.unoeste.relatorios.controlador;
import br.com.unoeste.relatorios.repositorio.TratativaRepositorio;
import java.time.OffsetDateTime; import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.stereotype.Controller; import org.springframework.web.bind.annotation.*;
@Controller
public class FiscalTratativaController { private final TratativaRepositorio tratativas; public FiscalTratativaController(TratativaRepositorio t){tratativas=t;}
 @PostMapping("/tratativas/{id}/responder") @PreAuthorize("hasRole('FISCAL')") public String responder(@PathVariable UUID id,@RequestParam String resposta){tratativas.findById(id).ifPresent(t->{t.setDescricao((t.getDescricao()==null?"":t.getDescricao()+"\n")+"Resposta do fiscal: "+resposta);t.setSituacao("EM_ANDAMENTO");t.setAtualizadaEm(OffsetDateTime.now());tratativas.save(t);});return "redirect:/plantao";}
}
