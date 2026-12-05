package dev.single_testing.core;

import dev.single_testing.SingleTesting;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/** One plugin directory and tracked plugin set for the currently open save. */
public final class WorldPluginSession {
    private final Path directory;
    private final BukkitBridge bukkit = new BukkitBridge();
    private final Map<Path, Object> loaded = new LinkedHashMap<>();
    private volatile String status = "Waiting for Bukkit runtime.";

    public WorldPluginSession(Path directory) {
        this.directory = directory.toAbsolutePath().normalize();
    }

    public synchronized void start() {
        try {
            Files.createDirectories(directory);
            status = bukkit.connect()
                ? "Bukkit runtime connected."
                : "Folder ready; Cardboard Bukkit runtime unavailable.";
            SingleTesting.LOGGER.info("World plugin directory: {}", directory);
        } catch (IOException error) {
            status = "Could not create this world's plugins folder.";
            SingleTesting.LOGGER.error(status, error);
        }
    }

    public synchronized List<Path> discover() {
        try (Stream<Path> files = Files.list(Files.createDirectories(directory))) {
            return files
                .filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
                .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                .sorted(Comparator.comparing(path -> path.getFileName().toString().toLowerCase(Locale.ROOT)))
                .toList();
        } catch (IOException error) {
            status = "Could not read this world's plugins folder.";
            SingleTesting.LOGGER.error(status, error);
            return List.of();
        }
    }

    /** Must be called on the integrated server thread. */
    public synchronized boolean load(Path jar) {
        Path normalized = jar.toAbsolutePath().normalize();
        if (!directory.equals(normalized.getParent()) || !Files.isRegularFile(normalized, LinkOption.NOFOLLOW_LINKS)) {
            status = "Rejected invalid plugin path.";
            return false;
        }
        if (!normalized.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar")) {
            status = "Only .jar files can be loaded.";
            return false;
        }
        if (loaded.containsKey(normalized)) {
            status = "Already loaded this session: " + normalized.getFileName();
            return false;
        }
        try {
            Object plugin = bukkit.load(normalized);
            loaded.put(normalized, plugin);
            status = "Loaded and enabled: " + bukkit.name(plugin);
            SingleTesting.LOGGER.info("Loaded Bukkit plugin {} from {}", bukkit.name(plugin), normalized);
            return true;
        } catch (Throwable error) {
            status = "Load failed for " + normalized.getFileName() + "; see latest.log.";
            SingleTesting.LOGGER.error("Could not load Bukkit plugin {}", normalized, error);
            return false;
        }
    }

    /** Must be called on the integrated server thread before the Bukkit server stops. */
    public synchronized void stop() {
        List<Object> plugins = new ArrayList<>(loaded.values());
        for (int index = plugins.size() - 1; index >= 0; index--) {
            try {
                bukkit.disable(plugins.get(index));
            } catch (Throwable error) {
                SingleTesting.LOGGER.error("Error disabling Bukkit plugin during world shutdown", error);
            }
        }
        loaded.clear();
        status = "World session stopped; tracked plugins disabled.";
    }

    public Path directory() {
        return directory;
    }

    public String status() {
        return status;
    }

    public synchronized boolean isLoaded(Path jar) {
        return loaded.containsKey(jar.toAbsolutePath().normalize());
    }
}
