package dev.felipeflohr.dbeaverconfig.data.workspace;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.nio.file.Path;
import java.util.List;

@NullMarked
public record DBeaverProject(
        String name,
        Path projectPath,
        Path dbeaverPath,
        List<Path> dataSourcesFiles,
        @Nullable Path credentialsFile
) {

    public DBeaverProject {
        dataSourcesFiles = List.copyOf(dataSourcesFiles);
    }
}
