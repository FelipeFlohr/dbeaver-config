package dev.felipeflohr.dbeaverconfig;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

final class PluginJars {

    private static final String PLUGIN_XML = "plugin.xml";

    private PluginJars() {
    }

    static Path packFixture(Path pluginsFolder, String pluginId) throws IOException, URISyntaxException {
        return pack(pluginsFolder, pluginId, Files.readString(fixture(pluginId)));
    }

    static Path pack(Path pluginsFolder, String pluginId, String pluginXml) throws IOException {
        Files.createDirectories(pluginsFolder);
        Path jar = pluginsFolder.resolve(pluginId + "_1.0.0.202611300918.jar");
        try (OutputStream file = Files.newOutputStream(jar); ZipOutputStream zip = new ZipOutputStream(file)) {
            zip.putNextEntry(new ZipEntry(PLUGIN_XML));
            zip.write(pluginXml.getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        return jar;
    }

    static Path unpacked(Path pluginsFolder, String pluginId, String pluginXml) throws IOException {
        Path folder = Files.createDirectories(pluginsFolder.resolve(pluginId + "_1.0.0.202611300918"));
        return Files.writeString(folder.resolve(PLUGIN_XML), pluginXml);
    }

    private static Path fixture(String pluginId) throws URISyntaxException {
        return Path.of(Objects.requireNonNull(PluginJars.class.getResource("/plugins/" + pluginId + "/" + PLUGIN_XML)).toURI());
    }
}
