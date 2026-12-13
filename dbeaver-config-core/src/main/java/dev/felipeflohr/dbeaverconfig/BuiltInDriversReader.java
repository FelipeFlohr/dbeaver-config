package dev.felipeflohr.dbeaverconfig;

import dev.felipeflohr.dbeaverconfig.data.driver.DBeaverDriverDefinition;
import dev.felipeflohr.dbeaverconfig.data.driver.DBeaverDriverProvider;
import dev.felipeflohr.dbeaverconfig.data.driver.DBeaverDrivers;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverConfigException;
import dev.felipeflohr.dbeaverconfig.exception.DBeaverFailedToReadPluginException;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

@NullMarked
final class BuiltInDriversReader {

    private static final String EXTENSION_PLUGIN_PREFIX = "org.jkiss.dbeaver.ext.";
    private static final String JAR_SUFFIX = ".jar";
    private static final String PLUGIN_XML = "plugin.xml";
    private static final String DATASOURCE_ELEMENT = "datasource";
    private static final String DRIVERS_ELEMENT = "drivers";
    private static final String DRIVER_ELEMENT = "driver";

    DBeaverDrivers read(Path pluginsFolder) throws DBeaverConfigException {
        Map<String, DBeaverDriverProvider> providers = new LinkedHashMap<>();
        for (Path plugin : extensionPlugins(pluginsFolder)) {
            readPlugin(plugin, providers);
        }
        dropUndefinedReferences(providers);
        return new DBeaverDrivers(providers);
    }

    private static void dropUndefinedReferences(Map<String, DBeaverDriverProvider> providers) {
        providers.values().forEach(provider -> provider.getDrivers().values().removeIf(BuiltInDriversReader::isReference));
        providers.values().removeIf(provider -> provider.getDrivers().isEmpty());
    }

    private static List<Path> extensionPlugins(Path pluginsFolder) throws DBeaverConfigException {
        if (!Files.isDirectory(pluginsFolder)) {
            return List.of();
        }
        try (Stream<Path> children = Files.list(pluginsFolder)) {
            return children
                    .filter(BuiltInDriversReader::isExtensionPlugin)
                    .sorted(Comparator.comparing(path -> String.valueOf(path.getFileName())))
                    .toList();
        } catch (IOException e) {
            throw new DBeaverFailedToReadPluginException(pluginsFolder, e);
        }
    }

    private static boolean isExtensionPlugin(Path plugin) {
        String name = String.valueOf(plugin.getFileName());
        if (!name.startsWith(EXTENSION_PLUGIN_PREFIX)) {
            return false;
        }
        return name.endsWith(JAR_SUFFIX) ? Files.isRegularFile(plugin) : Files.isRegularFile(plugin.resolve(PLUGIN_XML));
    }

    private static void readPlugin(Path plugin, Map<String, DBeaverDriverProvider> providers) throws DBeaverConfigException {
        try {
            if (Files.isDirectory(plugin)) {
                try (InputStream pluginXml = Files.newInputStream(plugin.resolve(PLUGIN_XML))) {
                    readPluginXml(pluginXml, providers);
                }
                return;
            }
            try (ZipFile jar = new ZipFile(plugin.toFile())) {
                ZipEntry pluginXml = jar.getEntry(PLUGIN_XML);
                if (pluginXml == null) {
                    return;
                }
                try (InputStream content = jar.getInputStream(pluginXml)) {
                    readPluginXml(content, providers);
                }
            }
        } catch (IOException | XMLStreamException e) {
            throw new DBeaverFailedToReadPluginException(plugin, e);
        }
    }

    private static void readPluginXml(InputStream content, Map<String, DBeaverDriverProvider> providers) throws XMLStreamException {
        XMLStreamReader reader = SecureXml.reader(content);
        try {
            readElements(reader, providers);
        } finally {
            reader.close();
        }
    }

    private static void readElements(XMLStreamReader reader, Map<String, DBeaverDriverProvider> providers) throws XMLStreamException {
        String providerId = null;
        boolean insideDrivers = false;
        while (reader.hasNext()) {
            int event = reader.next();
            if (event == XMLStreamConstants.START_ELEMENT) {
                switch (reader.getLocalName()) {
                    case DATASOURCE_ELEMENT -> providerId = reader.getAttributeValue(null, "id");
                    case DRIVERS_ELEMENT -> insideDrivers = providerId != null;
                    case DRIVER_ELEMENT -> {
                        if (insideDrivers) {
                            addDriver(providers, providerId, readDriver(reader));
                        }
                    }
                    default -> {
                    }
                }
            } else if (event == XMLStreamConstants.END_ELEMENT) {
                switch (reader.getLocalName()) {
                    case DATASOURCE_ELEMENT -> providerId = null;
                    case DRIVERS_ELEMENT -> insideDrivers = false;
                    default -> {
                    }
                }
            }
        }
    }

    private static @Nullable DBeaverDriverDefinition readDriver(XMLStreamReader reader) {
        String id = reader.getAttributeValue(null, "id");
        if (id == null) {
            return null;
        }
        DBeaverDriverDefinition driver = new DBeaverDriverDefinition();
        driver.setId(id);
        driver.setName(reader.getAttributeValue(null, "label"));
        driver.setDriverClassName(reader.getAttributeValue(null, "class"));
        driver.setSampleUrl(reader.getAttributeValue(null, "sampleURL"));
        driver.setPort(reader.getAttributeValue(null, "defaultPort"));
        driver.setDefaultDatabase(reader.getAttributeValue(null, "defaultDatabase"));
        driver.setDefaultUser(reader.getAttributeValue(null, "defaultUser"));
        driver.setDescription(reader.getAttributeValue(null, "description"));
        return driver;
    }

    private static void addDriver(
            Map<String, DBeaverDriverProvider> providers,
            @Nullable String providerId,
            @Nullable DBeaverDriverDefinition driver
    ) {
        if (providerId == null || driver == null) {
            return;
        }
        Map<String, DBeaverDriverDefinition> drivers = providers
                .computeIfAbsent(providerId, id -> new DBeaverDriverProvider(id, new LinkedHashMap<>()))
                .getDrivers();
        DBeaverDriverDefinition existing = drivers.get(driver.getId());
        if (existing == null || !isReference(driver) || isReference(existing)) {
            drivers.put(driver.getId(), driver);
        }
    }

    private static boolean isReference(DBeaverDriverDefinition driver) {
        return driver.getDriverClassName() == null;
    }
}
