package dev.felipeflohr.dbeaverconfig;

import dev.felipeflohr.dbeaverconfig.data.config.DBeaverWorkspaceConfig;
import dev.felipeflohr.dbeaverconfig.data.workspace.DBeaverProject;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverConfigException;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverFailedToReadWorkspaceException;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverWorkspaceDoesNotExistException;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

@NullMarked
public class DBeaverWorkspaceImpl implements DBeaverWorkspace {

    private static final String DBEAVER_FOLDER = ".dbeaver";
    private static final String METADATA_FOLDER = ".metadata";
    private static final String GENERAL_PROJECT = "General";
    private static final String MAIN_DATA_SOURCES_FILE = "data-sources.json";
    private static final String EXTRA_DATA_SOURCES_PREFIX = "data-sources-";
    private static final String JSON_EXTENSION = ".json";
    private static final String CREDENTIALS_FILE = "credentials-config.json";
    private static final Comparator<DBeaverProject> GENERAL_FIRST = Comparator
            .comparing((DBeaverProject project) -> !GENERAL_PROJECT.equals(project.name()))
            .thenComparing(DBeaverProject::name, String.CASE_INSENSITIVE_ORDER);

    @Override
    public List<DBeaverProject> getProjects(DBeaverWorkspaceConfig config) throws DBeaverConfigException {
        Path workspace = config.getWorkspacePath();
        if (!Files.isDirectory(workspace)) {
            throw new DBeaverWorkspaceDoesNotExistException(workspace);
        }
        try {
            return listChildren(workspace, DBeaverWorkspaceImpl::isProject).stream()
                    .map(DBeaverWorkspaceImpl::toProject)
                    .sorted(GENERAL_FIRST)
                    .toList();
        } catch (UncheckedIOException e) {
            throw new DBeaverFailedToReadWorkspaceException(workspace, e.getCause());
        }
    }

    @Override
    public List<DBeaverProject> getProjects() throws DBeaverConfigException {
        return getProjects(DBeaverWorkspaceConfig.ofDefault());
    }

    private static boolean isProject(Path folder) {
        return !METADATA_FOLDER.equals(fileName(folder)) && Files.isDirectory(folder.resolve(DBEAVER_FOLDER));
    }

    private static DBeaverProject toProject(Path projectFolder) {
        Path dbeaverFolder = projectFolder.resolve(DBEAVER_FOLDER);
        return new DBeaverProject(
                fileName(projectFolder),
                projectFolder,
                dbeaverFolder,
                dataSourcesFiles(dbeaverFolder),
                credentialsFile(dbeaverFolder)
        );
    }

    private static List<Path> dataSourcesFiles(Path dbeaverFolder) {
        Path mainFile = dbeaverFolder.resolve(MAIN_DATA_SOURCES_FILE);
        List<Path> extraFiles = listChildren(dbeaverFolder, DBeaverWorkspaceImpl::isExtraDataSourcesFile).stream()
                .sorted(Comparator.comparing(DBeaverWorkspaceImpl::fileName))
                .toList();
        return Files.isRegularFile(mainFile)
                ? Stream.concat(Stream.of(mainFile), extraFiles.stream()).toList()
                : extraFiles;
    }

    private static boolean isExtraDataSourcesFile(Path file) {
        String name = fileName(file);
        return Files.isRegularFile(file) && name.startsWith(EXTRA_DATA_SOURCES_PREFIX) && name.endsWith(JSON_EXTENSION);
    }

    private static @Nullable Path credentialsFile(Path dbeaverFolder) {
        Path credentials = dbeaverFolder.resolve(CREDENTIALS_FILE);
        return Files.isRegularFile(credentials) ? credentials : null;
    }

    private static List<Path> listChildren(Path folder, Predicate<Path> filter) {
        try (Stream<Path> children = Files.list(folder)) {
            return children.filter(filter).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String fileName(Path path) {
        return String.valueOf(path.getFileName());
    }
}
