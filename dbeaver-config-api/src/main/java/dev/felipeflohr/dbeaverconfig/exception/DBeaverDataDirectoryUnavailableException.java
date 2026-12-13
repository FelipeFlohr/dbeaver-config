package dev.felipeflohr.dbeaverconfig.exception;

import org.jspecify.annotations.NullMarked;

@NullMarked
public class DBeaverDataDirectoryUnavailableException extends IllegalStateException {

    public DBeaverDataDirectoryUnavailableException(String environmentVariable) {
        super("Cannot locate the DBeaver data directory: the environment variable %s is not set".formatted(environmentVariable));
    }
}
