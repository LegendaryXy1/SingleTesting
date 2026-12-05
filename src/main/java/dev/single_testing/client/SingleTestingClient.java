package dev.single_testing.client;

import net.fabricmc.api.ClientModInitializer;

public final class SingleTestingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // The pause-menu entry is injected by GameMenuScreenMixin.
    }
}
