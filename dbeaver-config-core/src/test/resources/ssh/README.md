# SSH and jump server fixtures

These fixtures follow the format written by DBeaver 26.3.0 (`org.jkiss.dbeaver.net.ssh_1.0.213`,
`org.jkiss.dbeaver.model_2.0.52`, `org.jkiss.dbeaver.registry_1.0.186`).

The format was read from the bytecode of those plugins instead of being captured from a running
DBeaver, so no real workspace was touched:

- `SSHUtils.saveHostConfigurations` writes `jumpServer.count` and, for every jump server, the
  properties under the prefix returned by `DataSourceUtils.getJumpServerSettingsPrefix(i)`,
  which is `jumpServer<i>.` with `i` starting at `0`.
- Plain properties of a jump server, stored in `data-sources.json` under
  `handlers.ssh_tunnel.properties`: `enabled`, `host`, `port`, `name` (the user name),
  `authType` (`PASSWORD`, `PUBLIC_KEY` or `AGENT`), `keyPath` and `agentAuthSockPath`.
- Secure properties of a jump server, stored in `credentials-config.json` under
  `network/ssh_tunnel` next to `user` and `password`: `jumpServer<i>.password` (password or
  key passphrase) and `jumpServer<i>.keyValue` (inline key).
- `SSHUtils.loadHostConfigurations` reads `jumpServer.count` with a default of `5` and keeps
  only the jump servers whose `enabled` property is `true`, in index order, before the target
  host.
- The target host keeps the unprefixed properties (`host`, `port`, `authType`, `keyPath`) and
  its user and password in `network/ssh_tunnel`; a key passphrase is stored as its `password`.

`credentials-config.json` is encrypted with DBeaver's default key, like a real one: 16 random
bytes followed by the JSON, AES-128-CBC, zero IV. Every host ends in `.test` or
`.internal.test` and every secret starts with `fixture-`; nothing here is a real credential.
