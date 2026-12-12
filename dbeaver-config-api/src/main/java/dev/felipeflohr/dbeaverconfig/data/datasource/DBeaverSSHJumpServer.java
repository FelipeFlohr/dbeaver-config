package dev.felipeflohr.dbeaverconfig.data.datasource;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

@NullMarked
public record DBeaverSSHJumpServer(
        int index,
        String host,
        int port,
        @Nullable String user,
        String authType,
        @Nullable String keyPath
) {

    public Optional<DBeaverSSHAuthType> authTypeValue() {
        return DBeaverSSHAuthType.fromValue(authType);
    }
}
