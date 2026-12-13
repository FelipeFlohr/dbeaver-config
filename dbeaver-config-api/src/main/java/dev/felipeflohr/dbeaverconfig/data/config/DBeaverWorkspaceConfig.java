package dev.felipeflohr.dbeaverconfig.data.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.jspecify.annotations.NullMarked;

import java.nio.file.Path;

@NullMarked
@Data
@AllArgsConstructor
public class DBeaverWorkspaceConfig {

    private Path workspacePath;

    public static DBeaverWorkspaceConfig ofDefault() {
        return new DBeaverWorkspaceConfig(DBeaverDirectoryProvider.getDefaultWorkspaceDirectory());
    }
}
