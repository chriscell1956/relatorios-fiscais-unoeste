package br.com.unoeste.relatorios.controlador;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class StatusController
{
    private final JdbcTemplate jdbcTemplate;

    public StatusController(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/api/status")
    public Map<String, String> status()
    {
        Map<String, String> resposta = new LinkedHashMap<>();

        resposta.put("aplicacao", "online");
        resposta.put("sistema", "Central de Relatórios - Segurança Unoeste");

        return resposta;
    }

    @GetMapping("/api/teste-conexao")
    public Map<String, String> testeConexao()
    {
        Map<String, String> resposta = new LinkedHashMap<>();

        try (Connection conexao = jdbcTemplate.getDataSource().getConnection())
        {
            String banco = conexao.getMetaData().getDatabaseProductName();
            String usuario = conexao.getMetaData().getUserName();

            resposta.put("conexao", "OK");
            resposta.put("banco", banco);
            resposta.put("usuario", usuario);
        }
        catch (Exception e)
        {
            resposta.put("conexao", "FALHOU");
            resposta.put("erro", e.getMessage());
        }

        return resposta;
    }
}