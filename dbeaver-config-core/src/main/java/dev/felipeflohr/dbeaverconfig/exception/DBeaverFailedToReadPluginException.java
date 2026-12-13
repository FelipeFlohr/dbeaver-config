package dev.felipeflohr.dbeaverconfig.exception;

import lombok.Getter;
import org.jspecify.annotations.NullMarked;

import java.nio.file.Path;

@NullMarked
@Getter
public class DBeaverFailedToReadPluginException extends DBeaverConfigException {

    private final Path plugin;

    public DBeaverFailedToReadPluginException(Path plugin, Throwable cause) {
        super("Failed to read the DBeaver plugin \"%s\": %s".formatted(plugin.toAbsolutePath(), cause.getMessage()), cause);
        this.plugin = plugin;
    }
}
