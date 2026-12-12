package dev.felipeflohr.dbeaverconfig.data.auth;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record DBeaverAuthJumpServer(
        @Nullable String password
) {

    @Override
    public String toString() {
        return "DBeaverAuthJumpServer[password=" + (password == null ? "null" : "****") + "]";
    }
}
