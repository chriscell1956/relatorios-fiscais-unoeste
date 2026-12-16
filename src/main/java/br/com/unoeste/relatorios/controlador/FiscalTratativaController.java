package br.com.unoeste.relatorios.controlador;
import br.com.unoeste.relatorios.repositorio.TratativaRepositorio;
import br.com.unoeste.relatorios.entidade.MensagemTratativa;
import br.com.unoeste.relatorios.repositorio.MensagemTratativaRepositorio;
import br.com.unoeste.relatorios.repositorio.RelatorioRepositorio;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import java.time.OffsetDateTime; import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.Authentication; import org.springframework.stereotype.Controller; import org.springframework.web.bind.annotation.*;
@Controller
public class FiscalTratativaController {
 private final TratativaRepositorio tratativas; private final MensagemTratativaRepositorio mensagens; private final UsuarioRepositorio usuarios; private final VigilanteRepositorio vigilantes; private final RelatorioRepositorio relatorios;
 public FiscalTratativaController(TratativaRepositorio t, MensagemTratativaRepositorio m, UsuarioRepositorio u, VigilanteRepositorio v, RelatorioRepositorio r){tratativas=t;mensagens=m;usuarios=u;vigilantes=v;relatorios=r;}
 @PostMapping("/tratativas/{id}/responder") @PreAuthorize("hasRole('FISCAL')") public String responder(@PathVariable UUID id,@RequestParam String resposta,Authentication auth){
  if(resposta==null || resposta.isBlank() || resposta.length()>10000) return "redirect:/plantao?erro=mensagem";
  UUID usuarioId=usuarios.findByEmailIgnoreCase(auth.getName()).orElseThrow().getId(); UUID fiscalId=vigilantes.findByUsuarioId(usuarioId).orElseThrow().getId();
  var t=tratativas.findById(id).orElseThrow(); var rel=relatorios.findById(t.getRelatorioId()).orElseThrow();
  if(!rel.getFiscalId().equals(fiscalId)) return "redirect:/plantao?erro=permissao";
  if("VALIDADA".equals(t.getSituacao())) return "redirect:/plantao?erro=tratativa-validada";
  MensagemTratativa mensagem=new MensagemTratativa(); mensagem.setId(UUID.randomUUID()); mensagem.setOrganizacaoId(t.getOrganizacaoId()); mensagem.setTratativaId(t.getId()); mensagem.setUsuarioId(usuarioId); mensagem.setMensagem(resposta.trim()); mensagem.setCriadaEm(OffsetDateTime.now()); mensagens.save(mensagem);
  t.setSituacao("EM_ANDAMENTO"); t.setAtualizadaEm(OffsetDateTime.now()); tratativas.save(t); return "redirect:/plantao?resposta=true";
 }
 @PostMapping("/tratativas/{id}/dispensar") @PreAuthorize("hasRole('FISCAL')") public String dispensar(@PathVariable UUID id,Authentication auth){
  UUID usuarioId=usuarios.findByEmailIgnoreCase(auth.getName()).orElseThrow().getId(); UUID fiscalId=vigilantes.findByUsuarioId(usuarioId).orElseThrow().getId();
  var t=tratativas.findById(id).orElseThrow(); var rel=relatorios.findById(t.getRelatorioId()).orElseThrow();
  if(!rel.getFiscalId().equals(fiscalId)) return "redirect:/plantao?erro=permissao";
  if("VALIDADA".equals(t.getSituacao())) return "redirect:/plantao?erro=tratativa-validada";
  t.setSituacao("DISPENSADA"); t.setAtualizadaEm(OffsetDateTime.now()); tratativas.save(t); return "redirect:/plantao?dispensada=true";
 }
}
