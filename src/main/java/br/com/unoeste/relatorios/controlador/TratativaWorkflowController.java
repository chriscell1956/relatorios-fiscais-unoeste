package br.com.unoeste.relatorios.controlador;

import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.TratativaRepositorio;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class TratativaWorkflowController {
    private final TratativaRepositorio tratativas;
    private final RelatorioRepositorio relatorios;
    private final UsuarioRepositorio usuarios;
    private final VigilanteRepositorio vigilantes;
    public TratativaWorkflowController(TratativaRepositorio t, RelatorioRepositorio r, UsuarioRepositorio u, VigilanteRepositorio v) {
        tratativas=t; relatorios=r; usuarios=u; vigilantes=v;
    }

    @PostMapping("/tratativas/{id}/concluir")
    @PreAuthorize("hasRole('FISCAL')")
    public String concluir(@PathVariable UUID id, Authentication auth) {
        UUID userId=usuarios.findByEmailIgnoreCase(auth.getName()).orElseThrow().getId();
        UUID fiscalId=vigilantes.findByUsuarioId(userId).orElseThrow().getId();
        var t=tratativas.findById(id).orElseThrow(); var r=relatorios.findById(t.getRelatorioId()).orElseThrow();
        if(!r.getFiscalId().equals(fiscalId)) return "redirect:/plantao?erro=permissao";
        if(!"EM_ANDAMENTO".equals(t.getSituacao())) return "redirect:/plantao?erro=estado";
        t.setSituacao("AGUARDANDO_VALIDACAO"); t.setConcluidaEm(OffsetDateTime.now()); t.setAtualizadaEm(OffsetDateTime.now()); tratativas.save(t);
        return "redirect:/plantao?concluida=true";
    }

    @PostMapping("/admin/tratativas/{id}/validar")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public String validar(@PathVariable UUID id) {
        tratativas.findById(id).ifPresent(t->{
            if("AGUARDANDO_VALIDACAO".equals(t.getSituacao())) { t.setSituacao("VALIDADA"); t.setAtualizadaEm(OffsetDateTime.now()); tratativas.save(t); }
        });
        return "redirect:/admin/tratativas?validada=true";
    }
}
