package dev.worldplugins;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class WorldPlugins implements ModInitializer {

    public static final String MOD_ID = "worldplugins";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {

        LOGGER.info("Starting WorldPlugins...");

        ServerLifecycleEvents.SERVER_STARTED.register(
                WorldPlugins::prepareWorldFolder
        );

        LOGGER.info("WorldPlugins initialized!");
    }

    public static Path getPluginDirectory(MinecraftServer server) {

        return server.getSavePath(WorldSavePath.ROOT)
                .resolve("plugins");
    }

    private static void prepareWorldFolder(MinecraftServer server) {

        Path directory = getPluginDirectory(server);

        try {

            Files.createDirectories(directory);

            LOGGER.info(
                    "WorldPlugins directory: {}",
                    directory.toAbsolutePath()
            );

        } catch (IOException exception) {

            LOGGER.error(
                    "Could not create plugins directory!",
                    exception
            );
        }
    }
}
