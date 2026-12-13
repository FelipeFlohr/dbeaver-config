package dev.felipeflohr.dbeaverconfig;

import dev.felipeflohr.dbeaverconfig.data.config.DBeaverDriverConfig;
import dev.felipeflohr.dbeaverconfig.data.driver.DBeaverDriverDefinition;
import dev.felipeflohr.dbeaverconfig.data.driver.DBeaverDrivers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DBeaverDriversMergeTest {

    @TempDir
    private Path root;

    @Test
    void mergeKeepsBuiltInClassAndTakesJarsFromDriversXml() throws Exception {
        DBeaverDrivers merged = builtIns().mergedWith(driversXml("""
                <drivers>
                    <provider id="postgresql">
                        <driver id="postgres-jdbc">
                            <library type="jar" path="maven:/org.postgresql:postgresql:RELEASE">
                                <file id="org.postgresql:postgresql" path="${drivers_home}/postgresql-42.7.4.jar"/>
                            </library>
                        </driver>
                    </provider>
                </drivers>
                """));

        DBeaverDriverDefinition postgres = merged.findProvider("postgresql").orElseThrow().findDriver("postgres-jdbc").orElseThrow();
        assertEquals("org.postgresql.Driver", postgres.getDriverClassName());
        assertEquals("jdbc:postgresql://{host}[:{port}]/[{database}]", postgres.getSampleUrl());
        assertEquals(List.of(root.resolve("drivers").resolve("postgresql-42.7.4.jar")), postgres.getResolvedJarPaths());
    }

    @Test
    void driversXmlFieldsWinWhenPresent() throws Exception {
        DBeaverDrivers merged = builtIns().mergedWith(driversXml("""
                <drivers>
                    <provider id="postgresql">
                        <driver id="postgres-jdbc" name="My PostgreSQL" class="com.example.PatchedDriver" port="6432" custom="true"/>
                    </provider>
                </drivers>
                """));

        DBeaverDriverDefinition postgres = merged.findProvider("postgresql").orElseThrow().findDriver("postgres-jdbc").orElseThrow();
        assertEquals("My PostgreSQL", postgres.getName());
        assertEquals("com.example.PatchedDriver", postgres.getDriverClassName());
        assertEquals("6432", postgres.getPort());
        assertEquals("postgres", postgres.getDefaultDatabase());
        assertTrue(postgres.isCustom());
    }

    @Test
    void keepsDriversAndProvidersThatExistOnlyOnOneSide() throws Exception {
        DBeaverDrivers merged = builtIns().mergedWith(driversXml("""
                <drivers>
                    <provider id="custom-provider">
                        <driver id="custom-driver" class="com.example.CustomDriver" custom="true"/>
                    </provider>
                </drivers>
                """));

        assertTrue(merged.findProvider("postgresql").orElseThrow().findDriver("postgresql").isPresent());
        assertEquals(
                "com.example.CustomDriver",
                merged.findProvider("custom-provider").orElseThrow().findDriver("custom-driver").orElseThrow().getDriverClassName()
        );
    }

    @Test
    void mergeDoesNotChangeEitherSide() throws Exception {
        DBeaverDrivers builtIns = builtIns();
        DBeaverDrivers overrides = driversXml("""
                <drivers>
                    <provider id="postgresql">
                        <driver id="postgres-jdbc" class="com.example.PatchedDriver"/>
                    </provider>
                </drivers>
                """);

        builtIns.mergedWith(overrides);

        assertEquals("org.postgresql.Driver", builtIns.findProvider("postgresql").orElseThrow()
                .findDriver("postgres-jdbc").orElseThrow().getDriverClassName());
        assertEquals("com.example.PatchedDriver", overrides.findProvider("postgresql").orElseThrow()
                .findDriver("postgres-jdbc").orElseThrow().getDriverClassName());
    }

    private DBeaverDrivers builtIns() throws Exception {
        Path plugins = root.resolve("dbeaver").resolve("plugins");
        PluginJars.packFixture(plugins, "org.jkiss.dbeaver.ext.postgresql");
        return new BuiltInDriversReader().read(plugins);
    }

    private DBeaverDrivers driversXml(String content) throws Exception {
        Path file = Files.writeString(root.resolve("drivers.xml"), content);
        return new DBeaverDriverImpl().getDrivers(new DBeaverDriverConfig(file, root.resolve("drivers")));
    }
}
