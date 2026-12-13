package br.com.unoeste.relatorios.configuracao;

import com.azure.core.credential.AccessToken;
import com.azure.core.credential.TokenRequestContext;
import com.azure.identity.DefaultAzureCredential;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

/** DataSource do Azure PostgreSQL autenticado pela identidade gerenciada da VM. */
@Configuration
@Profile("azure")
public class AzureDataSourceConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(AzureDataSourceConfig.class);
    private static final String POSTGRES_SCOPE =
            "https://ossrdbms-aad.database.windows.net/.default";
    private static final Duration TOKEN_SAFETY_MARGIN = Duration.ofMinutes(5);
    private static final Duration RETRY_DELAY = Duration.ofMinutes(1);

    private final ScheduledExecutorService tokenScheduler =
            Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "azure-postgresql-token-refresh");
                thread.setDaemon(true);
                return thread;
            });

    private DefaultAzureCredential credential;

    @Bean(name = "dataSource")
    @Primary
    public HikariDataSource dataSource(DataSourceProperties properties) {
        credential = new DefaultAzureCredentialBuilder().build();

        HikariDataSource dataSource = properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();

        AccessToken accessToken = obtainToken();
        dataSource.setPassword(accessToken.getToken());
        scheduleRefresh(dataSource, accessToken);
        return dataSource;
    }

    private AccessToken obtainToken() {
        AccessToken token = credential.getToken(new TokenRequestContext()
                .addScopes(POSTGRES_SCOPE))
                .block(Duration.ofSeconds(15));
        if (token == null || token.getToken() == null || token.getToken().isBlank()) {
            throw new IllegalStateException("A identidade gerenciada não forneceu token para o PostgreSQL");
        }
        return token;
    }

    private void scheduleRefresh(HikariDataSource dataSource, AccessToken currentToken) {
        long delaySeconds = Math.max(
                60,
                Duration.between(Instant.now(), currentToken.getExpiresAt().toInstant())
                        .minus(TOKEN_SAFETY_MARGIN)
                        .getSeconds());

        tokenScheduler.schedule(() -> refreshToken(dataSource), delaySeconds, TimeUnit.SECONDS);
    }

    private void refreshToken(HikariDataSource dataSource) {
        try {
            AccessToken refreshedToken = obtainToken();
            dataSource.setPassword(refreshedToken.getToken());

            HikariPoolMXBean pool = dataSource.getHikariPoolMXBean();
            if (pool != null) {
                pool.softEvictConnections();
            }
            scheduleRefresh(dataSource, refreshedToken);
        } catch (RuntimeException exception) {
            LOGGER.error("Não foi possível renovar o token Entra do PostgreSQL; nova tentativa em 1 minuto", exception);
            tokenScheduler.schedule(() -> refreshToken(dataSource),
                    RETRY_DELAY.toSeconds(), TimeUnit.SECONDS);
        }
    }

    @PreDestroy
    void shutdownScheduler() {
        tokenScheduler.shutdownNow();
    }
}
