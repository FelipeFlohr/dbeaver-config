package dev.felipeflohr.dbeaverconfig.data.config;

import dev.felipeflohr.dbeaverconfig.exception.DBeaverDataDirectoryUnavailableException;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

class DBeaverDirectoryProvider {
    private static final String DBEAVER_DATA_DIRECTORY_NAME = "DBeaverData";
    private static final String WORKSPACE_DIRECTORY_NAME = "workspace6";
    private static final String DRIVERS_DIRECTORY_NAME = "drivers";
    private static final String DRIVERS_FILE_NAME = "drivers.xml";
    private static final String APPDATA_VARIABLE = "APPDATA";
    private static final String DBEAVER_INSTALLATION_DIRECTORY_NAME = "DBeaver";
    private static final List<String> WINDOWS_INSTALLATION_VARIABLES = List.of("LOCALAPPDATA", "ProgramFiles", "ProgramFiles(x86)");

    private DBeaverDirectoryProvider() {}

    static Path getDefaultDBeaverDataDirectory() {
        Path base = switch (OSProvider.getOS()) {
            case WINDOWS -> windowsAppData();
            case MAC -> Path.of(System.getProperty("user.home"), "Library");
            case LINUX -> Path.of(System.getProperty("user.home"), ".local", "share");
        };
        return base.resolve(DBEAVER_DATA_DIRECTORY_NAME);
    }

    static Path getDefaultWorkspaceDirectory() {
        return getDefaultDBeaverDataDirectory().resolve(WORKSPACE_DIRECTORY_NAME);
    }

    static Path getDefaultDBeaverDirectory() {
        return getDefaultDBeaverDataDirectory()
                .resolve(Path.of(WORKSPACE_DIRECTORY_NAME, "General", ".dbeaver"));
    }

    static Path getDefaultDriversFilePath() {
        return getDefaultDBeaverDataDirectory()
                .resolve(Path.of(WORKSPACE_DIRECTORY_NAME, ".metadata", ".config", DRIVERS_FILE_NAME));
    }

    static Path getDefaultDriversHomeDirectory() {
        return getDefaultDBeaverDataDirectory().resolve(DRIVERS_DIRECTORY_NAME);
    }

    static List<Path> getDefaultInstallationCandidates() {
        return switch (OSProvider.getOS()) {
            case WINDOWS -> windowsInstallationCandidates();
            case MAC -> List.of(
                    Path.of("/Applications/DBeaver.app/Contents/Eclipse"),
                    Path.of(System.getProperty("user.home"), "Applications", "DBeaver.app", "Contents", "Eclipse")
            );
            case LINUX -> List.of(
                    Path.of("/usr/share/dbeaver-ce"),
                    Path.of("/usr/share/dbeaver"),
                    Path.of("/opt/dbeaver"),
                    Path.of("/opt/dbeaver-ce"),
                    Path.of("/snap/dbeaver-ce/current/usr/share/dbeaver-ce"),
                    Path.of("/var/lib/flatpak/app/io.dbeaver.DBeaverCommunity/current/active/files/dbeaver"),
                    Path.of(System.getProperty("user.home"), ".local/share/flatpak/app/io.dbeaver.DBeaverCommunity/current/active/files/dbeaver")
            );
        };
    }

    private static List<Path> windowsInstallationCandidates() {
        return WINDOWS_INSTALLATION_VARIABLES.stream()
                .map(System::getenv)
                .filter(Objects::nonNull)
                .map(base -> Path.of(base, DBEAVER_INSTALLATION_DIRECTORY_NAME))
                .toList();
    }

    private static Path windowsAppData() {
        String appData = System.getenv(APPDATA_VARIABLE);
        if (appData == null) {
            throw new DBeaverDataDirectoryUnavailableException(APPDATA_VARIABLE);
        }
        return Path.of(appData);
    }
}
