package dev.felipeflohr.dbeaverconfig;

import dev.felipeflohr.dbeaverconfig.data.config.DBeaverDataSourceConfig;
import dev.felipeflohr.dbeaverconfig.data.datasource.DBeaverConnection;
import dev.felipeflohr.dbeaverconfig.data.datasource.DBeaverConnectionConfiguration;
import dev.felipeflohr.dbeaverconfig.data.datasource.DBeaverDataSources;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DBeaverDataSourceConfigurationFieldsTest {

    private final DBeaverDataSource dataSource = new DBeaverDataSourceImpl(new ObjectMapper());

    @Test
    void readsManualConnectionFields() throws Exception {
        DBeaverConnectionConfiguration configuration = connection("data-sources-cases.json", "postgres-manual").getConfiguration();

        assertEquals("db.example.com", configuration.getHost());
        assertEquals("5432", configuration.getPort());
        assertEquals("sales", configuration.getDatabase());
        assertEquals("MANUAL", configuration.getConfigurationType());
        assertEquals("native", configuration.getAuthModel());
    }

    @Test
    void readsUrlModeConnection() throws Exception {
        DBeaverConnectionConfiguration configuration = connection("data-sources-cases.json", "postgres-url").getConfiguration();

        assertEquals("URL", configuration.getConfigurationType());
        assertEquals("jdbc:postgresql://url.example.com:5433/reports", configuration.getUrl());
        assertNull(configuration.getHost());
        assertNull(configuration.getPort());
        assertNull(configuration.getDatabase());
    }

    @Test
    void readsDriverPropertiesAndProviderProperties() throws Exception {
        DBeaverConnectionConfiguration postgres = connection("data-sources-cases.json", "postgres-manual").getConfiguration();
        DBeaverConnectionConfiguration oracle = connection("data-sources-cases.json", "oracle-sid").getConfiguration();

        assertEquals(Map.of("ssl", "true"), postgres.getProperties());
        assertEquals(Map.of(), postgres.getProviderProperties());
        assertEquals(Map.of("@dbeaver-sid-service@", "SID"), oracle.getProviderProperties());
        assertEquals("oracle-server", oracle.getServer());
    }

    @Test
    void connectionWithoutPropertiesHasEmptyMaps() throws Exception {
        DBeaverConnectionConfiguration configuration = connection("data-sources-cases.json", "postgres-url").getConfiguration();

        assertEquals(Map.of(), configuration.getProperties());
        assertEquals(Map.of(), configuration.getProviderProperties());
    }

    @Test
    void readsSavePasswordFlag() throws Exception {
        assertTrue(connection("data-sources-cases.json", "postgres-manual").isSavePassword());
        assertFalse(connection("data-sources-cases.json", "postgres-url").isSavePassword());
    }

    @Test
    void readsConnectionFolder() throws Exception {
        assertEquals("Clientes/ACME", connection("data-sources-cases.json", "postgres-manual").getFolder());
        assertNull(connection("data-sources-cases.json", "postgres-url").getFolder());
    }

    @Test
    void readsEachDataSourcesFileIndependently() throws Exception {
        DBeaverConnection fromCases = connection("data-sources-cases.json", "postgres-manual");
        DBeaverConnection fromRepeated = connection("data-sources-repeated.json", "postgres-manual");

        assertEquals("Manual Postgres", fromCases.getName());
        assertEquals("Same Id In Another File", fromRepeated.getName());
    }

    @Test
    void keepsLegacyConstructorWorking() {
        DBeaverConnectionConfiguration configuration = new DBeaverConnectionConfiguration("jdbc:postgresql://h/d", "dev", null);

        assertEquals("jdbc:postgresql://h/d", configuration.getUrl());
        assertEquals("dev", configuration.getType());
        assertNull(configuration.getHost());
        assertEquals(Map.of(), configuration.getProperties());
        assertEquals(Map.of(), configuration.getProviderProperties());
    }

    @Test
    void keepsLegacyConnectionConstructorWorking() {
        DBeaverConnectionConfiguration configuration = new DBeaverConnectionConfiguration("jdbc:postgresql://h/d", "dev", null);
        DBeaverConnection connection = new DBeaverConnection("postgresql", "postgres-jdbc", "Legacy", configuration);

        assertEquals("Legacy", connection.getName());
        assertFalse(connection.isSavePassword());
        assertNull(connection.getFolder());
    }

    private DBeaverConnection connection(String resource, String id) throws Exception {
        DBeaverDataSources dataSources = dataSource.getDataSources(new DBeaverDataSourceConfig(resourcePath(resource)));
        return dataSources.getConnections().get(id);
    }

    private Path resourcePath(String resource) throws URISyntaxException {
        return Path.of(Objects.requireNonNull(getClass().getResource("/" + resource)).toURI());
    }
}
