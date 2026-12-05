package dev.single_testing.client.gui;

import dev.single_testing.SingleTesting;
import dev.single_testing.core.WorldPluginSession;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;

import java.awt.Desktop;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class WorldPluginsScreen extends Screen {
    private final Screen parent;
    private List<Path> jars = List.of();
    private String localStatus = "";

    public WorldPluginsScreen(Screen parent) {
        super(Text.literal("SingleTesting"));
        this.parent = parent;
    }

    public static boolean canManage(MinecraftClient client) {
        MinecraftServer server = client == null ? null : client.getServer();
        return server != null && server.isSingleplayer()
            && server.getPlayerManager().getCurrentPlayerCount() <= 1;
    }

    @Override
    protected void init() {
        MinecraftClient client = MinecraftClient.getInstance();
        int center = width / 2;
        refresh();
        addDrawableChild(ButtonWidget.builder(Text.literal("Refresh"), button -> refresh())
            .dimensions(center - 155, height - 54, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Open folder"), button -> openFolder())
            .dimensions(center - 50, height - 54, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> client.setScreen(parent))
            .dimensions(center + 55, height - 54, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Load detected JARs"), button -> loadAll())
            .dimensions(center - 100, height - 29, 200, 20).build());
    }

    private WorldPluginSession session() {
        return SingleTesting.getActiveSession();
    }

    private void refresh() {
        WorldPluginSession current = session();
        jars = current == null ? List.of() : current.discover();
        localStatus = current == null ? "No active singleplayer world session." : current.status();
    }

    private void loadAll() {
        MinecraftClient client = MinecraftClient.getInstance();
        MinecraftServer server = client.getServer();
        WorldPluginSession current = session();
        if (server == null || current == null || !canManage(client)) {
            localStatus = "Plugin management is available only in a local singleplayer world.";
            return;
        }
        List<Path> toLoad = List.copyOf(jars);
        server.execute(() -> {
            for (Path jar : toLoad) {
                if (!current.isLoaded(jar)) current.load(jar);
            }
        });
        localStatus = "Load request sent to the integrated server. Refresh to see the result.";
    }

    private void openFolder() {
        WorldPluginSession current = session();
        if (current == null) return;
        try {
            Files.createDirectories(current.directory());
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(current.directory().toFile());
            else localStatus = "Desktop folder opening is unavailable; use the path shown below.";
        } catch (Exception error) {
            localStatus = "Could not open folder. See latest.log.";
            SingleTesting.LOGGER.error("Could not open plugin directory", error);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFF);
        WorldPluginSession current = session();
        String status = current == null ? localStatus : current.status();
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(status), width / 2, 32, 0xA0D8FF);

        int y = 55;
        if (jars.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("No .jar files in this world's plugins folder."), width / 2, y, 0xAAAAAA);
        } else {
            for (Path jar : jars) {
                if (y > height - 78) break;
                boolean loaded = current != null && current.isLoaded(jar);
                context.drawCenteredTextWithShadow(textRenderer,
                    Text.literal(jar.getFileName() + (loaded ? " [loaded]" : " [detected]")),
                    width / 2, y, loaded ? 0x55FF55 : 0xFFFFFF);
                y += 14;
            }
        }
        if (current != null) {
            context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(current.directory().toString()), width / 2, height - 70, 0x777777);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }
}
