package dev.felipeflohr.dbeaverconfig.data.datasource;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

@NullMarked
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DBeaverConnectionConfigurationSSHTunnelProperties {
    private String host;
    private int port;
    private String authType;
    @Nullable
    private String keyPath;
    @Nullable
    private String implementation;
    @JsonProperty("jumpServer.count")
    private int jumpServerCount;
    @Nullable
    private String localHost;
    @Nullable
    private Integer localPort;
    @Nullable
    private String remoteHost;
    @Nullable
    private Integer remotePort;
    private boolean shareTunnels;

    @JsonIgnore
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private boolean jumpServerCountDeclared;

    @JsonIgnore
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private final DBeaverSSHJumpServerSettings jumpServerSettings = new DBeaverSSHJumpServerSettings();

    public DBeaverConnectionConfigurationSSHTunnelProperties(
            String host,
            int port,
            String authType,
            @Nullable String keyPath,
            @Nullable String implementation,
            int jumpServerCount
    ) {
        this.host = host;
        this.port = port;
        this.authType = authType;
        this.keyPath = keyPath;
        this.implementation = implementation;
        setJumpServerCount(jumpServerCount);
    }

    @JsonProperty("jumpServer.count")
    public void setJumpServerCount(int jumpServerCount) {
        this.jumpServerCount = jumpServerCount;
        this.jumpServerCountDeclared = true;
    }

    @JsonIgnore
    public Optional<DBeaverSSHAuthType> getAuthTypeValue() {
        return DBeaverSSHAuthType.fromValue(authType);
    }

    @JsonIgnore
    public List<DBeaverSSHJumpServer> getJumpServers() {
        return jumpServerSettings.enabledJumpServers(jumpServerCountDeclared ? jumpServerCount : null).toList();
    }

    @JsonAnySetter
    void acceptJumpServerSetting(String key, @Nullable Object value) {
        jumpServerSettings.accept(key, value);
    }
}
