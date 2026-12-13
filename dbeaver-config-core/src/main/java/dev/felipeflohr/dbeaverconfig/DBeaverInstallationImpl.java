package dev.felipeflohr.dbeaverconfig;

import dev.felipeflohr.dbeaverconfig.data.config.DBeaverInstallationConfig;
import dev.felipeflohr.dbeaverconfig.data.driver.DBeaverDrivers;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverConfigException;
import org.jspecify.annotations.NullMarked;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

@NullMarked
public class DBeaverInstallationImpl implements DBeaverInstallation {

    private static final String PLUGINS_FOLDER = "plugins";
    private static final String DBEAVER_PLUGIN_PREFIX = "org.jkiss.dbeaver.";
    private static final String JAR_SUFFIX = ".jar";

    private final BuiltInDriversReader builtInDriversReader = new BuiltInDriversReader();

    @Override
    public Optional<Path> findInstallation(DBeaverInstallationConfig config) {
        return config.getCandidates().stream()
                .filter(DBeaverInstallationImpl::hasDbeaverPlugins)
                .findFirst();
    }

    @Override
    public Optional<Path> findInstallation() {
        return findInstallation(DBeaverInstallationConfig.ofDefault());
    }

    @Override
    public DBeaverDrivers getBuiltInDrivers(Path dbeaverHome) throws DBeaverConfigException {
        return builtInDriversReader.read(dbeaverHome.resolve(PLUGINS_FOLDER));
    }

    private static boolean hasDbeaverPlugins(Path candidate) {
        Path plugins = candidate.resolve(PLUGINS_FOLDER);
        if (!Files.isDirectory(plugins)) {
            return false;
        }
        try (Stream<Path> children = Files.list(plugins)) {
            return children.anyMatch(DBeaverInstallationImpl::isDbeaverPluginJar);
        } catch (IOException e) {
            return false;
        }
    }

    private static boolean isDbeaverPluginJar(Path plugin) {
        String name = String.valueOf(plugin.getFileName());
        return name.startsWith(DBEAVER_PLUGIN_PREFIX) && name.endsWith(JAR_SUFFIX) && Files.isRegularFile(plugin);
    }
}
