package net.mysterria.silkroad.utils;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

public class YamlConfiguration {

    private final Map<String, Object> data;

    public YamlConfiguration(File file) throws IOException {
        try (InputStream inputStream = new FileInputStream(file)) {
            Map<String, Object> loaded = new Yaml().load(inputStream);
            data = loaded == null ? new HashMap<>() : loaded;
        }
    }

    // Written aside and moved over, so a crash or a full disk leaves the old file whole.
    public static void write(File file, Map<String, Object> data) throws IOException {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        Path temp = file.toPath().resolveSibling(file.getName() + ".tmp");
        Files.writeString(temp, new Yaml(options).dump(data));
        Files.move(temp, file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    public Object get(String path) {
        return data.get(path);
    }

    public Map<String, Object> getSection(String path) {
        Object section = data.get(path);
        return (section instanceof Map) ? (Map<String, Object>) section : new HashMap<>();
    }
}
