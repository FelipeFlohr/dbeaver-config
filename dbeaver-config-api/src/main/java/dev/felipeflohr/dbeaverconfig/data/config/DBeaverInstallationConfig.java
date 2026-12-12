package dev.felipeflohr.dbeaverconfig.data.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.jspecify.annotations.NullMarked;

import java.nio.file.Path;
import java.util.List;

@NullMarked
@Data
@AllArgsConstructor
public class DBeaverInstallationConfig {

    private List<Path> candidates;

    public static DBeaverInstallationConfig ofDefault() {
        return new DBeaverInstallationConfig(DBeaverDirectoryProvider.getDefaultInstallationCandidates());
    }

    public static DBeaverInstallationConfig of(Path explicitHome) {
        return new DBeaverInstallationConfig(List.of(explicitHome));
    }
}
