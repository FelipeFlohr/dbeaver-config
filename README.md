# dbeaver-config

A small Java library that reads DBeaver's local configuration from the files DBeaver stores on disk: the projects of the workspace, their connections and decrypted credentials, SSH tunnels with jump servers, the drivers downloaded by DBeaver and the drivers built into the DBeaver installation.

It is part of the [DBeaver MCP](https://github.com/FelipeFlohr/dbeaver-mcp) project, where it is used to load existing DBeaver connections.

## Modules

- **dbeaver-config-api**: public interfaces and data models.
- **dbeaver-config-core**: implementations that find, parse and decrypt the configuration files.

## Interfaces

| Interface | Implementation | What it reads |
|---|---|---|
| `DBeaverWorkspace` | `DBeaverWorkspaceImpl` | Every project of the workspace (`<DBeaverData>/workspace6`), with its `data-sources*.json` files and its `credentials-config.json`, `General` first. |
| `DBeaverDataSource` | `DBeaverDataSourceImpl` | One `data-sources*.json` file: connections with host, port, database, configuration type, driver and provider properties, folder, saved-password flag and SSH tunnel (including jump servers). |
| `DBeaverCipher` | `DBeaverCipherImpl` | One `credentials-config.json`, decrypted: connection user and password, SSH tunnel user and password and each jump server's password. |
| `DBeaverDriver` | `DBeaverDriverImpl` | `drivers.xml`: drivers customized or downloaded by DBeaver, with their resolved jar paths. |
| `DBeaverInstallation` | `DBeaverInstallationImpl` | The DBeaver installation folder (first default candidate of the operating system, or an explicit one) and the drivers declared in the `plugin.xml` of its `org.jkiss.dbeaver.ext.*` plugins. Legacy driver ids declared without a driver class are left out. |

`DBeaverDrivers.mergedWith(overrides)` combines the built-in drivers with `drivers.xml`: fields set in `drivers.xml` win and its libraries supply the jars.

Every `*Config` class has an `ofDefault()` factory with the per-operating-system locations used by DBeaver (Windows, macOS and Linux).

## Requirements

- Java 17 or newer.
- `dbeaver-config-core` depends on Jackson (`tools.jackson.core:jackson-databind`) to parse the configuration files. This dependency is declared with `provided` scope, so it is **not** bundled with the module - the consuming application must provide Jackson on its runtime classpath for the core implementation to work.
