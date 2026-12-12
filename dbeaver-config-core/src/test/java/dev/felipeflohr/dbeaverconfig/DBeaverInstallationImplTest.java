package dev.felipeflohr.dbeaverconfig;

import dev.felipeflohr.dbeaverconfig.data.config.DBeaverInstallationConfig;
import dev.felipeflohr.dbeaverconfig.data.driver.DBeaverDriverDefinition;
import dev.felipeflohr.dbeaverconfig.data.driver.DBeaverDrivers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DBeaverInstallationImplTest {

    private static final List<String> FIXTURE_PLUGINS = List.of(
            "org.jkiss.dbeaver.ext.postgresql",
            "org.jkiss.dbeaver.ext.oracle",
            "org.jkiss.dbeaver.ext.firebird",
            "org.jkiss.dbeaver.ext.mysql",
            "org.jkiss.dbeaver.ext.generic"
    );

    @TempDir
    private Path root;

    private final DBeaverInstallation installation = new DBeaverInstallationImpl();

    @Test
    void findsTheFirstCandidateThatContainsDbeaverPlugins() throws Exception {
        Path empty = Files.createDirectories(root.resolve("empty").resolve("plugins"));
        Path valid = createInstallation(root.resolve("valid"));
        Path alsoValid = createInstallation(root.resolve("also-valid"));

        Optional<Path> found = installation.findInstallation(new DBeaverInstallationConfig(List.of(
                root.resolve("missing"),
                empty.getParent(),
                valid,
                alsoValid
        )));

        assertEquals(Optional.of(valid), found);
    }

    @Test
    void returnsEmptyWhenNoCandidateIsAnInstallation() throws Exception {
        Files.createDirectories(root.resolve("other").resolve("plugins").resolve("org.eclipse.core_1.0.jar"));

        assertEquals(Optional.empty(), installation.findInstallation(new DBeaverInstallationConfig(List.of(
                root.resolve("missing"),
                root.resolve("other")
        ))));
    }

    @Test
    void explicitHomeIsTheOnlyCandidate() throws Exception {
        Path home = createInstallation(root.resolve("custom"));

        DBeaverInstallationConfig config = DBeaverInstallationConfig.of(home);

        assertEquals(List.of(home), config.getCandidates());
        assertEquals(Optional.of(home), installation.findInstallation(config));
    }

    @Test
    void readsBuiltInDriversFromPluginJars() throws Exception {
        Path home = root.resolve("dbeaver");
        for (String plugin : FIXTURE_PLUGINS) {
            PluginJars.packFixture(home.resolve("plugins"), plugin);
        }

        DBeaverDrivers drivers = installation.getBuiltInDrivers(home);

        DBeaverDriverDefinition postgres = driver(drivers, "postgresql", "postgres-jdbc");
        assertEquals("org.postgresql.Driver", postgres.getDriverClassName());
        assertEquals("jdbc:postgresql://{host}[:{port}]/[{database}]", postgres.getSampleUrl());
        assertEquals("5432", postgres.getPort());
        assertEquals("postgres", postgres.getDefaultDatabase());
        assertEquals("postgres", postgres.getDefaultUser());
        assertEquals("PostgreSQL", postgres.getName());
        assertEquals("oracle.jdbc.OracleDriver", driver(drivers, "oracle", "oracle_thin").getDriverClassName());
        DBeaverDriverDefinition firebird = driver(drivers, "jaybird", "jaybird");
        assertEquals("org.firebirdsql.jdbc.FBDriver", firebird.getDriverClassName());
        assertEquals("jdbc:firebirdsql://{host}:{port}/{file}", firebird.getSampleUrl());
        assertEquals("3050", firebird.getPort());
        assertEquals("com.mysql.cj.jdbc.Driver", driver(drivers, "mysql", "mysql8").getDriverClassName());
        assertTrue(postgres.getLibraries().isEmpty());
    }

    @Test
    void readsUnpackedPluginFolders() throws Exception {
        Path home = root.resolve("dbeaver");
        PluginJars.unpacked(home.resolve("plugins"), "org.jkiss.dbeaver.ext.sample", """
                <plugin>
                    <extension point="org.jkiss.dbeaver.dataSourceProvider">
                        <datasource id="sample">
                            <drivers>
                                <driver id="sample-jdbc" label="Sample" class="com.example.Driver" sampleURL="jdbc:sample://{host}"/>
                            </drivers>
                        </datasource>
                    </extension>
                </plugin>
                """);

        assertEquals("com.example.Driver", driver(installation.getBuiltInDrivers(home), "sample", "sample-jdbc").getDriverClassName());
    }

    @Test
    void installationWithoutPluginsFolderHasNoBuiltInDrivers() throws Exception {
        assertTrue(installation.getBuiltInDrivers(root.resolve("nothing")).isEmpty());
    }

    private static DBeaverDriverDefinition driver(DBeaverDrivers drivers, String provider, String driver) {
        return drivers.findProvider(provider).orElseThrow().findDriver(driver).orElseThrow();
    }

    private static Path createInstallation(Path home) throws Exception {
        Files.createDirectories(home.resolve("plugins"));
        Files.createFile(home.resolve("plugins").resolve("org.jkiss.dbeaver.model_2.0.52.202611300918.jar"));
        return home;
    }
}
