package dev.felipeflohr.dbeaverconfig.exception;

import lombok.Getter;
import org.jspecify.annotations.NullMarked;

import java.nio.file.Path;

@NullMarked
@Getter
public class DBeaverFailedToReadWorkspaceException extends DBeaverConfigException {

    private final Path workspace;

    public DBeaverFailedToReadWorkspaceException(Path workspace, Throwable cause) {
        super("Failed to read the DBeaver workspace at \"%s\"".formatted(workspace.toAbsolutePath()), cause);
        this.workspace = workspace;
    }
}
