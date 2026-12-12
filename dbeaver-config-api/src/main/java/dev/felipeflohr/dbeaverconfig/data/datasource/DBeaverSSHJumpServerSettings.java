package dev.felipeflohr.dbeaverconfig.data.datasource;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@NullMarked
final class DBeaverSSHJumpServerSettings {

    private static final Pattern INDEXED_KEY = Pattern.compile("jumpServer(\\d+)\\.(.+)");
    private static final int DBEAVER_DEFAULT_COUNT = 5;
    private static final int DEFAULT_SSH_PORT = 22;

    private final Map<Integer, Map<String, Object>> settingsByIndex = new TreeMap<>();

    boolean accept(String key, @Nullable Object value) {
        Matcher matcher = INDEXED_KEY.matcher(key);
        if (!matcher.matches() || value == null) {
            return false;
        }
        settingsByIndex
                .computeIfAbsent(Integer.parseInt(matcher.group(1)), index -> new TreeMap<>())
                .put(matcher.group(2), value);
        return true;
    }

    Stream<DBeaverSSHJumpServer> enabledJumpServers(@Nullable Integer declaredCount) {
        int count = declaredCount == null ? DBEAVER_DEFAULT_COUNT : declaredCount;
        return settingsByIndex.entrySet().stream()
                .filter(entry -> entry.getKey() < count)
                .filter(entry -> Boolean.parseBoolean(text(entry.getValue(), "enabled")))
                .flatMap(entry -> toJumpServer(entry.getKey(), entry.getValue()).stream());
    }

    private static Optional<DBeaverSSHJumpServer> toJumpServer(int index, Map<String, Object> settings) {
        String host = text(settings, "host");
        if (host == null || host.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(new DBeaverSSHJumpServer(
                index,
                host,
                port(settings),
                text(settings, "name"),
                Optional.ofNullable(text(settings, "authType")).orElse(DBeaverSSHAuthType.PASSWORD.name()),
                text(settings, "keyPath")
        ));
    }

    private static int port(Map<String, Object> settings) {
        String port = text(settings, "port");
        return port == null || port.isBlank() ? DEFAULT_SSH_PORT : Integer.parseInt(port.trim());
    }

    private static @Nullable String text(Map<String, Object> settings, String key) {
        Object value = settings.get(key);
        return value == null ? null : String.valueOf(value);
    }
}
