package dev.felipeflohr.dbeaverconfig.data.datasource;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DBeaverConnection {
    private String provider;
    private String driver;
    private String name;
    private DBeaverConnectionConfiguration configuration;
    @JsonProperty("save-password")
    private boolean savePassword;
    @Nullable
    private String folder;

    public DBeaverConnection(
            String provider,
            String driver,
            String name,
            DBeaverConnectionConfiguration configuration
    ) {
        this.provider = provider;
        this.driver = driver;
        this.name = name;
        this.configuration = configuration;
    }
}
