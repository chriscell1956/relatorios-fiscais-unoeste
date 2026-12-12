package br.com.unoeste.relatorios.configuracao;

import br.com.unoeste.relatorios.entidade.Usuario;
import br.com.unoeste.relatorios.entidade.Vigilante;
import br.com.unoeste.relatorios.repositorio.UsuarioRepositorio;
import br.com.unoeste.relatorios.repositorio.VigilanteRepositorio;
import br.com.unoeste.relatorios.repositorio.VinculoUsuarioRepositorio;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AutenticacaoService implements UserDetailsService {
    private final UsuarioRepositorio usuarios;
    private final VigilanteRepositorio vigilantes;
    private final VinculoUsuarioRepositorio vinculos;

    public AutenticacaoService(UsuarioRepositorio usuarios, VigilanteRepositorio vigilantes, VinculoUsuarioRepositorio vinculos) {
        this.usuarios = usuarios;
        this.vigilantes = vigilantes;
        this.vinculos = vinculos;
    }

    @Override
    public UserDetails loadUserByUsername(String identificador) throws UsernameNotFoundException {
        Usuario usuario = identificador.contains("@")
                ? usuarios.findByEmailIgnoreCase(identificador).orElseThrow(() -> falha(identificador))
                : vigilantes.findByMatricula(identificador)
                    .flatMap(v -> usuarios.findById(v.getUsuarioId()))
                    .orElseThrow(() -> falha(identificador));
        if (!"ATIVO".equalsIgnoreCase(usuario.getSituacao())) throw falha(identificador);
        String perfil = vinculos.findByUsuarioId(usuario.getId()).map(v -> v.getPerfil()).orElse("USUARIO");
        return User.withUsername(usuario.getEmail())
                .password(usuario.getSenhaHash())
                .roles(perfil, "USUARIO")
                .build();
    }

    private UsernameNotFoundException falha(String identificador) {
        return new UsernameNotFoundException("Usuário ou matrícula não encontrados: " + identificador);
    }
}
