package dev.felipeflohr.dbeaverconfig;

import dev.felipeflohr.dbeaverconfig.data.config.DBeaverWorkspaceConfig;
import dev.felipeflohr.dbeaverconfig.data.workspace.DBeaverProject;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverConfigException;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverWorkspaceDoesNotExistException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DBeaverWorkspaceImplTest {

    @TempDir
    private Path workspace;

    private final DBeaverWorkspace dbeaverWorkspace = new DBeaverWorkspaceImpl();

    @Test
    void listsEveryProjectWithADbeaverFolderGeneralFirst() throws IOException, DBeaverConfigException {
        createProject("zeta");
        createProject("Clientes");
        createProject("General");
        Files.createDirectories(workspace.resolve(".metadata").resolve(".dbeaver"));
        Files.createDirectories(workspace.resolve("not-a-project"));

        List<DBeaverProject> projects = dbeaverWorkspace.getProjects(new DBeaverWorkspaceConfig(workspace));

        assertEquals(List.of("General", "Clientes", "zeta"), projects.stream().map(DBeaverProject::name).toList());
    }

    @Test
    void describesTheProjectFolders() throws IOException, DBeaverConfigException {
        Path dbeaverFolder = createProject("General");

        DBeaverProject project = dbeaverWorkspace.getProjects(new DBeaverWorkspaceConfig(workspace)).get(0);

        assertEquals(workspace.resolve("General"), project.projectPath());
        assertEquals(dbeaverFolder, project.dbeaverPath());
    }

    @Test
    void collectsMainAndExtraDataSourcesFilesInOrder() throws IOException, DBeaverConfigException {
        Path dbeaverFolder = createProject("General");
        Files.createFile(dbeaverFolder.resolve("data-sources-b.json"));
        Files.createFile(dbeaverFolder.resolve("data-sources.json"));
        Files.createFile(dbeaverFolder.resolve("data-sources-a.json"));
        Files.createFile(dbeaverFolder.resolve("project-settings.json"));

        DBeaverProject project = dbeaverWorkspace.getProjects(new DBeaverWorkspaceConfig(workspace)).get(0);

        assertEquals(
                List.of("data-sources.json", "data-sources-a.json", "data-sources-b.json"),
                project.dataSourcesFiles().stream().map(path -> path.getFileName().toString()).toList()
        );
    }

    @Test
    void projectWithCredentialsPointsToTheCredentialsFile() throws IOException, DBeaverConfigException {
        Path dbeaverFolder = createProject("General");
        Path credentials = Files.createFile(dbeaverFolder.resolve("credentials-config.json"));

        DBeaverProject project = dbeaverWorkspace.getProjects(new DBeaverWorkspaceConfig(workspace)).get(0);

        assertEquals(credentials, project.credentialsFile());
    }

    @Test
    void projectWithoutCredentialsHasNullCredentialsFile() throws IOException, DBeaverConfigException {
        createProject("General");

        assertNull(dbeaverWorkspace.getProjects(new DBeaverWorkspaceConfig(workspace)).get(0).credentialsFile());
    }

    @Test
    void projectWithoutDataSourcesHasEmptyList() throws IOException, DBeaverConfigException {
        createProject("General");

        assertTrue(dbeaverWorkspace.getProjects(new DBeaverWorkspaceConfig(workspace)).get(0).dataSourcesFiles().isEmpty());
    }

    @Test
    void throwsWhenWorkspaceDoesNotExist() {
        DBeaverWorkspaceConfig config = new DBeaverWorkspaceConfig(workspace.resolve("missing"));

        assertThrows(DBeaverWorkspaceDoesNotExistException.class, () -> dbeaverWorkspace.getProjects(config));
    }

    private Path createProject(String name) throws IOException {
        return Files.createDirectories(workspace.resolve(name).resolve(".dbeaver"));
    }
}
