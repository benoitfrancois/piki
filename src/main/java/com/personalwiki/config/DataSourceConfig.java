package com.personalwiki.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String username;

    // Jasypt automatically decrypts the ENC(...) before injection.
    @Value("${spring.datasource.password}")
    private String saPassword;

    @Bean
    @Primary
    public DataSource dataSource() {
        // Reads the key passed by the bat via --jasypt.encryptor.password=KEY
        String masterKey = System.getProperty("jasypt.encryptor.password");
        if (masterKey == null || masterKey.isBlank()) {
            throw new IllegalStateException(
                    "[Piki] Clé manquante. Vérifier que --jasypt.encryptor.password=KEY est passé au démarrage."
            );
        }

        // H2 CIPHER=AES expects: ‘<fileKey> <saPassword>’
        String h2Password = masterKey + " " + saPassword;

        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(url);
        ds.setUsername(username);
        ds.setPassword(h2Password);
        ds.setDriverClassName("org.h2.Driver");
        ds.setMaximumPoolSize(1);
        ds.setMaxLifetime(0);
        ds.setConnectionTestQuery("SELECT 1");

        return ds;
    }
}
