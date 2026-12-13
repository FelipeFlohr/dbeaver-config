package dev.felipeflohr.dbeaverconfig;

import dev.felipeflohr.dbeaverconfig.data.driver.DBeaverDriverDefinition;
import dev.felipeflohr.dbeaverconfig.data.driver.DBeaverDrivers;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverConfigException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BuiltInDriversReaderTest {

    @TempDir
    private Path plugins;

    @TempDir
    private Path outside;

    private final BuiltInDriversReader reader = new BuiltInDriversReader();

    @Test
    void referenceDriverWithoutClassDoesNotOverwriteTheDefinition() throws Exception {
        PluginJars.pack(plugins, "org.jkiss.dbeaver.ext.legacy", """
                <plugin>
                    <extension point="org.jkiss.dbeaver.dataSourceProvider">
                        <datasource id="mysql">
                            <drivers>
                                <driver id="mysql3" label="MySQL 3" class="com.mysql.jdbc.Driver" defaultPort="3306"/>
                            </drivers>
                        </datasource>
                    </extension>
                </plugin>
                """);
        PluginJars.packFixture(plugins, "org.jkiss.dbeaver.ext.mysql");

        DBeaverDriverDefinition mysql3 = mysql3(reader.read(plugins));

        assertEquals("com.mysql.jdbc.Driver", mysql3.getDriverClassName());
        assertEquals("MySQL 3", mysql3.getName());
        assertEquals("3306", mysql3.getPort());
    }

    @Test
    void fullDefinitionReplacesAnEarlierReference() throws Exception {
        PluginJars.packFixture(plugins, "org.jkiss.dbeaver.ext.mysql");
        PluginJars.pack(plugins, "org.jkiss.dbeaver.ext.zz-legacy", """
                <plugin>
                    <extension point="org.jkiss.dbeaver.dataSourceProvider">
                        <datasource id="mysql">
                            <drivers>
                                <driver id="mysql3" label="MySQL 3" class="com.mysql.jdbc.Driver"/>
                            </drivers>
                        </datasource>
                    </extension>
                </plugin>
                """);

        assertEquals("com.mysql.jdbc.Driver", mysql3(reader.read(plugins)).getDriverClassName());
    }

    @Test
    void referenceThatNeverGetsADefinitionIsLeftOut() throws Exception {
        PluginJars.pack(plugins, "org.jkiss.dbeaver.ext.legacy", """
                <plugin>
                    <extension point="org.jkiss.dbeaver.dataSourceProvider">
                        <datasource id="legacy">
                            <drivers>
                                <driver id="legacy-stub"/>
                            </drivers>
                        </datasource>
                        <datasource id="mixed">
                            <drivers>
                                <driver id="mixed-stub"/>
                                <driver id="mixed-full" class="com.example.Driver"/>
                            </drivers>
                        </datasource>
                    </extension>
                </plugin>
                """);

        DBeaverDrivers drivers = reader.read(plugins);

        assertFalse(drivers.getProviders().containsKey("legacy"));
        assertEquals(Set.of("mixed-full"), drivers.getProviders().get("mixed").getDrivers().keySet());
    }

    @Test
    void ignoresPluginsThatAreNotDatabaseExtensions() throws Exception {
        PluginJars.pack(plugins, "org.jkiss.dbeaver.model", """
                <plugin>
                    <extension point="org.jkiss.dbeaver.dataSourceProvider">
                        <datasource id="ignored">
                            <drivers>
                                <driver id="ignored" class="com.example.Ignored"/>
                            </drivers>
                        </datasource>
                    </extension>
                </plugin>
                """);

        assertEquals(new DBeaverDrivers(), reader.read(plugins));
    }

    @Test
    void xxeIsDisabledInPluginXml() throws Exception {
        Path secret = Files.writeString(outside.resolve("secret.txt"), "top-secret");
        PluginJars.pack(plugins, "org.jkiss.dbeaver.ext.evil", """
                <?xml version="1.0"?>
                <!DOCTYPE plugin [<!ENTITY xxe SYSTEM "%s">]>
                <plugin>
                    <extension point="org.jkiss.dbeaver.dataSourceProvider">
                        <datasource id="evil">
                            <drivers>
                                <driver id="evil" class="&xxe;"/>
                            </drivers>
                        </datasource>
                    </extension>
                </plugin>
                """.formatted(secret.toUri()));

        assertThrows(DBeaverConfigException.class, () -> reader.read(plugins));
    }

    private static DBeaverDriverDefinition mysql3(DBeaverDrivers drivers) {
        return drivers.findProvider("mysql").orElseThrow().findDriver("mysql3").orElseThrow();
    }
}
