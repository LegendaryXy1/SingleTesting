package dev.single_testing;

import dev.single_testing.core.WorldPluginSession;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class SingleTesting implements ModInitializer {
    public static final String MOD_ID = "single_testing";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static volatile WorldPluginSession activeSession;
    private static volatile MinecraftServer activeServer;

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing SingleTesting");
        ServerLifecycleEvents.SERVER_STARTED.register(SingleTesting::startWorldSession);
        ServerLifecycleEvents.SERVER_STOPPING.register(SingleTesting::stopWorldSession);
    }

    public static Path getWorldPluginDirectory(MinecraftServer server) {
        return server.getSavePath(WorldSavePath.ROOT).resolve("plugins").toAbsolutePath().normalize();
    }

    public static WorldPluginSession getActiveSession() {
        return activeSession;
    }

    public static MinecraftServer getActiveServer() {
        return activeServer;
    }

    private static synchronized void startWorldSession(MinecraftServer server) {
        stopWorldSession(server);
        if (!server.isSingleplayer()) {
            LOGGER.info("Not starting a plugin session: this is not an integrated singleplayer server.");
            return;
        }

        WorldPluginSession session = new WorldPluginSession(getWorldPluginDirectory(server));
        session.start();
        activeServer = server;
        activeSession = session;
        LOGGER.info("SingleTesting session started for {}", session.directory());
    }

    private static synchronized void stopWorldSession(MinecraftServer server) {
        if (activeServer != null && activeServer != server) {
            return;
        }
        WorldPluginSession session = activeSession;
        activeSession = null;
        activeServer = null;
        if (session != null) {
            session.stop();
        }
    }
}
