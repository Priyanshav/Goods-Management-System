package com.goodsmanagement.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.StringUtils;

/**
 * Normalizes cloud-provider database URLs (Render DATABASE_URL, Railway MYSQL_URL)
 * into Spring Boot JDBC properties, falling back to an embedded H2 database when
 * no external datasource is configured.
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (StringUtils.hasText(environment.getProperty("spring.datasource.url"))) {
            return;
        }

        Map<String, Object> props = new LinkedHashMap<>();
        String databaseUrl = firstNonEmpty(
                environment.getProperty("DATABASE_URL"),
                environment.getProperty("MYSQL_URL"));

        if (StringUtils.hasText(databaseUrl)) {
            configureFromUri(databaseUrl.trim(), props);
        } else if (hasRailwayMysqlHostVars(environment)) {
            String host = environment.getProperty("MYSQLHOST");
            String port = firstNonEmpty(environment.getProperty("MYSQLPORT"), "3306");
            String db = firstNonEmpty(environment.getProperty("MYSQLDATABASE"), "goods");
            props.put("spring.datasource.url",
                    "jdbc:mysql://" + host + ":" + port + "/" + db
                            + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true");
            props.put("spring.datasource.username", environment.getProperty("MYSQLUSER", "root"));
            props.put("spring.datasource.password", environment.getProperty("MYSQLPASSWORD", ""));
            props.put("spring.datasource.driver-class-name", "com.mysql.cj.jdbc.Driver");
        } else {
            props.put("spring.datasource.url", "jdbc:h2:file:./data/goods;MODE=MySQL;DB_CLOSE_DELAY=-1");
            props.put("spring.datasource.username", "sa");
            props.put("spring.datasource.password", "");
            props.put("spring.datasource.driver-class-name", "org.h2.Driver");
        }

        environment.getPropertySources().addFirst(new MapPropertySource("cloudDatabaseConfig", props));
    }

    private void configureFromUri(String rawUrl, Map<String, Object> props) {
        if (rawUrl.startsWith("jdbc:")) {
            props.put("spring.datasource.url", rawUrl);
            return;
        }
        URI uri = URI.create(rawUrl);
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        String host = uri.getHost();
        int port = uri.getPort();
        String path = uri.getPath() == null ? "" : uri.getPath();
        String query = StringUtils.hasText(uri.getQuery()) ? "?" + uri.getQuery() : "";

        if (StringUtils.hasText(uri.getUserInfo())) {
            String[] parts = uri.getUserInfo().split(":", 2);
            props.put("spring.datasource.username", decode(parts[0]));
            props.put("spring.datasource.password", parts.length > 1 ? decode(parts[1]) : "");
        }

        if (scheme.equals("postgres") || scheme.equals("postgresql")) {
            int resolvedPort = port > 0 ? port : 5432;
            props.put("spring.datasource.url", "jdbc:postgresql://" + host + ":" + resolvedPort + path + query);
            props.put("spring.datasource.driver-class-name", "org.postgresql.Driver");
        } else if (scheme.equals("mysql")) {
            int resolvedPort = port > 0 ? port : 3306;
            String mysqlQuery = StringUtils.hasText(query)
                    ? query
                    : "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
            props.put("spring.datasource.url", "jdbc:mysql://" + host + ":" + resolvedPort + path + mysqlQuery);
            props.put("spring.datasource.driver-class-name", "com.mysql.cj.jdbc.Driver");
        } else {
            props.put("spring.datasource.url", rawUrl);
        }
    }

    private boolean hasRailwayMysqlHostVars(ConfigurableEnvironment env) {
        return StringUtils.hasText(env.getProperty("MYSQLHOST"))
                && StringUtils.hasText(env.getProperty("MYSQLUSER"));
    }

    private String firstNonEmpty(String first, String second) {
        return StringUtils.hasText(first) ? first : second;
    }

    private String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
