package br.com.unoeste.relatorios.configuracao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableMethodSecurity
public class SecurityConfig
{
    private final RedirecionamentoLoginSucesso redirecionamentoLoginSucesso;
    public SecurityConfig(RedirecionamentoLoginSucesso redirecionamentoLoginSucesso) { this.redirecionamentoLoginSucesso = redirecionamentoLoginSucesso; }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
    {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/api/status", "/css/**", "/h2-console/**").permitAll()
                .requestMatchers("/admin/**").hasRole("SUPERVISOR")
                .anyRequest().authenticated()
            )
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler(redirecionamentoLoginSucesso)
                .permitAll())
            .logout(logout -> logout.permitAll());

        return http.build();
    }
}
