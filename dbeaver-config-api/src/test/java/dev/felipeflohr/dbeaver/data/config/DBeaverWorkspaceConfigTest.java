package dev.felipeflohr.dbeaver.data.config;

import dev.felipeflohr.dbeaverconfig.data.config.DBeaverWorkspaceConfig;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverDataDirectoryUnavailableException;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.ClearEnvironmentVariable;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.junitpioneer.jupiter.SetSystemProperty;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DBeaverWorkspaceConfigTest {

    @Test
    @SetSystemProperty(key = "os.name", value = "Windows 11")
    @ClearEnvironmentVariable(key = "APPDATA")
    void throwsClearErrorWhenAppDataIsMissingOnWindows() {
        assertThrows(DBeaverDataDirectoryUnavailableException.class, DBeaverWorkspaceConfig::ofDefault);
    }

    @Test
    @SetSystemProperty(key = "os.name", value = "Windows 11")
    @SetEnvironmentVariable(key = "APPDATA", value = "target/appdata")
    void defaultWorkspaceIsWorkspace6UnderTheDataDirectory() {
        assertEquals(Path.of("target/appdata", "DBeaverData", "workspace6"), DBeaverWorkspaceConfig.ofDefault().getWorkspacePath());
    }
}
