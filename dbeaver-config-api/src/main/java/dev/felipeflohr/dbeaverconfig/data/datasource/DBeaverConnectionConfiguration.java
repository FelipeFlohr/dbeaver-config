package dev.felipeflohr.dbeaverconfig.data.datasource;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Map;

@NullMarked
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DBeaverConnectionConfiguration {
    private String url;
    @Nullable
    private String type;
    @Nullable
    private DBeaverConnectionConfigurationHandlers handlers;
    @Nullable
    private String host;
    @Nullable
    private String port;
    @Nullable
    private String database;
    @Nullable
    private String server;
    @Nullable
    private String configurationType;
    @Nullable
    @JsonProperty("auth-model")
    private String authModel;
    @JsonSetter(nulls = Nulls.AS_EMPTY)
    private Map<String, String> properties = Map.of();
    @JsonProperty("provider-properties")
    @JsonSetter(nulls = Nulls.AS_EMPTY)
    private Map<String, String> providerProperties = Map.of();

    public DBeaverConnectionConfiguration(
            String url,
            @Nullable String type,
            @Nullable DBeaverConnectionConfigurationHandlers handlers
    ) {
        this.url = url;
        this.type = type;
        this.handlers = handlers;
    }
}
