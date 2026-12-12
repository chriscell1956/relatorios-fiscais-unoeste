package br.com.unoeste.relatorios.configuracao;

import br.com.unoeste.relatorios.entidade.Usuario;
import br.com.unoeste.relatorios.entidade.Vigilante;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AutenticacaoService implements UserDetailsService {
    private final UsuarioRepositorio usuarios;
    private final VigilanteRepositorio vigilantes;

    public AutenticacaoService(UsuarioRepositorio usuarios, VigilanteRepositorio vigilantes) {
        this.usuarios = usuarios;
        this.vigilantes = vigilantes;
    }

    @Override
    public UserDetails loadUserByUsername(String identificador) throws UsernameNotFoundException {
        Usuario usuario = identificador.contains("@")
                ? usuarios.findByEmailIgnoreCase(identificador).orElseThrow(() -> falha(identificador))
                : vigilantes.findByMatricula(identificador)
                    .flatMap(v -> usuarios.findById(v.getUsuarioId()))
                    .orElseThrow(() -> falha(identificador));
        if (!"ATIVO".equalsIgnoreCase(usuario.getSituacao())) throw falha(identificador);
        return User.withUsername(usuario.getEmail())
                .password(usuario.getSenhaHash())
                .roles("USUARIO")
                .build();
    }

    private UsernameNotFoundException falha(String identificador) {
        return new UsernameNotFoundException("Usuário ou matrícula não encontrados: " + identificador);
    }
}
