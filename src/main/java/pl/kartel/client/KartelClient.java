package pl.kartel.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class KartelClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("KartelClient");
    private static Config config;
    private boolean sprintForced;
    private boolean sneakForced;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.kartelclient.menu", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("kartelclient", "hud"),
                graphics -> Hud.draw(graphics, config));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                client.gui.setScreen(new MenuScreen(config));
            }
            boolean sprint = client.player != null && config.isEnabled(Module.TOGGLE_SPRINT);
            if (sprint) {
                client.options.keySprint.setDown(true);
            } else if (sprintForced) {
                client.options.keySprint.setDown(false);
            }
            sprintForced = sprint;

            boolean sneak = client.player != null && config.isEnabled(Module.TOGGLE_SNEAK);
            if (sneak) {
                client.options.keyShift.setDown(true);
            } else if (sneakForced) {
                client.options.keyShift.setDown(false);
            }
            sneakForced = sneak;

            if (client.player != null && client.player.isDeadOrDying()
                    && config.isEnabled(Module.AUTO_RESPAWN)) {
                client.player.respawn();
            }
            Stats.tick(client);
        });
    }
}
