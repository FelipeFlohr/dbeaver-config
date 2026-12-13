package dev.felipeflohr.dbeaverconfig;

import dev.felipeflohr.dbeaverconfig.data.config.DBeaverInstallationConfig;
import dev.felipeflohr.dbeaverconfig.data.driver.DBeaverDrivers;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverConfigException;
import org.jspecify.annotations.NullMarked;

import java.nio.file.Path;
import java.util.Optional;

@NullMarked
public interface DBeaverInstallation {

    Optional<Path> findInstallation(DBeaverInstallationConfig config);

    Optional<Path> findInstallation();

    DBeaverDrivers getBuiltInDrivers(Path dbeaverHome) throws DBeaverConfigException;
}
