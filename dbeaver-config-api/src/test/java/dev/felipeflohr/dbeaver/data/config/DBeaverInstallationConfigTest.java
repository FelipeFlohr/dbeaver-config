package dev.felipeflohr.dbeaver.data.config;

import dev.felipeflohr.dbeaverconfig.data.config.DBeaverInstallationConfig;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.ClearEnvironmentVariable;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.junitpioneer.jupiter.SetSystemProperty;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DBeaverInstallationConfigTest {

    @Test
    @SetSystemProperty(key = "os.name", value = "Windows 11")
    @SetEnvironmentVariable(key = "LOCALAPPDATA", value = "C:/Users/me/AppData/Local")
    @SetEnvironmentVariable(key = "ProgramFiles", value = "C:/Program Files")
    @SetEnvironmentVariable(key = "ProgramFiles(x86)", value = "C:/Program Files (x86)")
    void windowsCandidatesFollowTheDocumentedOrder() {
        assertEquals(List.of(
                Path.of("C:/Users/me/AppData/Local", "DBeaver"),
                Path.of("C:/Program Files", "DBeaver"),
                Path.of("C:/Program Files (x86)", "DBeaver")
        ), DBeaverInstallationConfig.ofDefault().getCandidates());
    }

    @Test
    @SetSystemProperty(key = "os.name", value = "Windows 11")
    @SetEnvironmentVariable(key = "ProgramFiles", value = "C:/Program Files")
    @ClearEnvironmentVariable(key = "LOCALAPPDATA")
    @ClearEnvironmentVariable(key = "ProgramFiles(x86)")
    void windowsSkipsCandidatesWhoseVariableIsMissing() {
        assertEquals(List.of(Path.of("C:/Program Files", "DBeaver")), DBeaverInstallationConfig.ofDefault().getCandidates());
    }

    @Test
    @SetSystemProperty(key = "os.name", value = "Mac OS X")
    @SetSystemProperty(key = "user.home", value = "/Users/me")
    void macCandidatesFollowTheDocumentedOrder() {
        assertEquals(List.of(
                Path.of("/Applications/DBeaver.app/Contents/Eclipse"),
                Path.of("/Users/me", "Applications", "DBeaver.app", "Contents", "Eclipse")
        ), DBeaverInstallationConfig.ofDefault().getCandidates());
    }

    @Test
    @SetSystemProperty(key = "os.name", value = "Linux")
    @SetSystemProperty(key = "user.home", value = "/home/me")
    void linuxCandidatesFollowTheDocumentedOrder() {
        assertEquals(List.of(
                Path.of("/usr/share/dbeaver-ce"),
                Path.of("/usr/share/dbeaver"),
                Path.of("/opt/dbeaver"),
                Path.of("/opt/dbeaver-ce"),
                Path.of("/snap/dbeaver-ce/current/usr/share/dbeaver-ce"),
                Path.of("/var/lib/flatpak/app/io.dbeaver.DBeaverCommunity/current/active/files/dbeaver"),
                Path.of("/home/me", ".local/share/flatpak/app/io.dbeaver.DBeaverCommunity/current/active/files/dbeaver")
        ), DBeaverInstallationConfig.ofDefault().getCandidates());
    }
}
