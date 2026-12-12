package dev.felipeflohr.dbeaverconfig.data.auth;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@NullMarked
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DBeaverAuthSSHTunnel {
    private static final Pattern JUMP_SERVER_PASSWORD = Pattern.compile("jumpServer(\\d+)\\.password");

    private String user;
    @Nullable
    @ToString.Exclude
    private String password;

    @JsonIgnore
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @ToString.Exclude
    private final Map<Integer, DBeaverAuthJumpServer> jumpServerCredentials = new TreeMap<>();

    public DBeaverAuthSSHTunnel(
            String user,
            @Nullable String password
    ) {
        this.user = user;
        this.password = password;
    }

    @JsonIgnore
    public Map<Integer, DBeaverAuthJumpServer> getJumpServerCredentials() {
        return Map.copyOf(jumpServerCredentials);
    }

    @JsonAnySetter
    void acceptSecureProperty(String key, @Nullable Object value) {
        Matcher matcher = JUMP_SERVER_PASSWORD.matcher(key);
        if (matcher.matches() && value != null) {
            jumpServerCredentials.put(Integer.parseInt(matcher.group(1)), new DBeaverAuthJumpServer(String.valueOf(value)));
        }
    }
}
