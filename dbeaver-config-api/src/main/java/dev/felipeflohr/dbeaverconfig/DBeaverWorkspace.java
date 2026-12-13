package dev.felipeflohr.dbeaverconfig;

import dev.felipeflohr.dbeaverconfig.data.config.DBeaverWorkspaceConfig;
import dev.felipeflohr.dbeaverconfig.data.workspace.DBeaverProject;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverConfigException;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public interface DBeaverWorkspace {

    List<DBeaverProject> getProjects(DBeaverWorkspaceConfig config) throws DBeaverConfigException;

    List<DBeaverProject> getProjects() throws DBeaverConfigException;
}
