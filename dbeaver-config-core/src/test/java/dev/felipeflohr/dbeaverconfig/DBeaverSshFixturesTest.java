package dev.felipeflohr.dbeaverconfig;

import dev.felipeflohr.dbeaverconfig.data.auth.DBeaverAuthConnectionData;
import dev.felipeflohr.dbeaverconfig.data.auth.DBeaverAuthJumpServer;
import dev.felipeflohr.dbeaverconfig.data.config.DBeaverCipherConfig;
import dev.felipeflohr.dbeaverconfig.data.config.DBeaverDataSourceConfig;
import dev.felipeflohr.dbeaverconfig.data.datasource.DBeaverConnection;
import dev.felipeflohr.dbeaverconfig.data.datasource.DBeaverConnectionConfigurationSSHTunnelHandler;
import dev.felipeflohr.dbeaverconfig.data.datasource.DBeaverConnectionConfigurationSSHTunnelProperties;
import dev.felipeflohr.dbeaverconfig.data.datasource.DBeaverSSHAuthType;
import dev.felipeflohr.dbeaverconfig.data.datasource.DBeaverSSHJumpServer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DBeaverSshFixturesTest {

    private static Map<String, DBeaverConnection> connections;
    private static Map<String, DBeaverAuthConnectionData> credentials;

    @BeforeAll
    static void readFixtures() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        connections = new DBeaverDataSourceImpl(objectMapper)
                .getDataSources(new DBeaverDataSourceConfig(fixture("data-sources.json")))
                .getConnections();
        credentials = new DBeaverCipherImpl(objectMapper).getConnectionsAuthentication(new DBeaverCipherConfig(
                DBeaverCipherConfig.DEFAULT_KEY,
                DBeaverCipherConfig.DEFAULT_IV_KEY,
                fixture("credentials-config.json")
        ));
    }

    @Test
    void passwordTunnelHasPasswordAuthAndSavedPassword() {
        DBeaverConnectionConfigurationSSHTunnelHandler tunnel = tunnel("postgres-ssh-password");

        assertTrue(tunnel.isSavePassword());
        assertEquals(Optional.of(DBeaverSSHAuthType.PASSWORD), tunnel.getProperties().getAuthTypeValue());
        assertEquals("tunnel_user", credentials.get("postgres-ssh-password").getSshTunnel().getUser());
        assertEquals("fixture-ssh-password", credentials.get("postgres-ssh-password").getSshTunnel().getPassword());
    }

    @Test
    void keyTunnelWithoutPassphraseHasKeyPathAndNoPassword() {
        DBeaverConnectionConfigurationSSHTunnelProperties properties = tunnel("postgres-ssh-key").getProperties();

        assertEquals(Optional.of(DBeaverSSHAuthType.PUBLIC_KEY), properties.getAuthTypeValue());
        assertEquals("C:\\keys\\id_ed25519", properties.getKeyPath());
        assertNull(credentials.get("postgres-ssh-key").getSshTunnel().getPassword());
    }

    @Test
    void keyTunnelWithPassphraseStoresThePassphraseAsPassword() {
        DBeaverConnectionConfigurationSSHTunnelProperties properties = tunnel("postgres-ssh-key-passphrase").getProperties();

        assertEquals("C:\\keys\\id_rsa_protected", properties.getKeyPath());
        assertEquals(2222, properties.getPort());
        assertEquals("fixture-key-passphrase", credentials.get("postgres-ssh-key-passphrase").getSshTunnel().getPassword());
    }

    @Test
    void agentTunnelHasAgentAuthAndNoSecrets() {
        assertEquals(Optional.of(DBeaverSSHAuthType.AGENT), tunnel("postgres-ssh-agent").getProperties().getAuthTypeValue());
        assertNull(credentials.get("postgres-ssh-agent").getSshTunnel().getPassword());
    }

    @Test
    void jumpServersAreReadInOrderWithTheirOwnAuth() {
        List<DBeaverSSHJumpServer> jumpServers = tunnel("postgres-ssh-jump-servers").getProperties().getJumpServers();

        assertEquals(List.of(
                new DBeaverSSHJumpServer(0, "jump1.example.test", 22, "jumper1", "PUBLIC_KEY", "C:\\keys\\jump1_ed25519"),
                new DBeaverSSHJumpServer(1, "jump2.example.test", 2200, "jumper2", "PASSWORD", null)
        ), jumpServers);
        assertEquals(Optional.of(DBeaverSSHAuthType.PUBLIC_KEY), jumpServers.get(0).authTypeValue());
        assertEquals(Optional.of(DBeaverSSHAuthType.PASSWORD), jumpServers.get(1).authTypeValue());
    }

    @Test
    void jumpServerCredentialsAreKeyedByIndex() {
        assertEquals(
                Map.of(
                        0, new DBeaverAuthJumpServer("fixture-jump1-passphrase"),
                        1, new DBeaverAuthJumpServer("fixture-jump2-password")
                ),
                credentials.get("postgres-ssh-jump-servers").getJumpServerCredentials()
        );
    }

    @Test
    void disabledJumpServersAreSkipped() {
        assertTrue(tunnel("postgres-ssh-disabled-jump").getProperties().getJumpServers().isEmpty());
    }

    @Test
    void connectionWithoutSavedPasswordHasNoCredentials() {
        assertFalse(connections.get("postgres-no-saved-password").isSavePassword());
        assertFalse(credentials.containsKey("postgres-no-saved-password"));
    }

    @Test
    void tunnelWithoutJumpServersHasEmptyList() {
        assertTrue(tunnel("postgres-ssh-password").getProperties().getJumpServers().isEmpty());
        assertTrue(credentials.get("postgres-ssh-password").getJumpServerCredentials().isEmpty());
    }

    @Test
    void connectionWithoutTunnelHasNoJumpServerCredentials() {
        assertTrue(credentials.get("oracle-sid").getJumpServerCredentials().isEmpty());
    }

    private static DBeaverConnectionConfigurationSSHTunnelHandler tunnel(String connectionId) {
        return Objects.requireNonNull(Objects.requireNonNull(
                connections.get(connectionId).getConfiguration().getHandlers()).getSshTunnel());
    }

    private static Path fixture(String name) throws URISyntaxException {
        return Path.of(Objects.requireNonNull(DBeaverSshFixturesTest.class.getResource("/ssh/" + name)).toURI());
    }
}
