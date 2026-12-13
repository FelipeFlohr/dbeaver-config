package dev.felipeflohr.dbeaverconfig.data.driver;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@NullMarked
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DBeaverDriverDefinition {
    private String id;

    @Nullable
    private String name;

    @Nullable
    private String driverClassName;

    @Nullable
    private String sampleUrl;

    @Nullable
    private String port;

    @Nullable
    private String defaultDatabase;

    @Nullable
    private String defaultUser;

    @Nullable
    private String description;

    private boolean custom;
    private List<DBeaverDriverLibrary> libraries = new ArrayList<>();

    public DBeaverDriverDefinition copy() {
        return new DBeaverDriverDefinition(
                id,
                name,
                driverClassName,
                sampleUrl,
                port,
                defaultDatabase,
                defaultUser,
                description,
                custom,
                new ArrayList<>(libraries)
        );
    }

    public DBeaverDriverDefinition overriddenBy(DBeaverDriverDefinition override) {
        return new DBeaverDriverDefinition(
                id,
                firstNonNull(override.name, name),
                firstNonNull(override.driverClassName, driverClassName),
                firstNonNull(override.sampleUrl, sampleUrl),
                firstNonNull(override.port, port),
                firstNonNull(override.defaultDatabase, defaultDatabase),
                firstNonNull(override.defaultUser, defaultUser),
                firstNonNull(override.description, description),
                custom || override.custom,
                new ArrayList<>(override.libraries.isEmpty() ? libraries : override.libraries)
        );
    }

    public List<Path> getResolvedJarPaths() {
        return libraries.stream()
                .filter(DBeaverDriverLibrary::isJar)
                .flatMap(library -> library.getFiles().stream())
                .map(DBeaverDriverFile::getPath)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    public List<String> getUnresolvedJarRawPaths() {
        return libraries.stream()
                .filter(DBeaverDriverLibrary::isJar)
                .flatMap(library -> library.getFiles().stream())
                .filter(file -> file.getPath() == null)
                .map(DBeaverDriverFile::getRawPath)
                .distinct()
                .toList();
    }

    private static @Nullable String firstNonNull(@Nullable String preferred, @Nullable String fallback) {
        return preferred != null ? preferred : fallback;
    }
}
