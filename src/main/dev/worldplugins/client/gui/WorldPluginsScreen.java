package dev.worldplugins.client.gui;

import dev.worldplugins.WorldPlugins;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public final class WorldPluginsScreen extends Screen {

    private final Screen parent;

    private List<String> jarFiles = List.of();

    private String status =
            "Bukkit runtime not connected yet.";

    private Path pluginDirectory;

    public WorldPluginsScreen(Screen parent) {

        super(Text.literal("WorldPlugins"));

        this.parent = parent;
    }

    public static boolean canManageCurrentWorld(
            MinecraftClient client
    ) {

        if (client == null) {
            return false;
        }

        MinecraftServer server = client.getServer();

        return server != null
                && server.isSingleplayer()
                && server.getPlayerManager()
                          .getCurrentPlayerCount() <= 1;
    }

    @Override
    protected void init() {

        MinecraftClient client =
                MinecraftClient.getInstance();

        MinecraftServer server = client.getServer();

        if (server != null && canManageCurrentWorld(client)) {

            pluginDirectory =
                    WorldPlugins.getPluginDirectory(server);

            refreshPluginList();

        } else {

            status =
                    "Only the host can manage plugins.";
        }

        int center = this.width / 2;

        this.addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Refresh"),
                        button -> refreshPluginList()
                ).dimensions(
                        center - 105,
                        this.height - 30,
                        100,
                        20
                ).build()
        );

        this.addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Back"),
                        button -> client.setScreen(parent)
                ).dimensions(
                        center + 5,
                        this.height - 30,
                        100,
                        20
                ).build()
        );
    }

    private void refreshPluginList() {

        MinecraftClient client =
                MinecraftClient.getInstance();

        if (!canManageCurrentWorld(client)
                || pluginDirectory == null) {

            jarFiles = List.of();

            status =
                    "Plugin management unavailable.";

            return;
        }

        try {

            Files.createDirectories(pluginDirectory);

            List<String> found = new ArrayList<>();

            try (Stream<Path> paths =
                         Files.list(pluginDirectory)) {

                paths.filter(path ->
                        Files.isRegularFile(
                                path,
                                LinkOption.NOFOLLOW_LINKS
                        )
                )

                .filter(path ->
                        path.getFileName()
                                .toString()
                                .toLowerCase(Locale.ROOT)
                                .endsWith(".jar")
                )

                .map(path ->
                        path.getFileName().toString()
                )

                .sorted(Comparator.naturalOrder())

                .forEach(found::add);
            }

            jarFiles = List.copyOf(found);

            status = found.isEmpty()
                    ? "No plugins found."
                    : "Found " + found.size() + " JAR file(s).";

        } catch (IOException exception) {

            jarFiles = List.of();

            status =
                    "Could not read plugins directory.";

            WorldPlugins.LOGGER.error(
                    "Could not read plugins directory",
                    exception
            );
        }
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {

        this.renderBackground(
                context,
                mouseX,
                mouseY,
                delta
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                20,
                0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Plugins stored for this world"),
                this.width / 2,
                39,
                0xA0D8FF
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(status),
                this.width / 2,
                62,
                0xFFFFFF
        );

        int y = 84;

        if (jarFiles.isEmpty()) {

            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.literal(
                            "Put your plugin JAR files in the folder below."
                    ),
                    this.width / 2,
                    y,
                    0xAAAAAA
            );

        } else {

            for (String file : jarFiles) {

                if (y > this.height - 58) {
                    break;
                }

                context.drawCenteredTextWithShadow(
                        this.textRenderer,
                        Text.literal(
                                file + " [detected, not loaded]"
                        ),
                        this.width / 2,
                        y,
                        0xFFFFFF
                );

                y += 14;
            }
        }

        if (pluginDirectory != null) {

            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.literal(
                            pluginDirectory.toAbsolutePath().toString()
                    ),
                    this.width / 2,
                    this.height - 43,
                    0x777777
            );
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {

        MinecraftClient.getInstance()
                .setScreen(parent);
    }
}
