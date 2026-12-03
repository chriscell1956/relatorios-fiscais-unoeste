package br.com.unoeste.relatorios;

import org.h2.tools.RunScript;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MigrationEstruturaTest {

    @Test
    void deveCriarAsTabelasDaFundacao() throws Exception {

        try (Connection conexao = DriverManager.getConnection(
                "jdbc:h2:mem:migration_teste;DB_CLOSE_DELAY=-1",
                "sa",
                ""
        )) {

            Path arquivo = Path.of(
                    "src/main/resources/db/migration/V1__fundacao_portugues.sql"
            );

            try (var leitor = Files.newBufferedReader(arquivo)) {
                RunScript.execute(conexao, leitor);
            }

            String sql = """
                    SELECT COUNT(*)
                    FROM INFORMATION_SCHEMA.TABLES
                    WHERE TABLE_SCHEMA = 'PUBLIC'
                    AND TABLE_TYPE = 'BASE TABLE'
                    """;

            try (Statement comando = conexao.createStatement();
                 ResultSet resultado = comando.executeQuery(sql)) {

                resultado.next();

                assertEquals(17, resultado.getInt(1));
            }
        }
    }
}