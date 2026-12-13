package dev.felipeflohr.dbeaverconfig.exception;

import lombok.Getter;
import org.jspecify.annotations.NullMarked;

import java.nio.file.Path;

@NullMarked
@Getter
public class DBeaverWorkspaceDoesNotExistException extends DBeaverConfigException {

    private final Path workspace;

    public DBeaverWorkspaceDoesNotExistException(Path workspace) {
        super("The DBeaver workspace does not exist at \"%s\"".formatted(workspace.toAbsolutePath()));
        this.workspace = workspace;
    }
}
