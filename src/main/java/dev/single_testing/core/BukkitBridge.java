package dev.single_testing.core;

import dev.single_testing.SingleTesting;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Path;

/** Reflective adapter to the Bukkit API supplied by an installed Cardboard mod. */
public final class BukkitBridge {
    private Object pluginManager;
    private Method loadPlugin;
    private Method enablePlugin;
    private Method disablePlugin;
    private Method getName;

    public synchronized boolean connect() {
        if (pluginManager != null) return true;
        try {
            Class<?> bukkitClass = Class.forName("org.bukkit.Bukkit");
            Class<?> pluginManagerClass = Class.forName("org.bukkit.plugin.PluginManager");
            Class<?> pluginClass = Class.forName("org.bukkit.plugin.Plugin");

            Object server = bukkitClass.getMethod("getServer").invoke(null);
            if (server == null) {
                throw new IllegalStateException("Bukkit.getServer() returned null");
            }

            pluginManager = server.getClass().getMethod("getPluginManager").invoke(server);
            if (pluginManager == null) {
                throw new IllegalStateException("Bukkit returned a null PluginManager");
            }

            loadPlugin = pluginManagerClass.getMethod("loadPlugin", File.class);
            enablePlugin = pluginManagerClass.getMethod("enablePlugin", pluginClass);
            disablePlugin = pluginManagerClass.getMethod("disablePlugin", pluginClass);
            getName = pluginClass.getMethod("getName");
            SingleTesting.LOGGER.info("Connected to Bukkit PluginManager supplied by Cardboard.");
            return true;
        } catch (Throwable error) {
            clear();
            SingleTesting.LOGGER.warn("Bukkit runtime is not ready. Install and initialize a compatible Cardboard build.", error);
            return false;
        }
    }

    public synchronized Object load(Path jar) throws Exception {
        if (!connect()) {
            throw new IllegalStateException("Bukkit runtime unavailable; Cardboard may be missing or not initialized");
        }
        Object plugin;
        try {
            plugin = loadPlugin.invoke(pluginManager, jar.toFile());
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cardboard could not load " + jar.getFileName(), error);
        }
        if (plugin == null) {
            throw new IllegalStateException("Bukkit returned null while loading " + jar.getFileName());
        }
        enablePlugin.invoke(pluginManager, plugin);
        return plugin;
    }

    public synchronized void disable(Object plugin) throws Exception {
        if (plugin != null && pluginManager != null) {
            disablePlugin.invoke(pluginManager, plugin);
        }
    }

    public synchronized String name(Object plugin) {
        try {
            return String.valueOf(getName.invoke(plugin));
        } catch (Throwable ignored) {
            return plugin == null ? "Unknown" : plugin.getClass().getSimpleName();
        }
    }

    private void clear() {
        pluginManager = null;
        loadPlugin = null;
        enablePlugin = null;
        disablePlugin = null;
        getName = null;
    }
}
